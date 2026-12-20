#!/system/bin/sh
# 在 post-fs-data 阶段用 resetprop 写入伪装版本号（早于 zygote/system_server）
MODDIR=${0%/*}
LOG="$MODDIR/apply.log"

log() { echo "[$(date '+%m-%d %H:%M:%S')] $*" >> "$LOG" 2>/dev/null; }

. "$MODDIR/values.conf" 2>/dev/null

RP="$(command -v resetprop 2>/dev/null)"
[ -n "$RP" ] || RP=/product/bin/resetprop
[ -x "$RP" ] || RP=/data/adb/magisk/resetprop

apply_props() {
  "$RP" ro.vivo.product.version "$FAKE_FULL"
  "$RP" ro.build.version.bbk "$FAKE_FULL"
  "$RP" ro.vivo.product.version.incremental "$FAKE_INCR"
  "$RP" ro.vivo.carton.version "$FAKE_FULL"
  "$RP" ro.build.display.id "$FAKE_DISPLAY"
  "$RP" ro.vivo.build.version "$FAKE_DISPLAY"
  "$RP" ro.vivo.build.version.incremental "$FAKE_BUILD_INCR"
}

log "post-fs-data start, before=$(getprop ro.vivo.product.version)"
apply_props
log "after apply: $(getprop ro.vivo.product.version)"
