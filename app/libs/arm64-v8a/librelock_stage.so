#!/system/bin/sh
# =============================================================================
# UAR Relock Stage -- 以 root 身份执行（由 rootme 桥接调起）
# 作用: 把 devinfo 的 0x0D/0x0E 从 01 01 写回原厂 00 00（回锁 BL）
#       仅写 devinfo；清数据与重启由调用方 relock_script.sh 在 shell 域执行
# 注意: 本 stage 可能被 kernel 域 rootme 执行，kernel 域 binder 不匹配，
#       所以绝不在此调用 cmd recovery / am，只做 devinfo 读写。
# =============================================================================
WORK="${1:-/data/local/tmp}"
SC=/sdcard
LOG="$SC/uar_relock_stage.log"
RESULT="$WORK/uar_relock_result"
STATUS="$SC/UAR_RELOCK_STATUS.txt"
DEV=/dev/block/by-name/devinfo

exec >>"$LOG" 2>&1

echo ""
echo "=== UAR RELOCK STAGE $(date) ==="
echo "id: $(id)"
echo "context: $(cat /proc/self/attr/current 2>/dev/null)"

rm -f "$RESULT"

if [ "$(id -u)" != "0" ]; then
  echo "ABORT_NOT_ROOT"
  echo "ABORT_NOT_ROOT" > "$RESULT"
  exit 1
fi

# ---- 备份并校验当前 devinfo ----
echo "BACKUP_DEVINFO"
dd if=$DEV of=$WORK/devinfo_relock_orig.bin bs=4096 count=1 2>/dev/null
sync
SZ=$(wc -c < $WORK/devinfo_relock_orig.bin 2>/dev/null | tr -d ' ')
echo "backup_size=$SZ"
if [ "$SZ" != "4096" ]; then
  echo "ABORT_READ size=$SZ"
  echo "BAD_READ" > "$RESULT"
  exit 1
fi

MAGIC=$(od -A n -t x1 -N 13 $WORK/devinfo_relock_orig.bin | tr -d ' \n')
echo "magic=$MAGIC"
if [ "$MAGIC" != "414e44524f49442d424f4f5421" ]; then
  echo "ABORT_MAGIC"
  echo "BAD_MAGIC" > "$RESULT"
  exit 1
fi

F=$(od -A n -t x1 -j 13 -N 2 $WORK/devinfo_relock_orig.bin | tr -d ' \n')
echo "flags=$F"
if [ "$F" = "0000" ]; then
  echo "ALREADY_LOCKED: devinfo 已是 00 00，不重复写入、不清数据"
  echo "ALREADY_LOCKED" > "$RESULT"
  echo "ALREADY_LOCKED $(date)" > "$STATUS"
  exit 0
fi
if [ "$F" != "0101" ]; then
  echo "ABORT_ODD_FLAGS=$F"
  echo "ODD_FLAGS" > "$RESULT"
  exit 1
fi

# ---- 生成只差 2 字节的回锁镜像（01 01 -> 00 00）----
cp $WORK/devinfo_relock_orig.bin $WORK/devinfo_relock_new.bin
printf '\x00' | dd of=$WORK/devinfo_relock_new.bin bs=1 seek=13 conv=notrunc 2>/dev/null
printf '\x00' | dd of=$WORK/devinfo_relock_new.bin bs=1 seek=14 conv=notrunc 2>/dev/null
sync
DIFFN=$(cmp -l $WORK/devinfo_relock_orig.bin $WORK/devinfo_relock_new.bin 2>/dev/null | wc -l | tr -d ' ')
echo "diff_bytes=$DIFFN"
if [ "$DIFFN" != "2" ]; then
  echo "ABORT_DIFF=$DIFFN"
  echo "DIFF_FAIL" > "$RESULT"
  exit 1
fi

# ---- 写盘 + 回读逐字节校验 ----
echo "WRITING_DEVINFO"
dd if=$WORK/devinfo_relock_new.bin of=$DEV bs=4096 count=1 conv=notrunc 2>&1
sync
dd if=$DEV of=$WORK/devinfo_relock_after.bin bs=4096 count=1 2>/dev/null
sync
if cmp -s $WORK/devinfo_relock_new.bin $WORK/devinfo_relock_after.bin; then
  echo "WRITE_OK"
else
  echo "WRITE_MISMATCH"
  echo "WRITE_FAIL" > "$RESULT"
  echo "WRITE_FAIL $(date)" > "$STATUS"
  exit 1
fi
echo "WRITTEN_OK" > "$RESULT"
echo "WRITTEN_OK $(date)" > "$STATUS"
echo "DEVINFO_RELOCKED_WIPE_DEFERRED_TO_SHELL"
exit 0
