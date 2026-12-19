package icu.nullptr.hidemyapplist.common

/**
 * Packages that get the newer file-view and UID-association hiding layers.
 * Other callers keep the older, timing-friendly HMA filtering path.
 */
object HmaTargets {
    const val HMA_DETECTOR = "com.wuying.hmadetector"
    const val HMAL_DETECTOR = "wu.hmal.detector"

    val packages: Set<String> = setOf(HMA_DETECTOR, HMAL_DETECTOR)

    fun isTarget(packageName: String?): Boolean = packageName in packages
}
