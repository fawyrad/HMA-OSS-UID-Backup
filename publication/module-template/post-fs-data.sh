#!/system/bin/sh

# Fallback for the case where Zygisk Next is flashed after HMA: seed its
# defaults before the daemon starts. Existing user choices are preserved.

ZYGISK_NEXT_CONFIG_DIR=/data/adb/zygisksu
ZYGISK_NEXT_MODULE_DIR=/data/adb/modules/zygisksu

if [ -d "$ZYGISK_NEXT_MODULE_DIR" ]; then
    mkdir -p "$ZYGISK_NEXT_CONFIG_DIR"
    [ -s "$ZYGISK_NEXT_CONFIG_DIR/memory_type" ] || echo 1 > "$ZYGISK_NEXT_CONFIG_DIR/memory_type"
    [ -s "$ZYGISK_NEXT_CONFIG_DIR/denylist_enforce" ] || echo 2 > "$ZYGISK_NEXT_CONFIG_DIR/denylist_enforce"
fi

unset ZYGISK_NEXT_CONFIG_DIR ZYGISK_NEXT_MODULE_DIR
