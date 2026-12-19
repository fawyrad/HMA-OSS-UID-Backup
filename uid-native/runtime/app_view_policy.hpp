#pragma once

#include <cstdint>
#include <cerrno>
#include <cstdio>
#include <cstdlib>
#include <cstring>
#include <dirent.h>
#include <string>
#include <utility>
#include <vector>
#include <unistd.h>

// Policy written by UidPolicyPublisher next to the per-UID hidden list. It
// describes the /data/app directories and package names that HMA hides from a
// target package. The root companion consumes it to build a truthful file
// observation view for that package's native code.
namespace hma_view {

struct Policy {
    bool present = false;
    std::vector<std::string> appDirectories;
    std::vector<std::string> hiddenPackages;
};

inline bool validGeneration(const char* generation) {
    return generation && generation[0] == 'g' &&
        strspn(generation, "g0123456789_") == strlen(generation);
}

inline bool readLine(FILE* file, std::string& line) {
    char buffer[1024];
    if (!fgets(buffer, sizeof(buffer), file)) return false;
    line.assign(buffer);
    while (!line.empty() && (line.back() == '\n' || line.back() == '\r')) {
        line.pop_back();
    }
    return true;
}

inline bool parseCount(const std::string& line, unsigned& value, unsigned long maximum=4096) {
    if (line.empty()) return false;
    char* end = nullptr;
    errno = 0;
    unsigned long parsed = strtoul(line.c_str(), &end, 10);
    if (errno || !end || *end || parsed > maximum) return false;
    value = unsigned(parsed);
    return true;
}

inline bool load(uint32_t uid, Policy& result) {
    result = Policy{};

    char bootId[64]{};
    FILE* bootFile = fopen("/proc/sys/kernel/random/boot_id", "re");
    if (!bootFile) return false;
    const bool haveBoot = fscanf(bootFile, "%63s", bootId) == 1;
    fclose(bootFile);
    if (!haveBoot) return false;

    DIR* directory = opendir("/data/misc");
    if (!directory) return false;

    char path[512]{};
    while (auto* entry = readdir(directory)) {
        if (strncmp(entry->d_name, "hide_my_applist_", 16)) continue;

        snprintf(path, sizeof(path), "/data/misc/%s/uid_scope/active", entry->d_name);
        FILE* active = fopen(path, "re");
        if (!active) continue;
        char policyBoot[64]{};
        char generation[96]{};
        const bool activeValid = fscanf(active, "%63s %95s", policyBoot, generation) == 2 &&
            !strcmp(policyBoot, bootId) && validGeneration(generation);
        fclose(active);
        if (!activeValid) continue;

        snprintf(path, sizeof(path), "/data/misc/%s/uid_scope/%s/view_%u",
            entry->d_name, generation, uid);
        FILE* file = fopen(path, "re");
        if (!file) continue;

        Policy policy;
        std::string line;
        unsigned fileUid = 0;
        unsigned directoryCount = 0;
        unsigned packageCount = 0;
        bool valid = readLine(file, line) && line == "HMA_VIEW_1" &&
            readLine(file, line) && parseCount(line, fileUid, 0x7fffffffUL) && fileUid == uid &&
            readLine(file, line) && parseCount(line, directoryCount);
        for (unsigned i = 0; valid && i < directoryCount; ++i) {
            if (!readLine(file, line) || line.empty() || line.size() > 255 ||
                line.find('/') != std::string::npos ||
                line.find('\n') != std::string::npos ||
                line.find('\r') != std::string::npos) {
                valid = false;
                break;
            }
            policy.appDirectories.push_back(line);
        }
        valid = valid && readLine(file, line) && parseCount(line, packageCount);
        for (unsigned i = 0; valid && i < packageCount; ++i) {
            if (!readLine(file, line) || line.empty() || line.size() > 512 ||
                line.find('\n') != std::string::npos ||
                line.find('\r') != std::string::npos) {
                valid = false;
                break;
            }
            policy.hiddenPackages.push_back(line);
        }
        fclose(file);
        if (valid) {
            policy.present = true;
            result = std::move(policy);
            closedir(directory);
            return true;
        }
    }

    closedir(directory);
    return false;
}

} // namespace hma_view
