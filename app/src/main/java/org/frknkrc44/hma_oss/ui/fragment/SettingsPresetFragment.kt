package org.frknkrc44.hma_oss.ui.fragment

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.inputmethod.InputMethod
import android.view.inputmethod.InputMethodInfo
import android.view.inputmethod.InputMethodManager
import androidx.navigation.fragment.navArgs
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import icu.nullptr.hidemyapplist.common.settings_presets.InputMethodPreset
import icu.nullptr.hidemyapplist.service.ConfigManager
import icu.nullptr.hidemyapplist.ui.util.showToast
import org.frknkrc44.hma_oss.R
import org.frknkrc44.hma_oss.ui.adapter.SettingsPresetListAdapter

/**
 * Use the [SettingsPresetFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class SettingsPresetFragment : BaseSettingsPTFragment() {
    private val args by lazy { navArgs<SettingsPresetFragmentArgs>() }

    private val isInputMethodPreset by lazy {
        args.value.name == InputMethodPreset.NAME
    }

    override val adapter by lazy {
        SettingsPresetListAdapter(
            name = args.value.name,
            valueProvider = { item ->
                if (isInputMethodPreset && item.name == Settings.Secure.DEFAULT_INPUT_METHOD) {
                    getInputMethodPresetSummary()
                } else null
            },
            onItemClickListener = { item ->
                if (isInputMethodPreset && item.name == Settings.Secure.DEFAULT_INPUT_METHOD) {
                    showInputMethodPresetDialog()
                }
            },
        )
    }

    override val title by lazy { args.value.title }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (isInputMethodPreset) {
            binding.toolbar.subtitle = getString(R.string.input_method_preset_tip)
        }
    }

    override val menu = null

    private fun getInputMethodPresetSummary(): String {
        val selectedPackage = ConfigManager.inputMethodPresetPackage
            ?: return getString(R.string.input_method_preset_auto)

        val inputMethod = getInputMethodManager()
            ?.inputMethodList
            ?.firstOrNull { it.packageName == selectedPackage }

        return if (inputMethod != null) {
            "${inputMethod.loadLabel(requireContext().packageManager)} ($selectedPackage)"
        } else {
            getString(R.string.input_method_preset_missing, selectedPackage)
        }
    }

    private fun showInputMethodPresetDialog() {
        val inputMethodManager = getInputMethodManager() ?: return
        val packageManager = requireContext().packageManager
        val choices = mutableListOf<InputMethodChoice>()

        choices += InputMethodChoice(
            null,
            getString(R.string.input_method_preset_auto),
        )

        val installed = inputMethodManager.inputMethodList.ifEmpty {
            queryInstalledInputMethods(packageManager)
        }.sortedWith(
            compareByDescending<InputMethodInfo> {
                isSystemInputMethod(it.packageName)
            }.thenByDescending {
                InputMethodPreset.isVendorInputMethod(it.packageName)
            }.thenBy {
                it.loadLabel(packageManager).toString().lowercase()
            }
        )

        for (inputMethod in installed) {
            val label = inputMethod.loadLabel(packageManager)
            val tag = when {
                !isSystemInputMethod(inputMethod.packageName) ->
                    getString(R.string.input_method_preset_third_party)

                InputMethodPreset.isVendorInputMethod(inputMethod.packageName) ->
                    getString(R.string.input_method_preset_vendor)

                else -> getString(R.string.input_method_preset_system)
            }

            choices += InputMethodChoice(
                inputMethod,
                "$label\n${inputMethod.packageName} · $tag",
            )
        }

        val selectedPackage = ConfigManager.inputMethodPresetPackage
        val labels = choices.map { choice ->
            val selected = choice.inputMethod?.packageName == selectedPackage
            (if (selected) "✓ " else "") + choice.label
        }.toTypedArray()

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.input_method_preset_choose)
            .setItems(labels) { dialog, which ->
                val choice = choices[which]
                ConfigManager.inputMethodPresetPackage = choice.inputMethod?.packageName
                adapter.refresh()

                if (choice.inputMethod != null && !isSystemInputMethod(choice.inputMethod.packageName)) {
                    showToast(R.string.input_method_preset_third_party_warning)
                }

                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun getInputMethodManager() =
        requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager

    private fun queryInstalledInputMethods(packageManager: PackageManager): List<InputMethodInfo> =
        packageManager.queryIntentServices(
            Intent(InputMethod.SERVICE_INTERFACE),
            PackageManager.GET_META_DATA,
        ).mapNotNull { resolveInfo ->
            val serviceInfo = resolveInfo.serviceInfo ?: return@mapNotNull null
            InputMethodInfo(
                serviceInfo.packageName,
                serviceInfo.name,
                serviceInfo.loadLabel(packageManager),
                null,
            )
        }

    private fun isSystemInputMethod(packageName: String): Boolean = runCatching {
        val appInfo = requireContext().packageManager.getApplicationInfo(packageName, 0)
        appInfo.flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
    }.getOrDefault(false)

    private data class InputMethodChoice(
        val inputMethod: InputMethodInfo?,
        val label: String,
    )

    companion object {
        private const val ARG_PRESET_NAME = "name"
        private const val ARG_PRESET_TITLE = "title"

        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param name Name of the preset.
         * @param title Title of the preset.
         * @return A new instance of fragment SettingsPresetFragment.
         */
        @JvmStatic
        fun newInstance(name: String, title: String) =
            SettingsPresetFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PRESET_NAME, name)
                    putString(ARG_PRESET_TITLE, title)
                }
            }
    }
}
