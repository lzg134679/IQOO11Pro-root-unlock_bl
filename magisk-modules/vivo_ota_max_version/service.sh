#!/system/bin/sh
# 开机完成后复查并兜底重写一次版本属性，记录日志
MODDIR=${0%/*}
LOG="$MODDIR/apply.log"

log() { echo "[$(date '+%m-%d %H:%M:%S')] $*" >> "$LOG" 2>/dev/null; }

. "$MODDIR/values.conf" 2>/dev/null

RP="$(command -v resetprop 2>/dev/null)"
[ -n "$RP" ] || RP=/product/bin/resetprop
[ -x "$RP" ] || RP=/data/adb/magisk/resetprop

# 等待开机完成（最多 120s）
i=0
while [ "$(getprop sys.boot_completed)" != "1" ] && [ $i -lt 120 ]; do
  sleep 2
  i=$((i + 2))
done

cur="$(getprop ro.vivo.product.version)"
log "service check: current=$cur"

if [ "$cur" != "$FAKE_FULL" ]; then
  log "version not faked, re-applying"
  "$RP" ro.vivo.product.version "$FAKE_FULL"
  "$RP" ro.build.version.bbk "$FAKE_FULL"
  "$RP" ro.vivo.product.version.incremental "$FAKE_INCR"
  "$RP" ro.vivo.carton.version "$FAKE_FULL"
  "$RP" ro.build.display.id "$FAKE_DISPLAY"
  "$RP" ro.vivo.build.version "$FAKE_DISPLAY"
  "$RP" ro.vivo.build.version.incremental "$FAKE_BUILD_INCR"
  log "after re-apply: $(getprop ro.vivo.product.version)"
else
  log "version spoof OK: $cur"
fi

exit 0
