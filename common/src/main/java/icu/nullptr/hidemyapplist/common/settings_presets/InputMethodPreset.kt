package icu.nullptr.hidemyapplist.common.settings_presets

import android.provider.Settings
import icu.nullptr.hidemyapplist.common.Constants

class InputMethodPreset : BasePreset(NAME) {
    companion object {
        const val NAME = "input_method"

        /**
         * Gboard is kept as the historical fallback for devices where no
         * vendor input method can be resolved.
         */
        const val GBOARD_COMPONENT =
            "com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME"

        /**
         * Input methods that are normally preinstalled by the OEM.
         *
         * The list is only used to prefer a plausible fake keyboard and to
         * label entries in the manager. The actual component is resolved from
         * the input methods installed on the device, so a wrong or outdated
         * class name here can never leak to a detector.
         */
        private val VENDOR_INPUT_METHODS = setOf(
            "com.google.android.inputmethod.latin",
            "com.android.inputmethod.latin",
            "com.samsung.android.honeyboard",
            "com.sec.android.inputmethod",
            "com.baidu.input_mi",
            "com.sohu.inputmethod.sogou.xiaomi",
            "com.iflytek.inputmethod.miui",
            "com.baidu.input_huawei",
            "com.huawei.ohos.inputmethod",
            "com.baidu.input_hihonor",
            "com.baidu.input_honor",
            "com.iflytek.inputmethod",
            "com.sohu.inputmethod.sogou.huawei",
            "com.baidu.input_oppo",
            "com.sohu.inputmethod.sogouoem",
            "com.baidu.input_vivo",
            "com.sohu.inputmethod.sogou.vivo",
            "com.vivo.ai.ime.nex",
            "com.meizu.flyme.input",
            "com.sonyericsson.textinput.uxp",
            "com.lge.ime",
            "com.motorola.inputmethod.ime",
            "com.transsion.inputmethod",
        )

        private val VENDOR_PREFIXES = arrayOf(
            "com.baidu.input_",
            "com.sohu.inputmethod.sogou",
            "com.iflytek.inputmethod",
            "com.huawei.ohos.inputmethod",
            "com.vivo.ai.ime",
            "com.oppo.inputmethod",
            "com.coloros.inputmethod",
        )

        fun isVendorInputMethod(packageName: String?): Boolean {
            if (packageName == null) return false
            return packageName in VENDOR_INPUT_METHODS ||
                    VENDOR_PREFIXES.any { packageName.startsWith(it) }
        }
    }

    override val settingsKVPairs = listOf(
        ReplacementItem(
            Settings.Secure.DEFAULT_INPUT_METHOD,
            GBOARD_COMPONENT,
            Constants.SETTINGS_SECURE,
            connectToHook = true,
        ),
        ReplacementItem(
            Settings.Secure.TTS_DEFAULT_SYNTH,
            "com.google.android.tts",
            Constants.SETTINGS_SECURE,
        ),
        ReplacementItem(
            Settings.Secure.ENABLED_INPUT_METHODS,
            null,
            Constants.SETTINGS_SECURE,
            connectToHook = true,
        )
    )
}
