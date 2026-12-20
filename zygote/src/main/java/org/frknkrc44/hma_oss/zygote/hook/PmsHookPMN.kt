package org.frknkrc44.hma_oss.zygote.hook

import org.frknkrc44.hma_oss.zygote.util.Logcat.logD
import org.frknkrc44.hma_oss.zygote.util.ZLUtils.getArgument

class PmsHookPMN : IFrameworkHook {
    override val TAG = "PmnHook"

    override fun load() {
        if (pmn == null) return

        hooker.apply {
            hookAfter(
                pmn!!.javaClass.name,
                "getNamesForUids",
            ) { methodName, frame, hookData ->
                val callers = getPackagesForUidLocal()
                if (callers.isEmpty()) return@hookAfter

                val uids = frame.getArgument(1) as? IntArray ?: return@hookAfter

                @Suppress("UNCHECKED_CAST")
                val names = hookData.result as? Array<String?> ?: return@hookAfter

                logD(TAG) {
                    "@$methodName: ${callers.contentToString()} requested info, " +
                            "uids: ${uids.contentToString()}, " +
                            "names: ${names.contentToString()}"
                }

                var filteredEntryCount = 0
                for (i in uids.indices) {
                    val name = names[i]?.takeIf { it.isNotEmpty() } ?: continue
                    val pkg = if (name.startsWith("shared:")) name.removePrefix("shared:") else name
                    if (callers.any { service.shouldHide(it, pkg) }) {
                        names[i] = ""
                        filteredEntryCount++
                    }
                }

                if (filteredEntryCount > 0) {
                    logD(TAG) {
                        "@$methodName: $filteredEntryCount entries filtered " +
                            "from ${callers.contentToString()}"
                    }

                    service.increasePMFilterCount(callers.first(), filteredEntryCount)
                }
            }

            // package_native is a raw Binder service. Native code can query
            // package UIDs without going through PackageManager, so cover it
            // as well as the regular package service.
            hookAfter(
                pmn!!.javaClass.name,
                "getPackageUid",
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
                pmn!!.javaClass.name,
                "getAllPackages",
                0,
            ) { methodName, _, hookData ->
                val callers = getTargetCallers()
                if (callers.isEmpty()) return@hookAfter

                val original = hookData.result
                val filtered = filterHiddenPackages(original, callers)
                if (filtered !== original) {
                    hookData.result = filtered
                    logD(TAG) { "@$methodName: filtered package_native enumeration for ${callers.contentToString()}" }
                    service.increasePMFilterCount(callers.first())
                }
            }
        }
    }
}
