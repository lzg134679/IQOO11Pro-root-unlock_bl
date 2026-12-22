#!/system/bin/sh
# =============================================================================
# UAR Unlock Helper -- 由 App 经 Shizuku.newProcess 在 shell 域启动
# 参数: $1=libdir(nativeLibraryDir) $2=workdir(/data/local/tmp) $3=max attempts
# 作用: ① 记录机型/版本信息（不做硬校验） ② 若已有临时 root 直接执行 stage
#       ③ 否则循环 GPU exploit 直至命中，命中后由 ROOT_CMD 以 root 执行 stage
# stage 负责: 备份/校验 devinfo -> 写 01 01 -> 回读校验 -> 清数据并重启
# =============================================================================
LIBDIR="$1"
WORK="${2:-/data/local/tmp}"
MAX="${3:-200}"
LOG="$WORK/uar_unlock.log"
STATUS="/sdcard/UAR_UNLOCK_STATUS.txt"
RESULT="$WORK/uar_unlock_result"

# ---- shell 域清数据 + 重启（uid 2000，binder 可用） ----
# stage 在 kernel 域执行时 cmd recovery / am 会报 Can't find service，
# 所以清数据必须由本脚本（Shizuku shell 域）完成，不能在 stage 里做。
do_shell_wipe() {
  echo "WIPING_DATA $(date)" > "$STATUS"
  echo "WIPING_DATA"
  sync
  OUT=$(/system/bin/cmd recovery wipe f2fs 2>&1)
  RC=$?
  echo "shell cmd recovery wipe rc=$RC out=$OUT"
  if [ "$RC" != "0" ]; then
    echo "MASTER_CLEAR_FALLBACK"
    OUT2=$(/system/bin/am broadcast -a android.intent.action.MASTER_CLEAR --user 0 2>&1)
    RC2=$?
    echo "MASTER_CLEAR rc=$RC2 out=$OUT2"
    if [ "$RC2" != "0" ]; then
      echo "WIPE_TRIGGER_FAILED"
      echo "WIPE_FAIL" > "$RESULT"
      echo "WIPE_FAIL $(date)" > "$STATUS"
      return 1
    fi
  fi
  echo "WIPE_TRIGGERED"
  echo "WIPE_TRIGGERED $(date)" > "$STATUS"
  sleep 6
  echo "REBOOTING"
  sync
  /system/bin/reboot
  return 0
}

exec >>"$LOG" 2>&1

echo ""
echo "=== UAR Unlock Helper (Shizuku shell mode) $(date) ==="
echo "id: $(id)"
echo "context: $(cat /proc/self/attr/current 2>/dev/null)"
echo "seccomp: $(grep -i seccomp /proc/self/status | tr '\n' ' ')"

rm -f "$RESULT"

# ---- 仅记录机型/版本信息（不做硬校验，风险由 App 的五个强制弹窗提示） ----
SN=$(getprop ro.serialno 2>/dev/null | tr -d '\r\n')
VER=$(getprop ro.build.display.id 2>/dev/null | tr -d '\r\n')
echo "serial=$SN version=$VER"

EXP="$WORK/uar_exploit"
ROOTME="$WORK/uar_rootme"
STAGE="$WORK/uar_unlock_stage.sh"
cp -f "$LIBDIR/libexploit.so" "$EXP" || { echo "cp exploit failed"; echo "CP_FAIL" > "$RESULT"; exit 1; }
# 临时 root 桥接（GhostLock / UAR）：uar_rootme 是桥接脚本，不能覆盖成 GPU rootme ELF
ROOT_BRIDGE=0
CB=$(cat /proc/sys/kernel/random/boot_id 2>/dev/null | tr -d '\r\n')
for HF in "$WORK/gl_root_active" "$WORK/uar_root_active"; do
  if [ -f "$HF" ]; then
    GB=$(cat "$HF" 2>/dev/null | tr -d '\r\n')
    if [ -n "$CB" ] && [ "$GB" = "$CB" ]; then ROOT_BRIDGE=1; fi
  fi
done
if [ "$ROOT_BRIDGE" = "1" ]; then
  echo "root bridge active (ghost/uar): keep $ROOTME proxy"
else
  cp -f "$LIBDIR/librootme.so" "$ROOTME" || { echo "cp rootme failed"; echo "CP_FAIL" > "$RESULT"; exit 1; }
fi
cp -f "$LIBDIR/libunlock_stage.so" "$STAGE" || { echo "cp stage failed"; echo "CP_FAIL" > "$RESULT"; exit 1; }
chmod 755 "$EXP" "$ROOTME" "$STAGE" 2>/dev/null
ls -l "$EXP" "$ROOTME" "$STAGE"

# ---- 若当前已有临时 root，直接执行 stage（命中过 exploit 的同一 boot 内） ----
if [ -x "$ROOTME" ]; then
  R=$(echo id | "$ROOTME" 2>/dev/null)
  case "$R" in
    *uid=0*)
      echo "root already active: $R"
      echo "ROOT_ACTIVE" > "$STATUS"
      echo "sh $STAGE $WORK" | "$ROOTME"
      RC=$?
      echo "stage direct exit rc=$RC"
      if [ -f "$RESULT" ]; then
        R=$(cat "$RESULT" 2>/dev/null)
        echo "result=$R"
        if [ "$R" = "WRITTEN_OK" ]; then
          # devinfo 已写入，清数据改在 shell 域执行（kernel 域 binder 不可用）
          do_shell_wipe
        fi
        exit 0
      fi
      echo "STAGE_NO_RESULT" > "$RESULT"
      exit 1
      ;;
  esac
fi

# ---- 否则循环 GPU exploit 获取临时 root ----
i=0
while [ "$i" -lt "$MAX" ]; do
  i=$((i+1))
  echo "--- unlock attempt $i/$MAX $(date +%H:%M:%S) ---"
  echo "RUNNING attempt $i/$MAX $(date +%H:%M:%S)" > "$STATUS"

  input keyevent KEYCODE_WAKEUP 2>/dev/null
  svc power stayon true 2>/dev/null
  screenrecord --time-limit 2 "$WORK/.uar_w.mp4" >/dev/null 2>&1 &
  sleep 1

  OUT=$(ROOT_CMD="sh $STAGE $WORK" timeout 110 "$EXP" 2>&1)
  echo "$OUT" | grep -E "GPU R/W ready|patched|uid=0|exhausted|stext|signal|ROOT_CMD" | head -10

  if [ -f "$RESULT" ]; then
    R=$(cat "$RESULT" 2>/dev/null)
    echo "stage result=$R"
    if [ "$R" = "WRITTEN_OK" ]; then
      # devinfo 已写入，清数据改在 shell 域执行（kernel 域 binder 不可用）
      do_shell_wipe
    fi
    exit 0
  fi
  # stage 若已经写入 devinfo 并交由 shell 域清数据/重启，设备可能很快离线；若还能返回且无 result 则重试
  echo "attempt $i failed, retrying..."
  sleep 1
done

echo "FAILED after $MAX attempts" > "$STATUS"
echo "FAILED" > "$RESULT"
exit 1
