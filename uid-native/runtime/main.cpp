#include "main.hpp"
#include "fusefixer_bridge.h"

#include "logger.hpp"
#include "constants.hpp"
#include "dex.hpp"
#include "raii.hpp"
#include "app_view_policy.hpp"

#include <jni.h>
#include <android/api-level.h>
#include <sys/system_properties.h>
#include <sys/stat.h>

#include <stdlib.h>
#include <string.h> // NOLINT(*-deprecated-headers)

namespace {

bool supportsFuseFixer() {
    int apiLevel = android_get_device_api_level();
    if (apiLevel <= 0) {
        char value[PROP_VALUE_MAX]{};
        if (__system_property_get("ro.build.version.sdk", value) > 0) {
            apiLevel = atoi(value);
        }
    }
    // Property access can be unavailable in constrained environments. Newer
    // Android versions are the expected case for FuseFixer.
    return apiLevel <= 0 || apiLevel >= 31;
}

bool matchesPackage(const char *data_dir, const char *process_name, const char *package) {
    const size_t package_len = strlen(package);
    if (process_name != nullptr &&
        strncmp(process_name, package, package_len) == 0 &&
        (process_name[package_len] == '\0' || process_name[package_len] == ':')) {
        return true;
    }
    if (data_dir != nullptr) {
        const char *end = data_dir + strlen(data_dir);
        while (end > data_dir && end[-1] == '/') --end;
        const char *start = end;
        while (start > data_dir && start[-1] != '/') --start;
        if (static_cast<size_t>(end - start) == package_len &&
            strncmp(start, package, package_len) == 0) {
            return true;
        }
    }
    return false;
}

bool isHmaTargetPackage(const char *data_dir, const char *process_name) {
    static const char *const packages[] = {
        "com.wuying.hmadetector",
        "wu.hmal.detector",
    };
    for (const char *package : packages) {
        if (matchesPackage(data_dir, process_name, package)) return true;
    }
    return false;
}

bool isHmaDetectorPackage(const char *data_dir, const char *process_name) {
    return matchesPackage(data_dir, process_name, "com.wuying.hmadetector");
}

bool hasTargetViewPolicy(int uid) {
    if (uid < 0) return false;
    hma_view::Policy policy;
    return hma_view::load(uint32_t(uid), policy);
}

}  // namespace

void ZygoteLoaderModule::onLoad(zygisk::Api *_api, JNIEnv *_env) {
    api = _api;
    env = _env;

    // Unload after the specialization callbacks, once any temporary UID hook
    // has been restored. A failed restoration must keep its code mapped.
}

const char *get_package_name(const char *data_dir, const char *process_name) {
    struct stat st; // NOLINT(*-pro-type-member-init)
    // check data dir is accessible for current uid
    if (stat(data_dir, &st) == -1) {
        LOGD("skip injecting into %s - failed to stat data directory", process_name);
        return nullptr;
    }
    const char *last_slash = strrchr(data_dir, '/');
    const char *package_name;
    if (last_slash != nullptr) {
        package_name = last_slash + 1;
        LOGD("Package name: %s for process: %s", package_name, process_name);
    } else {
        LOGD("Failed to parse package name from app_data_dir: %s", data_dir);
        return nullptr;
    }
    return package_name;
}

void ZygoteLoaderModule::preAppSpecialize(zygisk::AppSpecializeArgs *args) {
    RAIIStr process_name = get_string_data(env, args->nice_name);
    RAIIStr data_dir = get_string_data(env, args->app_data_dir);
    int viewUid = args->uid;
    if (data_dir) {
        struct stat dataStat{};
        if (stat(data_dir, &dataStat) == 0) {
            const int owner = int(dataStat.st_uid);
            if (owner % 100000 >= 10000 && owner % 100000 <= 19999) {
                viewUid = owner;
            }
        }
    }
    // Normal app processes get UID rules plus the native file view. App
    // zygote/isolated UIDs use the owning app's policy for both.
    const bool childZygote =
        args->is_child_zygote != nullptr && *args->is_child_zygote;
    const int appId = args->uid >= 0 ? args->uid % 100000 : -1;
    const bool isolatedUid = appId >= 90000 && appId <= 99999;
    bool targetPackage = isHmaTargetPackage(data_dir, process_name);
    bool fallbackTarget = false;
    if (!targetPackage && (childZygote || isolatedUid)) {
        // App-zygote and isolated processes can be specialized before the
        // package name is available. The target-only view policy is a reliable
        // fallback so HMA Detector/HMAL's isolation probes still get the filter.
        targetPackage = hasTargetViewPolicy(viewUid);
        if (!targetPackage && args->uid != viewUid) {
            targetPackage = hasTargetViewPolicy(args->uid);
        }
        fallbackTarget = targetPackage;
    }
    if (targetPackage) {
        // HMA Detector/HMAL get the file view, UID/name hooks and isolated
        // coverage. Apply the filter eagerly so their isolated probes inherit it.
        // HMA Detector's native UID probe sees the in-process UID filter as
        // an anomaly and can list the hidden UIDs. Give that detector the file
        // view and system-side hooks only, without the UID-priority filter.
        const bool includeUidRules = !fallbackTarget && !isHmaDetectorPackage(data_dir, process_name);
        uidFilter.prepareDirect(api, args->uid, includeUidRules, viewUid, true);
    } else if (!childZygote && !isolatedUid) {
        // Everything else keeps the proven 5.2 prctl merge path and has no
        // file-view policy (the publisher only creates one for target packages).
        uidFilter.prepare(api, args->uid, true, -1, false);
    }

    if (!process_name || !data_dir) {
        LOGD("skip injecting into %d because its process_name or app_data_dir is null", args->uid);
        return;
    }

    const char *package_name = get_package_name(data_dir, process_name);
    if (!package_name) {
        return;
    }

    if (supportsFuseFixer() &&
        fusefixer_bridge_is_target_process(process_name)) {
        if (fusefixer_bridge_is_enabled_by_config()) {
            LOGI("FuseFixer target process: %s", static_cast<const char *>(process_name));
            fusefixer_bridge_prepare();
            fusefixerTarget = true;
        } else {
            LOGI("FuseFixer disabled by config in %s", static_cast<const char *>(process_name));
        }
    }

    RAIIFD module_dir = api->getModuleDir(); // keep alive during preSpecialize
    tryLoadDex(module_dir, package_name, process_name);
    callJavaPreSpecialize();
}

