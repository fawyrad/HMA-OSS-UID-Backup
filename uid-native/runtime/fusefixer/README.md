# FuseFixer (Zygisk integration source)

Based on [5ec1cff/FuseFixer](https://github.com/5ec1cff/FuseFixer) revision
`3574975245458c84b464799b593815895deb984a` (r38). The native hook source is
compiled directly into HMA's Zygisk loader; Dobby is used as the inline hook
engine instead of LSPosed's native hook API.

Local changes:
- detect `libfuse_jni.so` from its `DT_SONAME` as well as its path, so libraries
  embedded in an APK (`extractNativeLibs=false`) are found;
- expose `fusefixer_try_install()` for the HMA native bridge to call;
- keep the original FuseFixer comparison/hook logic.

Dobby is distributed under Apache-2.0; see `uid-native/prebuilt/LICENSE-dobby`.
