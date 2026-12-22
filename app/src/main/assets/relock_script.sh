#!/system/bin/sh
# =============================================================================
# UAR Relock Helper -- 由 App 经 Shizuku.newProcess 在 shell 域启动
# 参数: $1=libdir(nativeLibraryDir) $2=workdir(/data/local/tmp) $3=max attempts
# 作用: 复用已有临时 root（GhostLock/GPU/UAR 三方案统一桥接 uar_rootme），
#       不自动获取 root；无 root 返回 NO_ROOT，由 App 弹窗提示用户先获取。
#       root stage 只写 devinfo 00 00；清数据与重启由本脚本在 shell 域执行。
# stage 负责: 备份/校验 devinfo -> 写 00 00 -> 回读校验（不在此清数据）
# =============================================================================
LIBDIR="$1"
WORK="${2:-/data/local/tmp}"
MAX="${3:-200}"
LOG="$WORK/uar_relock.log"
STATUS="/sdcard/UAR_RELOCK_STATUS.txt"
RESULT="$WORK/uar_relock_result"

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
echo "=== UAR Relock Helper (Shizuku shell mode) $(date) ==="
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
STAGE="$WORK/uar_relock_stage.sh"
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
cp -f "$LIBDIR/librelock_stage.so" "$STAGE" || { echo "cp stage failed"; echo "CP_FAIL" > "$RESULT"; exit 1; }
chmod 755 "$EXP" "$ROOTME" "$STAGE" 2>/dev/null
ls -l "$EXP" "$ROOTME" "$STAGE"

# ---- 必须已有临时 root（3 种方案统一桥接为 uar_rootme）；不自动获取 ----
# App 层 checkRelockRoot() 已先检查；此处为脚本侧双保险。
ROOT_OK=0
if [ -x "$ROOTME" ]; then
  R=$(echo id | "$ROOTME" 2>/dev/null)
  case "$R" in
    *uid=0*) ROOT_OK=1; echo "root already active: $R" ;;
  esac
fi
if [ "$ROOT_OK" != "1" ]; then
  echo "NO_ROOT: 当前无临时 root，请先获取（GhostLock/GPU/UAR 任意一种）"
  echo "NO_ROOT" > "$STATUS"
  echo "NO_ROOT" > "$RESULT"
  exit 1
fi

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
