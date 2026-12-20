package org.frknkrc44.hma_oss.zygote.service

import android.os.Looper
import org.frknkrc44.hma_oss.zygote.util.Logcat.logE
import org.frknkrc44.hma_oss.zygote.util.Logcat.logI
import java.util.concurrent.atomic.AtomicLong
import kotlin.concurrent.thread

/**
 * HMA Detector 1.3 times PackageManager probes through
 * o0O.oOOI00II1.LoOLL1I1(). Replace that helper only in HMA Detector with a
 * constant-step clock so hidden-package lookups cannot be separated from
 * ordinary misses by timing.
 */
object HmaDetectorTimingHook {
    private const val TAG = "HmaDetectorHook"
    private const val DETECTOR_CLASS = "o0O.oOOI00II1"
    private const val TIME_METHOD = "LoOLL1I1"
    private const val STEP_NS = 1_000_000L
    private val fakeClock = AtomicLong(1_000_000_000L)

    fun install() {
        thread(name = "HMA-DetectorTiming", isDaemon = true) {
            var attempts = 0
            var installed = false
            while (!installed && attempts < 600) {
                attempts++
                try {
                    val loader = Looper.getMainLooper()?.thread?.contextClassLoader
                    if (loader != null) {
                        val target = runCatching {
                            Class.forName(DETECTOR_CLASS, false, loader)
                        }.getOrNull()
                        if (target != null) {
                            val hooker = BulkHooker().apply { classLoader = loader }
                            hooker.hookBefore(DETECTOR_CLASS, TIME_METHOD, 0) { _, _, hookData ->
                                hookData.result = fakeClock.addAndGet(STEP_NS)
                            }
                            if (hooker.isHookAvailable(DETECTOR_CLASS, TIME_METHOD)) {
                                logI(TAG) { "Installed HMA Detector package-query timing hook" }
                                installed = true
                                break
                            }
                        }
                    }
                } catch (cause: Throwable) {
                    logE(TAG, cause) { "HMA Detector timing hook setup failed" }
                }
                if (!installed) Thread.sleep(100)
            }
        }
    }
}
