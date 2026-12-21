#!/system/bin/sh
# =============================================================================
# UAR Unlock Stage -- 以 root 身份执行（由 exploit 的 ROOT_CMD 或 rootme 调起）
# 步骤: 校验 root 身份 -> 备份 devinfo -> 校验 magic/flags -> 写 01 01 -> 回读逐字节校验
#       -> 调 Android recovery 擦除全部数据 -> 重启
# 任何校验失败都会中止且不写盘/不重启，并把结果写入 $WORK/uar_unlock_result
# =============================================================================
WORK="${1:-/data/local/tmp}"
SC=/sdcard
LOG="$SC/uar_unlock_stage.log"
RESULT="$WORK/uar_unlock_result"
STATUS="$SC/UAR_UNLOCK_STATUS.txt"
DEV=/dev/block/by-name/devinfo

exec >>"$LOG" 2>&1

echo ""
echo "=== UAR UNLOCK STAGE $(date) ==="
echo "id: $(id)"
echo "context: $(cat /proc/self/attr/current 2>/dev/null)"

rm -f "$RESULT"

# ---- 1. 必须是 uid 0 ----
if [ "$(id -u)" != "0" ]; then
  echo "ABORT_NOT_ROOT"
  echo "ABORT_NOT_ROOT" > "$RESULT"
  exit 1
fi

# ---- 2. 仅记录机型 / 系统版本（不再硬校验） ----
SN=$(getprop ro.serialno 2>/dev/null | tr -d '\r\n')
VER=$(getprop ro.build.display.id 2>/dev/null | tr -d '\r\n')
echo "serial=$SN version=$VER"

# ---- 3. 备份并校验当前 devinfo ----
echo "BACKUP_DEVINFO"
dd if=$DEV of=$WORK/devinfo_stage_orig.bin bs=4096 count=1 2>/dev/null
sync
SZ=$(wc -c < $WORK/devinfo_stage_orig.bin 2>/dev/null | tr -d ' ')
echo "backup_size=$SZ"
if [ "$SZ" != "4096" ]; then
  echo "ABORT_READ size=$SZ"
  echo "BAD_READ" > "$RESULT"
  exit 1
fi

MAGIC=$(od -A n -t x1 -N 13 $WORK/devinfo_stage_orig.bin | tr -d ' \n')
echo "magic=$MAGIC"
if [ "$MAGIC" != "414e44524f49442d424f4f5421" ]; then
  echo "ABORT_MAGIC"
  echo "BAD_MAGIC" > "$RESULT"
  exit 1
fi

F=$(od -A n -t x1 -j 13 -N 2 $WORK/devinfo_stage_orig.bin | tr -d ' \n')
echo "flags=$F"
if [ "$F" = "0101" ]; then
  echo "ALREADY_UNLOCKED: devinfo 已是 01 01，不重复写入、不清数据"
  echo "ALREADY_UNLOCKED" > "$RESULT"
  echo "ALREADY_UNLOCKED $(date)" > "$STATUS"
  exit 0
fi
if [ "$F" != "0000" ]; then
  echo "ABORT_ODD_FLAGS=$F"
  echo "ODD_FLAGS" > "$RESULT"
  exit 1
fi

# ---- 4. 生成只差 2 字节的新镜像 ----
cp $WORK/devinfo_stage_orig.bin $WORK/devinfo_stage_new.bin
printf '\x01' | dd of=$WORK/devinfo_stage_new.bin bs=1 seek=13 conv=notrunc 2>/dev/null
printf '\x01' | dd of=$WORK/devinfo_stage_new.bin bs=1 seek=14 conv=notrunc 2>/dev/null
sync
DIFFN=$(cmp -l $WORK/devinfo_stage_orig.bin $WORK/devinfo_stage_new.bin 2>/dev/null | wc -l | tr -d ' ')
echo "diff_bytes=$DIFFN"
if [ "$DIFFN" != "2" ]; then
  echo "ABORT_DIFF=$DIFFN"
  echo "DIFF_FAIL" > "$RESULT"
  exit 1
fi

# ---- 5. 写盘 + 回读逐字节校验 ----
echo "UNLOCK_WRITTEN $(date)" > "$STATUS"
echo "WRITING_DEVINFO"
dd if=$WORK/devinfo_stage_new.bin of=$DEV bs=4096 count=1 conv=notrunc 2>&1
sync
dd if=$DEV of=$WORK/devinfo_stage_after.bin bs=4096 count=1 2>/dev/null
sync
if cmp -s $WORK/devinfo_stage_new.bin $WORK/devinfo_stage_after.bin; then
  echo "WRITE_OK"
else
  echo "WRITE_MISMATCH"
  echo "WRITE_FAIL" > "$RESULT"
  echo "WRITE_FAIL $(date)" > "$STATUS"
  exit 1
fi
echo "WRITTEN_OK" > "$RESULT"

# ---- 6. 清除全部数据并重启（Android 15 recovery wipe 命令） ----
echo "WIPING_DATA $(date)" > "$STATUS"
echo "WIPING_DATA"
sync
OUT=$(/system/bin/cmd recovery wipe f2fs 2>&1)
RC=$?
echo "cmd recovery wipe rc=$RC out=$OUT"
if [ "$RC" != "0" ]; then
  echo "MASTER_CLEAR_FALLBACK"
  OUT2=$(/system/bin/am broadcast -a android.intent.action.MASTER_CLEAR --user 0 2>&1)
  RC2=$?
  echo "MASTER_CLEAR rc=$RC2 out=$OUT2"
  if [ "$RC2" != "0" ]; then
    echo "WIPE_TRIGGER_FAILED"
    echo "WIPE_FAIL" > "$RESULT"
    echo "WIPE_FAIL $(date)" > "$STATUS"
    exit 1
  fi
fi
echo "WIPE_TRIGGERED"
echo "WIPE_TRIGGERED $(date)" > "$STATUS"
sleep 6
echo "REBOOTING"
sync
/system/bin/reboot
exit 0
