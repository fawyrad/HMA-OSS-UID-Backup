package org.frknkrc44.hma_oss.ui.adapter

import icu.nullptr.hidemyapplist.common.SettingsPresets
import icu.nullptr.hidemyapplist.common.settings_presets.ReplacementItem

class SettingsPresetListAdapter(
    name: String,
    private val valueProvider: ((ReplacementItem) -> String?)? = null,
    private val onItemClickListener: ((ReplacementItem) -> Unit)? = null,
) : BaseSettingsPTAdapter() {
    private val sourceItems by lazy {
        SettingsPresets.instance.getPresetByName(name)!!.settingsKVPairs.sortedBy { it.name }
    }

    override val items: MutableList<ReplacementItem> = mutableListOf()

    init {
        rebuild()
    }

    private fun rebuild() {
        items.clear()
        items.addAll(sourceItems.map { item ->
            valueProvider?.invoke(item)?.let { displayValue -> item.copy(value = displayValue) } ?: item
        })
    }

    fun refresh() {
        rebuild()
        notifyDataSetChanged()
    }

    override fun onItemClick(item: ReplacementItem) {
        onItemClickListener?.invoke(item)
    }
}
