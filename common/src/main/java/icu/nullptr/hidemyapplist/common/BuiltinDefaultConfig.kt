package icu.nullptr.hidemyapplist.common

/**
 * Default configuration shipped with both the manager app and the Zygisk
 * module, so a fresh installation hides the configured apps right after boot
 * without opening the manager first.
 *
 * Keep this JSON free of '$' and triple quotes; it is stored in a Kotlin raw
 * string literal.
 */
object BuiltinDefaultConfig {
    val json: String = """
        {
          "configVersion": 96,
          "detailLog": false,
          "uidFilterEnabled": true,
          "uidFilterRevision": 3,
          "defaultConfigUidFilterOptOut": false,
          "errorOnlyLog": false,
          "maxLogSize": 512,
          "forceMountData": false,
          "disableActivityLaunchProtection": false,
          "altAppDataIsolation": false,
          "altVoldAppDataIsolation": false,
          "skipSystemAppDataIsolation": true,
          "defaultConfig": null,
          "inputMethodPresetPackage": null,
          "ignoredPackagesForPresets": [
            "com.baidu.input_oppo"
          ],
          "templates": {
            "黑名单": {
              "isWhitelist": false,
              "appList": [
                "bin.mt.plus.canary",
                "org.frknkrc44.hma_oss",
                "me.yuki.fina",
                "com.sukisu.nova",
                "com.hidebox.onekey",
                "wu.keyChain.test",
                "com.github.android",
                "com.omarea.vtools",
                "io.github.k7767c.zen",
                "com.kiminonawa.HyperLight",
                "top.hookvip.pro",
                "com.eltavine.duckdetector",
                "luna.safe.luna",
                "io.github.vvb2060.mahoshojo",
                "io.github.peacegm365.dlmanagerenhance",
                "io.github.peacegm365.TaplusEnhance"
              ]
            },
            "白名单": {
              "isWhitelist": true,
              "appList": [
                "com.tencent.mobileqq",
                "com.tencent.mm",
                "com.eg.android.AlipayGphone"
              ]
            }
          },
          "settingsTemplates": {},
          "disabledHooks": [],
          "scope": {
            "com.tencent.tmgp.sgame": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "白名单"
              ],
              "applyPresets": [
                "accessibility_apps",
                "custom_rom",
                "detector_apps",
                "root_apps",
                "shizuku_dhizuku",
                "sus_apps",
                "xposed"
              ],
              "applySettingTemplates": [],
              "applySettingsPresets": [
                "accessibility",
                "dev_options"
              ],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [
                "com.tencent.gamehelper.smoba"
              ],
              "extraOppositeAppList": []
            },
            "com.android.safetycenter.resources": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "白名单"
              ],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            },
            "com.tencent.jkchess": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "白名单"
              ],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            },
            "com.taobao.taobao": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "白名单"
              ],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [
                "com.eg.android.AlipayGphone"
              ],
              "extraOppositeAppList": []
            },
            "com.eg.android.AlipayGphone": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "白名单"
              ],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [
                "com.eg.android.AlipayGphone",
                "com.taobao.taobao",
                "com.ct.client"
              ],
              "extraOppositeAppList": []
            },
            "com.ct.client": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "白名单"
              ],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [
                "com.eg.android.AlipayGphone"
              ],
              "extraOppositeAppList": []
            },
            "com.tencent.gamehelper.smoba": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "白名单"
              ],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [
                "com.tencent.tmgp.sgame"
              ],
              "extraOppositeAppList": []
            },
            "com.quark.browser": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "白名单"
              ],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            },
            "com.tencent.androidqqmail": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "白名单"
              ],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            },
            "com.tmri.app.main": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            },
            "com.openai.chatgpt": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            },
            "com.mfcloudcalculate.networkdisk": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "白名单"
              ],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            },
            "me.ele": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "白名单"
              ],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [
                "com.eg.android.AlipayGphone"
              ],
              "extraOppositeAppList": []
            },
            "luna.safe.luna": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "白名单"
              ],
              "applyPresets": [
                "accessibility_apps",
                "custom_rom",
                "detector_apps",
                "root_apps",
                "shizuku_dhizuku",
                "sus_apps",
                "xposed"
              ],
              "applySettingTemplates": [],
              "applySettingsPresets": [
                "accessibility",
                "dev_options"
              ],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            },
            "com.miui.securitymanager": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "白名单"
              ],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            },
            "com.chunqiunativecheck": {
              "uidFilterForApp": true,
              "useWhitelist": false,
              "excludeSystemApps": false,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [
                9997,
                3009
              ],
              "applyTemplates": [
                "黑名单"
              ],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            },
            "com.miui.guardprovider": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "白名单"
              ],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            },
            "com.miui.packageinstaller": {
              "uidFilterForApp": true,
              "useWhitelist": false,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            },
            "com.xiaomi.shop": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "白名单"
              ],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            },
            "com.coolapk.market": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "白名单"
              ],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            },
            "com.miui.voiceassistProxy": {
              "uidFilterForApp": true,
              "useWhitelist": false,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            },
            "com.eltavine.duckdetector": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "白名单"
              ],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            },
            "com.ss.android.ugc.aweme.lite": {
              "uidFilterForApp": true,
              "useWhitelist": true,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "白名单"
              ],
              "applyPresets": [
                "accessibility_apps",
                "custom_rom",
                "detector_apps",
                "root_apps",
                "shizuku_dhizuku",
                "sus_apps",
                "xposed"
              ],
              "applySettingTemplates": [],
              "applySettingsPresets": [
                "accessibility",
                "dev_options",
                "input_method"
              ],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            },
            "com.maple.detect": {
              "uidFilterForApp": true,
              "useWhitelist": false,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "黑名单"
              ],
              "applyPresets": [
                "accessibility_apps",
                "custom_rom",
                "detector_apps",
                "root_apps",
                "shizuku_dhizuku",
                "sus_apps",
                "xposed"
              ],
              "applySettingTemplates": [],
              "applySettingsPresets": [
                "accessibility",
                "dev_options"
              ],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            },
            "com.envdetector": {
              "uidFilterForApp": true,
              "useWhitelist": false,
              "excludeSystemApps": true,
              "hideInstallationSource": false,
              "hideSystemInstallationSource": false,
              "excludeTargetInstallationSource": false,
              "invertActivityLaunchProtection": false,
              "excludeVoldIsolation": false,
              "restrictedZygotePermissions": [],
              "applyTemplates": [
                "黑名单"
              ],
              "applyPresets": [],
              "applySettingTemplates": [],
              "applySettingsPresets": [],
              "extraSettings": {
                "settingsList": []
              },
              "extraAppList": [],
              "extraOppositeAppList": []
            }
          }
        }
    """.trimIndent()

    /**
     * Returns a fresh copy marked as already applied, so the bundled defaults
     * are not restored again after the user intentionally removes all rules.
     */
    fun load(): JsonConfig = JsonConfig.parse(json).apply {
        builtinDefaultApplied = true
    }
}
