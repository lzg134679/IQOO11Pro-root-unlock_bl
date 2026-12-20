# Magisk 模块（**仅限解锁 BL 且已安装 Magisk 的环境使用**）

> **重要前提：本目录下的文件全部是 [Magisk](https://github.com/topjohnwu/Magisk) 模块，不是普通 APK，不能直接点击安装。**
> 它们必须在以下条件下使用：
> 1. **Bootloader 已解锁**（`ro.boot.flash.locked=0` / `verifiedbootstate=orange`）；
> 2. 设备已通过本项目的解锁流程解锁 BL，并已刷入 Magisk（修补 `init_boot` 或 `boot`，`magiskd` 正常运行）；
> 3. 通过 **Magisk App → 模块 → 从本地安装** 安装 zip，然后重启生效。
>
> **未解锁 BL 或未安装 Magisk 的设备请勿使用；Bootloader 锁定状态下刷入会触发 AVB 校验失败，导致无法开机。**

---

## 模块清单

| 模块 | 类型 | 用途 | 本仓库是否含 zip |
| :--- | :--- | :--- | :--- |
| `vivo_ota_max_version` | 自写（MIT） | 把系统版本号伪装为最大值，屏蔽 vivo 系统更新提示 | ✅ 含源码 + 可安装 zip |
| `YetAnotherBootloopProtector`（YABP） | 第三方 | 连续多次启动失败自动禁用所有模块，防止 bootloop | ❌ 仅提供上游仓库链接 |

---

## 1. vivo_ota_max_version（自写）

**作用**：把 7 个版本属性伪装为最大值 `PD2254D_A_99.99.99.99.W99.V9999L999`，让系统升级组件认为当前已是最新版本，从而消除「系统更新可用」提示。**它并不修改系统分区，只是通过 Magisk 的 `resetprop` 在运行时改写属性；卸载模块并重启即恢复原版本号。**

**适配机型**：iQOO 11 Pro（V2254A / PD2254），OriginOS 5 / Android 15，`PD2254D_A_15.2.12.2.W10`。

**机制**：
1. `customize.sh` 安装时从 `ro.build.display.id` 提取型号前缀（正则 `s/^\(.*_\)[0-9].*$/\1/`，避免被型号 `PD2254D` 内的数字误切），拼出最大值版本；带 `PD2254D_A_` 硬编码兜底；
2. `system.prop` 由 Magisk 自动 `resetprop`；
3. `post-fs-data.sh` 在开机早期再次 `resetprop`（早于 zygote）；
4. `service.sh` 开机完成后复查兜底并写 `apply.log`。

**覆盖属性**：`ro.vivo.product.version`、`ro.build.version.bbk`、`ro.vivo.product.version.incremental`、`ro.vivo.carton.version`、`ro.build.display.id`、`ro.vivo.build.version`、`ro.vivo.build.version.incremental`。

**安装**：Magisk App → 模块 → 从本地安装 `vivo_ota_max_version_v1.0.zip` → 重启。

**验证**：
```bash
adb shell getprop ro.vivo.product.version
# 预期：PD2254D_A_99.99.99.99.W99.V9999L999
```
打开「系统升级」应显示「系统已经是最新版本」。

**卸载**：Magisk App → 模块 → 关闭/删除该模块 → 重启，版本号恢复原值。

---

## 2. YetAnotherBootloopProtector（YABP，第三方，仅链接）

**作用**：防 bootloop 保底。连续 **3 次**启动未完成 → 给所有模块打 `disable` 标记；启动超时 100 秒 / zygote 反复重启 / SystemUI 异常 → 禁用全部模块并自动重启。支持白名单（`/data/adb/YABP/allowed-modules.txt`、`allowed-scripts.txt`），安装时可用音量键选择是否启用 SystemUI 监控（默认关闭）。

**上游仓库**：[Magisk-Modules-Alt-Repo/YetAnotherBootloopProtector](https://github.com/Magisk-Modules-Alt-Repo/YetAnotherBootloopProtector)

**为何本仓库不含其 zip**：该模块安装脚本 `customize.sh` 会调用 `verify.sh` 逐文件核对 `.sha256`，任何字节改动都会导致安装中止；为避免二次分发造成校验失败或版本落后，请直接到上游 Releases 下载官方原版 zip，并通过 Magisk App 安装。

---

## ⚠️ 使用说明与来源

这两个模块均为 **Magisk 模块**，仅在 **Bootloader 已解锁 + Magisk 环境** 下使用。

- `vivo_ota_max_version` 为本仓库收录的自写模块，按现状提供，未做任何适用性保证；
- `YetAnotherBootloopProtector`（YABP）为第三方模块，本仓库不分发其 zip，其功能、行为与许可均以[上游仓库](https://github.com/Magisk-Modules-Alt-Repo/YetAnotherBootloopProtector)说明为准。

本仓库仅为技术记录与文件归档，不对任何模块的正确性、安全性或由此产生的结果提供保证。是否使用、如何使用由使用者自行判断。
