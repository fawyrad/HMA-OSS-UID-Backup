#!/system/bin/sh

# Seed Zygisk Next's persisted settings when the user has not configured them:
# memory_type=1      -> load modules into anonymous memory
# denylist_enforce=2 -> restore mounts only

ZYGISK_NEXT_CONFIG_DIR=/data/adb/zygisksu
ZYGISK_NEXT_MODULE_DIR=/data/adb/modules/zygisksu

if [ -d "$ZYGISK_NEXT_MODULE_DIR" ]; then
    mkdir -p "$ZYGISK_NEXT_CONFIG_DIR"
    if [ ! -s "$ZYGISK_NEXT_CONFIG_DIR/memory_type" ]; then
        echo 1 > "$ZYGISK_NEXT_CONFIG_DIR/memory_type"
    fi
    if [ ! -s "$ZYGISK_NEXT_CONFIG_DIR/denylist_enforce" ]; then
        echo 2 > "$ZYGISK_NEXT_CONFIG_DIR/denylist_enforce"
    fi
    ui_print "- Zygisk Next defaults ready (anonymous memory, unmount only)"
fi

unset ZYGISK_NEXT_CONFIG_DIR ZYGISK_NEXT_MODULE_DIR
