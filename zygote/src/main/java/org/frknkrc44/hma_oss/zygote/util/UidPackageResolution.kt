package org.frknkrc44.hma_oss.zygote.util

/**
 * Prevents HMA's own package-manager lookups from re-entering the
 * getPackagesForUid hook while it is resolving UIDs to package names.
 */
object UidPackageResolution {
    private val resolving = ThreadLocal.withInitial { false }

    fun isResolving(): Boolean = resolving.get()

    fun <T> guard(block: () -> T): T {
        val previous = resolving.get()
        resolving.set(true)
        return try {
            block()
        } finally {
            resolving.set(previous)
        }
    }
}
