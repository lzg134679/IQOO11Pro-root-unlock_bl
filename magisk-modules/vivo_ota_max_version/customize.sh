#!/system/bin/sh
# ============================================================
# vivo 禁用系统更新（版本号最大化）— 安装脚本
# 安装时读取真实版本号，自动生成"最大值"伪装版本并写入配置
# 目标机型：iQOO 11 Pro / PD2254 / PD2254D_A_15.2.12.2.W10
# ============================================================
SKIPUNZIP=0

ui_print "*******************************"
ui_print " vivo 禁用系统更新（版本号最大化）"
ui_print "*******************************"

# 机型前缀：本模块为 PD2254 定制，硬编码兜底，避免任何解析歧义
FALLBACK_PREFIX="PD2254D_A_"

# 读取真实版本（ro.vivo.product.version 形如 PD2254D_A_15.2.12.2.W10.V0101L47）
REAL_FULL="$(getprop ro.vivo.product.version)"
[ -n "$REAL_FULL" ] || REAL_FULL="$(getprop ro.build.version.bbk)"
if [ -z "$REAL_FULL" ]; then
  REAL_FULL="$(getprop ro.build.display.id)"
fi

# 型号前缀从 ro.build.display.id 推导（形如 PD2254D_A_15.2.12.2.W10），
# 避免在被 resetprop 污染的环境重装时从伪装版本误截断
SRC="$(getprop ro.build.display.id)"
[ -n "$SRC" ] || SRC="$REAL_FULL"

# 取"最后一个下划线且后跟数字"之前的部分：PD2254D_A_15.2.12.2.W10 -> PD2254D_A_
PREFIX="$(printf '%s' "$SRC" | sed 's/^\(.*_\)[0-9].*$/\1/')"

# 校验：前缀必须以 PD2254 开头且带下划线，否则回退硬编码
case "$PREFIX" in
  PD2254*_*_) : ;;
  *) PREFIX="$FALLBACK_PREFIX" ;;
esac

# 构造"最大值"版本
FAKE_FULL="${PREFIX}99.99.99.99.W99.V9999L999"
FAKE_INCR="99.99.99.99.W99.V9999L999"
FAKE_DISPLAY="${PREFIX}99.99.99.99.W99"
FAKE_BUILD_INCR="99.99.99.99.W99"

ui_print "- 真实版本: ${REAL_FULL:-未知}"
ui_print "- 型号前缀: $PREFIX"
ui_print "- 伪装版本: $FAKE_FULL"

# 写入配置（供 post-fs-data.sh / service.sh 复用）
cat > "$MODPATH/values.conf" <<EOF
FAKE_FULL=$FAKE_FULL
FAKE_INCR=$FAKE_INCR
FAKE_DISPLAY=$FAKE_DISPLAY
FAKE_BUILD_INCR=$FAKE_BUILD_INCR
EOF

# 写入 system.prop（Magisk 启动时会自动 resetprop）
cat > "$MODPATH/system.prop" <<EOF
ro.vivo.product.version=$FAKE_FULL
ro.build.version.bbk=$FAKE_FULL
ro.vivo.product.version.incremental=$FAKE_INCR
ro.vivo.carton.version=$FAKE_FULL
ro.build.display.id=$FAKE_DISPLAY
ro.vivo.build.version=$FAKE_DISPLAY
ro.vivo.build.version.incremental=$FAKE_BUILD_INCR
EOF

# 权限
if command -v set_perm_recursive >/dev/null 2>&1; then
  set_perm_recursive "$MODPATH" 0 0 0755 0644
  set_perm "$MODPATH/service.sh" 0 0 0755
  set_perm "$MODPATH/post-fs-data.sh" 0 0 0755
  set_perm "$MODPATH/customize.sh" 0 0 0755
fi

ui_print "- 已写入 system.prop / values.conf"
ui_print "- 重启后生效，可用 getprop ro.vivo.product.version 验证"
ui_print ""