void ZygoteLoaderModule::postAppSpecialize(const zygisk::AppSpecializeArgs *args) {
    callJavaPostSpecialize();
    const bool uidFilterFinished = uidFilter.finish();
    if (fusefixerTarget && fusefixer_bridge_start()) {
        // The FuseFixer watcher and its Dobby hooks live in this module's
        // library; keep it mapped for this process.
        return;
    }
    if (uidFilterFinished) api->setOption(zygisk::DLCLOSE_MODULE_LIBRARY);
}

void ZygoteLoaderModule::preServerSpecialize(zygisk::ServerSpecializeArgs *args) {
    RAIIFD module_dir = api->getModuleDir(); // keep alive during preSpecialize
    tryLoadDex(module_dir, PACKAGE_SYSTEM_SERVER, PROCESS_SYSTEM_SERVER);
    callJavaPreSpecialize();
}

void ZygoteLoaderModule::postServerSpecialize(const zygisk::ServerSpecializeArgs *args) {
    callJavaPostSpecialize();
    api->setOption(zygisk::DLCLOSE_MODULE_LIBRARY);
}

bool testPackage(int packages_dir, const char *name) {
    return faccessat(packages_dir, name, F_OK, 0) == 0;
}

bool shouldEnable(int module_dir, const char *package_name) {
    RAIIFD<true> packages_dir = openat(module_dir, "packages", O_PATH | O_DIRECTORY);
    if (!packages_dir.isValid()) return false;
    return testPackage(packages_dir, package_name) ^
           testPackage(packages_dir, ALL_PACKAGES);
}

template<typename F>
jsize open_files(int dirfd, RAIILink<RAIIFile> *files, F filter = [](auto) { return true; }) {
    RAIILink<RAIIFile> *current = files;
    RAIILink<RAIIFile> *prev = nullptr;

    RAIIDir dir(dirfd);
    struct dirent64 *entry;
    jsize count = 0;
    while ((entry = readdir64(dir)) != nullptr) {
        if (entry->d_type == DT_REG && filter(entry->d_name)) {
            if (prev != nullptr) {
                current = new RAIILink<RAIIFile>();
                prev->next = current;
            }

            fatal_assert(current != nullptr); // always true
            current->value = new RAIIFile(dirfd, entry->d_name);

            prev = current;
            current = nullptr;
            count++;
        }
    }
    return count;
}

void ZygoteLoaderModule::tryLoadDex(
        int module_dir, const char *package_name, const char *process_name) {
    if (!shouldEnable(module_dir, package_name)) {
        return;
    }

    LOGD("Loading in %s", package_name);

    RAIILink<RAIIFile> files;
    jsize count = open_files(module_dir, &files, [](const char *name) {
        return strncmp(name, "classes", 7) == 0 && strstr(name, ".dex") != nullptr;
    });

    entrypoint = (jclass) env->NewGlobalRef(
            dex_load_and_init(
                    env, module_dir,
                    package_name, process_name,
                    &files, count
            )
    );
}

void ZygoteLoaderModule::callJavaPreSpecialize() {
    if (entrypoint != nullptr) {
        call_pre_specialize(env, entrypoint);
    }
}

void ZygoteLoaderModule::callJavaPostSpecialize() {
    if (entrypoint != nullptr) {
        call_post_specialize(env, entrypoint);

        env->DeleteGlobalRef(entrypoint);
        entrypoint = nullptr;
    }
}

REGISTER_ZYGISK_MODULE(ZygoteLoaderModule)

#include "uid_notification.hpp"
REGISTER_ZYGISK_COMPANION(hma_uid::notification::companion)
