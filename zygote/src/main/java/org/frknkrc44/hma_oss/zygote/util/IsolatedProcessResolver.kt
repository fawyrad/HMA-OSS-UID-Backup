package org.frknkrc44.hma_oss.zygote.util

import icu.nullptr.hidemyapplist.common.HmaTargets
import java.io.File

/**
 * Resolves an isolated process UID back to the package that owns the process.
 *
 * PackageManager returns no package names for isolated UIDs, which makes HMA's
 * normal caller resolution skip them. The owning package is still observable
 * from the process itself: isolated services normally use
 * "<package>:<service>" as their process name and map the owning APK from
 * /data/app. This resolver does not alter any app-facing data; it only lets
 * system_server's existing HMA scope decide whether that isolated caller is
 * covered by the same configured rules as its owning package.
 */
object IsolatedProcessResolver {
    private const val TAG = "IsolatedResolver"

    private val packageNameRegex =
        Regex("^[A-Za-z][A-Za-z0-9_]*(?:\\.[A-Za-z][A-Za-z0-9_]*)+$")

    fun isIsolatedUid(uid: Int): Boolean {
        if (uid < 0) return false
        val appId = uid % 100000
        // Android allocates app-zygote UIDs in 90000..98999 and isolated
        // process UIDs in 99000..99999. Both are outside the normal app range.
        return appId in 90000..99999
    }

    fun resolve(uid: Int, pid: Int): String? {
        if (!isIsolatedUid(uid) || pid <= 0) return null

        val fromCmdline = runCatching { resolveFromCmdline(pid) }.getOrNull()
        val fromMaps = runCatching { resolveFromMaps(pid) }.getOrNull()
        val packageName = fromCmdline ?: fromMaps ?: runCatching {
            resolveBarePackageName(pid)
        }.getOrNull()
        if (packageName != null && HmaTargets.isTarget(packageName)) {
            Logcat.logV(TAG) { "Resolved isolated uid $uid pid $pid to $packageName" }
            return packageName
        }
        return null
    }

    /**
     * useAppZygote services are forked from an app zygote that runs with the
     * owning application's UID. If /proc/<pid>/cmdline and maps do not expose
     * the package, walking the immediate parent chain still gives us that UID.
     */
    fun resolveOwnerUid(uid: Int, pid: Int): Int? {
        if (!isIsolatedUid(uid) || pid <= 0) return null

        var currentPid = pid
        repeat(3) {
            val parentPid = readStatusField(currentPid, "PPid:")?.toIntOrNull() ?: return null
            if (parentPid <= 1) return null

            val ownerUid = readStatusField(parentPid, "Uid:")?.toIntOrNull() ?: return null
            val appId = ownerUid % 100000
            if (appId in 10000..19999) return ownerUid
            if (appId !in 90000..99999) return null
            currentPid = parentPid
        }
        return null
    }

    private fun readStatusField(pid: Int, field: String): String? =
        runCatching {
            File("/proc/$pid/status").readLines()
                .firstOrNull { it.startsWith(field) }
                ?.substring(field.length)
                ?.trim()
                ?.split(Regex("\\s+"))
                ?.firstOrNull()
        }.getOrNull()

    private fun resolveFromCmdline(pid: Int): String? {
        val raw = File("/proc/$pid/cmdline").readBytes().toString(Charsets.UTF_8)
        val processName = raw.substringBefore('\u0000').trim()
        if (processName.isEmpty()) return null

        val candidate = processName.substringBefore(':').trim()
        if (candidate != processName && packageNameRegex.matches(candidate)) {
            return candidate
        }
        return null
    }

    private fun resolveBarePackageName(pid: Int): String? {
        val raw = File("/proc/$pid/cmdline").readBytes().toString(Charsets.UTF_8)
        val processName = raw.substringBefore('\u0000').trim()
        if (processName.isEmpty() || processName.contains(':')) return null
        return processName.takeIf { packageNameRegex.matches(it) }
    }

    private fun resolveFromMaps(pid: Int): String? {
        val maps = File("/proc/$pid/maps")
        if (!maps.canRead()) return null

        var found: String? = null
        maps.useLines { lines ->
            lines.forEach { line ->
                if (found != null) return@forEach
                val pathStart = line.indexOf("/data/app/")
                if (pathStart < 0) return@forEach

                val path = line.substring(pathStart).substringBefore(' ')
                val relative = path.substringAfter("/data/app/", "")
                val parts = relative.split('/')
                if (parts.size < 2) return@forEach

                val appDir = if (parts[0].startsWith("~~")) parts.getOrNull(1) else parts[0]
                val candidate = appDir?.substringBefore('-')?.trim()
                if (!candidate.isNullOrEmpty() && packageNameRegex.matches(candidate)) {
                    found = candidate
                }
            }
        }
        return found
    }
}
