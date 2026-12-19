#include "fusefixer_bridge.h"

#include <android/log.h>
#include <dirent.h>
#include <pthread.h>
#include <unistd.h>

#include <cerrno>
#include <cstdio>
#include <cstdlib>
#include <cstring>
#include <unordered_set>
#include <utility>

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

bool g_hasPerAppPolicy = false;
std::unordered_set<unsigned int> g_disabledUids;

void loadFuseFixerUidPolicy() {
    g_disabledUids.clear();
    g_hasPerAppPolicy = false;

    DIR *directory = opendir("/data/misc");
    if (directory == nullptr) return;

    struct dirent64 *entry;
    while ((entry = readdir64(directory)) != nullptr) {
        if (strncmp(entry->d_name, "hide_my_applist_", 16) != 0) continue;

        char path[384]{};
        snprintf(path, sizeof(path), "/data/misc/%s/fusefixer_disabled_uids", entry->d_name);
        FILE *file = fopen(path, "re");
        if (file == nullptr) continue;

        char header[64]{};
        if (!fgets(header, sizeof(header), file) ||
            strcmp(header, "HMA_FUSEFIX_1\n") != 0) {
            fclose(file);
            continue;
        }

        bool valid = true;
        std::unordered_set<unsigned int> uids;
        char line[64]{};
        while (fgets(line, sizeof(line), file) != nullptr) {
            char *end = nullptr;
            errno = 0;
            const unsigned long uid = strtoul(line, &end, 10);
            if (errno != 0 || end == line ||
                (*end != '\n' && *end != '\r' && *end != '\0') ||
                uid > 0x7fffffffUL) {
                valid = false;
                break;
            }
            uids.insert(static_cast<unsigned int>(uid));
        }
        fclose(file);
        if (valid) {
            g_disabledUids = std::move(uids);
            g_hasPerAppPolicy = true;
            break;
        }
    }
    closedir(directory);
}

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

bool fusefixer_bridge_is_enabled_by_config() {
    DIR *directory = opendir("/data/misc");
    if (directory == nullptr) return true;

    bool found = false;
    bool enabled = true;
    struct dirent64 *entry;
    while ((entry = readdir64(directory)) != nullptr) {
        if (strncmp(entry->d_name, "hide_my_applist_", 16) != 0) continue;

        char path[384]{};
        snprintf(path, sizeof(path), "/data/misc/%s/fusefixer", entry->d_name);
        FILE *file = fopen(path, "re");
        if (file == nullptr) continue;

        char value[8]{};
        if (fgets(value, sizeof(value), file) != nullptr) {
            found = true;
            enabled = value[0] != '0';
        }
        fclose(file);
        if (found) break;
    }
    closedir(directory);

    // Missing/empty flag (e.g. before the first config sync) keeps the
    // original behavior of having FuseFixer enabled.
    return !found || enabled;
}

bool fusefixer_bridge_is_enabled_for_uid(unsigned int uid) {
    // Keep the old behavior if an older configuration has no UID policy file.
    return !g_hasPerAppPolicy || g_disabledUids.find(uid) == g_disabledUids.end();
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
    loadFuseFixerUidPolicy();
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
