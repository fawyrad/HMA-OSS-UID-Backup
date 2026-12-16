#include "fusefixer_bridge.h"

#include <android/log.h>
#include <pthread.h>
#include <unistd.h>

#include <cstring>

#include "dobby.h"
#include "lsp_api.h"

extern "C" NativeOnModuleLoaded native_init(const NativeAPIEntries *entries);
extern "C" int fusefixer_try_install();

namespace {

constexpr const char *kTag = "FuseFixerZygisk";
constexpr const char *kMediaProviderPackages[] = {
        "com.android.providers.media.module",
        "com.google.android.providers.media.module",
};

int ZygiskHook(void *func, void *replace, void **backup) {
    if (func == nullptr || replace == nullptr) return -1;
    void *original = nullptr;
    const int result = DobbyHook(func, replace, &original);
    if (result == 0 && backup != nullptr) *backup = original;
    if (result == 0) {
        __android_log_print(ANDROID_LOG_INFO, kTag,
                            "DobbyHook ok: %p -> %p (original %p)",
                            func, replace, original);
    } else {
        __android_log_print(ANDROID_LOG_ERROR, kTag,
                            "DobbyHook failed: %p -> %p (result %d)",
                            func, replace, result);
    }
    return result;
}

void *watch_thread(void *) {
    for (int attempt = 0; attempt < 3000; ++attempt) {
        const int result = fusefixer_try_install();
        if (result > 0) {
            __android_log_print(ANDROID_LOG_INFO, kTag,
                                "FuseFixer hooks installed in pid %d",
                                static_cast<int>(getpid()));
            return nullptr;
        }
        if (result < 0) {
            __android_log_print(ANDROID_LOG_ERROR, kTag,
                                "FuseFixer failed to install hooks in pid %d",
                                static_cast<int>(getpid()));
            return nullptr;
        }
        usleep(20000);
    }
    __android_log_print(ANDROID_LOG_WARN, kTag,
                        "timed out waiting for libfuse_jni.so in pid %d",
                        static_cast<int>(getpid()));
    return nullptr;
}

}  // namespace

bool fusefixer_bridge_is_target_process(const char *process_name) {
    if (process_name == nullptr) return false;
    for (const char *package : kMediaProviderPackages) {
        const size_t length = strlen(package);
        if (strcmp(process_name, package) == 0) return true;
        if (strncmp(process_name, package, length) == 0 &&
            process_name[length] == ':') {
            return true;
        }
    }
    return false;
}

void fusefixer_bridge_prepare() {
    static bool prepared = false;
    if (prepared) return;
    prepared = true;

    NativeAPIEntries entries{};
    entries.version = 1;
    entries.hook_func = &ZygiskHook;
    entries.unhook_func = nullptr;
    native_init(&entries);
}

bool fusefixer_bridge_start() {
    static bool started = false;
    if (started) return true;

    pthread_t thread;
    if (pthread_create(&thread, nullptr, watch_thread, nullptr) != 0) {
        __android_log_print(ANDROID_LOG_ERROR, kTag,
                            "failed to start libfuse_jni watcher");
        return false;
    }
    if (pthread_detach(thread) != 0) {
        __android_log_print(ANDROID_LOG_WARN, kTag,
                            "failed to detach libfuse_jni watcher");
    }
    started = true;
    return true;
}
