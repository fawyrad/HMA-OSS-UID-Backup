package org.frknkrc44.hma_oss.zygote.hook

import org.frknkrc44.hma_oss.zygote.util.Logcat.logD
import org.frknkrc44.hma_oss.zygote.util.UidPackageResolution
import org.frknkrc44.hma_oss.zygote.util.ZLUtils.getArgument
import org.frknkrc44.hma_oss.zygote.util.ZygoteConstants.COMPUTER_CLASS
import org.frknkrc44.hma_oss.zygote.util.ZygoteConstants.COMPUTER_ENGINE_CLASS
import org.frknkrc44.hma_oss.zygote.util.ZygoteConstants.IPACKAGE_MANAGER_BASE_CLASS
import org.frknkrc44.hma_oss.zygote.util.ZygoteConstants.PACKAGE_MANAGER_SERVICE_CLASS

/**
 * Covers the package-manager methods that map UIDs to package names and back.
 *
 * Native code can call IPackageManager through raw Binder transactions. These
 * queries are separate from package-info filtering, so without these hooks a
 * detector can still discover a hidden package's UID, or turn a UID into the
 * hidden package name, even while getPackageInfo is filtered.
 */
class PmsHookUid : IFrameworkHook {
    override val TAG = "PmsHookUid"

    private val packageManagerClasses = arrayOf(
        IPACKAGE_MANAGER_BASE_CLASS,
        PACKAGE_MANAGER_SERVICE_CLASS,
        COMPUTER_ENGINE_CLASS,
        COMPUTER_CLASS,
    )

    override fun load() {
        hooker.apply {
            hookAfter(
                packageManagerClasses,
                arrayOf("getNameForUid"),
                1,
            ) { methodName, _, hookData ->
                val name = hookData.result as? String ?: return@hookAfter
                val callers = getTargetCallers()
                if (callers.isEmpty()) return@hookAfter

                val pkg = name.removePrefix("shared:")
                if (callers.any { service.shouldHide(it, pkg) }) {
                    hookData.result = null
                    logD(TAG) {
                        "@$methodName: hid UID name $name from ${callers.contentToString()}"
                    }
                }
            }

            hookAfter(
                packageManagerClasses,
                arrayOf("getPackagesForUid"),
                1,
            ) { methodName, _, hookData ->
                if (UidPackageResolution.isResolving()) return@hookAfter

                @Suppress("UNCHECKED_CAST")
                val packages = hookData.result as? Array<String> ?: return@hookAfter
                val callers = getTargetCallers()
                if (callers.isEmpty()) return@hookAfter

                val filtered = packages.filterNot { pkg ->
                    callers.any { service.shouldHide(it, pkg) }
                }
                if (filtered.size != packages.size) {
                    hookData.result = filtered.takeIf { it.isNotEmpty() }?.toTypedArray()
                    logD(TAG) {
                        "@$methodName: hid UID packages " +
                            "${packages.contentToString()} -> $filtered " +
                            "from ${callers.contentToString()}"
                    }
                }
            }

            hookAfter(
                packageManagerClasses,
                arrayOf("getPackageUid"),
                3,
            ) { methodName, frame, hookData ->
                val packageName = frame.getArgument(1) as? String ?: return@hookAfter
                val callers = getTargetCallers()
                if (callers.isEmpty()) return@hookAfter

                if (callers.any { service.shouldHide(it, packageName) }) {
                    hookData.result = -1
                    logD(TAG) {
                        "@$methodName: hid package UID for $packageName " +
                            "from ${callers.contentToString()}"
                    }
                }
            }

            hookAfter(
                packageManagerClasses,
                arrayOf("getPackageGids"),
                3,
            ) { methodName, frame, hookData ->
                val packageName = frame.getArgument(1) as? String ?: return@hookAfter
                val callers = getTargetCallers()
                if (callers.isEmpty()) return@hookAfter

                if (callers.any { service.shouldHide(it, packageName) }) {
                    hookData.result = null
                    logD(TAG) {
                        "@$methodName: hid package GIDs for $packageName " +
                            "from ${callers.contentToString()}"
                    }
                }
            }

            hookAfter(
                packageManagerClasses,
                arrayOf("getNamesForUids"),
                1,
            ) { methodName, frame, hookData ->
                val uids = frame.getArgument(1) as? IntArray ?: return@hookAfter
                @Suppress("UNCHECKED_CAST")
                val names = hookData.result as? Array<String?> ?: return@hookAfter
                val callers = getTargetCallers()
                if (callers.isEmpty()) return@hookAfter

                var filteredEntryCount = 0
                for (i in names.indices) {
                    val name = names[i]?.takeIf { it.isNotEmpty() } ?: continue
                    val pkg = name.removePrefix("shared:")
                    if (callers.any { service.shouldHide(it, pkg) }) {
                        names[i] = ""
                        filteredEntryCount++
                    }
                }

                if (filteredEntryCount > 0) {
                    logD(TAG) {
                        "@$methodName: hid $filteredEntryCount names " +
                            "for uids ${uids.contentToString()} from ${callers.contentToString()}"
                    }
                    service.increasePMFilterCount(callers.first(), filteredEntryCount)
                }
            }

            hookAfter(
                packageManagerClasses,
                arrayOf("getAllPackages"),
                0,
            ) { methodName, _, hookData ->
                val callers = getTargetCallers()
                if (callers.isEmpty()) return@hookAfter

                val original = hookData.result
                val filtered = filterHiddenPackages(original, callers)
                if (filtered !== original) {
                    hookData.result = filtered
                    logD(TAG) { "@$methodName: filtered package enumeration for ${callers.contentToString()}" }
                    service.increasePMFilterCount(callers.first())
                }
            }
        }
    }
}
