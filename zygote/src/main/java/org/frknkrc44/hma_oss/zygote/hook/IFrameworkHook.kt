package org.frknkrc44.hma_oss.zygote.hook

import android.os.Binder
import icu.nullptr.hidemyapplist.common.Constants
import icu.nullptr.hidemyapplist.common.HmaTargets
import icu.nullptr.hidemyapplist.common.settings_presets.ReplacementItem
import org.frknkrc44.hma_oss.zygote.service.UserService
import org.frknkrc44.hma_oss.zygote.util.IsolatedProcessResolver
import org.frknkrc44.hma_oss.zygote.util.Logcat.logI
import org.frknkrc44.hma_oss.zygote.util.ServiceUtils.binderLocalScope
import org.frknkrc44.hma_oss.zygote.util.UidPackageResolution

interface IFrameworkHook {
    @Suppress("PropertyName")
    val TAG: String

    val service get() = UserService.service!!
    val hooker get() = service.hooker
    val dataHolder get() = service.dataHolder
    val pms get() = service.pms
    val pmn get() = service.pmn
    val config get() = service.getConfig()
    val systemApps get() = service.systemApps

    fun getEnabledSettingsPresets(caller: String) =
        config.scope[caller]?.applySettingsPresets.orEmpty()

    fun load()

    fun loadWithMessage() {
        logI(TAG) { "Load hook" }

        load()
    }

    fun getPackagesForUidLocal(callingUid: Int = Binder.getCallingUid()): Array<String> {
        if (callingUid == Constants.UID_SYSTEM) return arrayOf()

        val packages = service.dataHolder.getOrPutUidPackageCache(callingUid) {
            UidPackageResolution.guard {
                binderLocalScope { service.pms.getPackagesForUid(callingUid) }
            }
        }
        if (packages.isNotEmpty()) return packages

        // Isolated processes have an isolated UID but no package-manager
        // identity. Resolve their owning package from /proc so the same HMA
        // scope applies to them as to the app that created them.
        if (callingUid == Binder.getCallingUid()) {
            val pid = Binder.getCallingPid()
            IsolatedProcessResolver.resolve(callingUid, pid)?.let {
                return arrayOf(it)
            }
            IsolatedProcessResolver.resolveOwnerUid(callingUid, pid)?.let { ownerUid ->
                val ownerPackages = service.dataHolder.getOrPutUidPackageCache(ownerUid) {
                    UidPackageResolution.guard {
                        binderLocalScope { service.pms.getPackagesForUid(ownerUid) }
                    }
                }
                val targetPackages = ownerPackages.filter { HmaTargets.isTarget(it) }
                if (targetPackages.isNotEmpty()) return targetPackages.toTypedArray()
            }
        }
        return packages
    }

    fun getTargetCallers(): Array<String> =
        getPackagesForUidLocal().filter { HmaTargets.isTarget(it) }.toTypedArray()

    fun filterHiddenPackages(result: Any?, callers: Array<String>): Any? {
        if (callers.isEmpty()) return result
        return when (result) {
            is Array<*> -> {
                val packages = result.filterIsInstance<String>()
                val filtered = packages.filterNot { pkg ->
                    callers.any { service.shouldHide(it, pkg) }
                }
                if (filtered.size == packages.size) result else filtered.toTypedArray()
            }
            is Iterable<*> -> {
                val packages = result.filterIsInstance<String>()
                val filtered = packages.filterNot { pkg ->
                    callers.any { service.shouldHide(it, pkg) }
                }
                if (filtered.size == packages.size) result else filtered
            }
            else -> result
        }
    }

    fun handleSettings(caller: String, replacementItem: ReplacementItem): ReplacementItem? = null
}
