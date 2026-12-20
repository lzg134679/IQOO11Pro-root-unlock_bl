**简体中文** ｜ [English](README_EN.md)

# 临时root-iQOO11Pro

> **iQOO 11 Pro（V2254A / PD2254D）临时 Root 获取 & Bootloader 解锁工具**  
> 一个基于 Shizuku 的免电脑安卓 App：点一下获取临时 root，再经 5 个强制阅读的风险弹窗完成 Bootloader 解锁。

<p align="center">
  <img src="docs/images/icon_1024.png" width="150" alt="App Icon">
</p>

> **⚠️ 高危操作警告（请务必阅读全文与 App 内全部提示）**  
> 本工具涉及 GPU 内核漏洞利用、修改 `devinfo` 分区以及清除全部用户数据。**仅在一台以下环境实测通过：**
> - 机型：**iQOO 11 Pro（V2254A / PD2254D）**
> - 系统：**OriginOS 5（Android 15）**，版本号 **PD2254D_A_15.2.12.2.W10**
> - 内核：**5.15.178-g3dc7c01077b8-dirty**
>
> **其他机型、其他系统版本未经验证，强行使用大概率变砖 / 无法开机。解锁 Bootloader 会清空手机上的所有数据且不可恢复，请务必先备份！本项目为未经验证的技术尝试记录，是否使用请自行评估风险。**

---

## ✨ 功能特性

- **一键获取临时 root**：无需电脑，通过 Shizuku 在 `shell` 域（UID 2000、`Seccomp_filters=0`）运行 GPU 漏洞利用，绕过 `untrusted_app` 的 seccomp 限制；成功后显示绿色「✓ 已有 root 权限」。
- **App 内解锁 Bootloader**：右上角「更多选项 → 解锁BL」，先自动校验临时 root 与 Bootloader 状态；通过后依次经过 **5 个强制阅读 2 秒的风险弹窗**（确认按钮倒计时结束才变红可点、取消按钮为绿色），确认后自动写入 `devinfo`、校验回读、清除数据并重启。
- **状态实时展示**：顶部显示 Shizuku 连接状态（未连接时提供「连接」按钮）；下方铺满剩余空间显示 root 状态面板，无 root 时展示风险提示与「一键执行」按钮。
- **安全兜底**：写入 `devinfo` 前先备份并做完整校验；若出现「设备已损坏 / 系统损坏」提示，可按弹窗指引手动选择「清除全部数据」恢复开机。
- **透明图标与简洁中文界面**：图标素材由 AI 生成、经去水印处理为透明背景，适配 iQOO 11 Pro 屏幕分辨率。

---

## 📱 界面截图

| 无 root 首页（含提示） | 获取临时 root 成功 | 解锁前预检提示 |
| :---: | :---: | :---: |
| <img src="docs/images/app_home_no_root.png" width="250"> | <img src="docs/images/app_root_success.png" width="250"> | <img src="docs/images/precheck_no_root.png" width="250"> |

解锁 Bootloader 的 5 个强制风险弹窗（每个需等待 2 秒倒计时结束，红色「确认」才可点击）：

| 1/5 指定机型 | 2/5 指定系统版本 | 3/5 清空所有数据 |
| :---: | :---: | :---: |
| <img src="docs/images/dialog1_model.png" width="250"> | <img src="docs/images/dialog2_version.png" width="250"> | <img src="docs/images/dialog3_wipe.png" width="250"> |

| 4/5 设备损坏保底说明 | 5/5 免责声明 |
| :---: | :---: |
| <img src="docs/images/dialog4_damage.png" width="250"> | <img src="docs/images/dialog5_disclaimer.png" width="250"> |

---

## 📋 使用前准备

1. **安装 Shizuku**（第三方开源软件）：从 [Shizuku Releases](https://github.com/RikkaApps/Shizuku/releases) 下载安装（本工具实测环境使用 v13.6.0）。
2. **启动 Shizuku 服务**（二选一）：
   - **手机端（推荐，无需电脑）**：设置 → 关于手机 → 连续点击版本号开启开发者选项 → 开发者选项 → 开启「无线调试」→ 打开 Shizuku → 选择「通过无线调试启动」→ 按提示完成配对码配对（通知栏中展开 Shizuku 配对通知输入 6 位配对码）→ 启动服务。建议授予 Shizuku 通知权限。
   - **ADB 方式**：USB 连接电脑并开启 USB 调试后，通过 Shizuku 官方文档中的 ADB 启动方式拉起服务。
3. **安装本工具**：安装 `prebuilt/iQOO11Pro-root-unlock-v4.7.apk`（或自行编译，见 [docs/BUILD.md](docs/BUILD.md)）。

> 注：Android 重启后 Shizuku 服务可能不会自动运行，需要重新按上述步骤启动；清空数据后已安装的应用（含 Shizuku 与本工具）也会被清除，需要重新安装。

---

## 🚀 使用说明

### 第一步：获取临时 root

1. 打开 **临时root-iQOO11Pro**；
2. 顶部应显示 **Shizuku 已连接**；若显示「Shizuku 未连接」，点击「连接」打开 Shizuku 启动服务后返回；
3. 点击底部蓝色 **「一键执行」** 按钮；首次使用会弹出 Shizuku 授权弹窗，请选择 **「始终允许」**；
4. 保持屏幕点亮、不要退出应用，等待自动重试。获取过程中手机**可能会重启**：
   - **重启说明本次获取临时 root 失败（并非成功）**，请重新打开应用再次尝试；
   - GPU 漏洞利用成功率较低（约 **10%**），同一启动周期内一次失败后建议重启手机再试；
   - **正常情况下成功获取临时 root 不会导致重启**；
5. 成功后底部变为绿色 **「✓ 已有 root 权限」**，并显示 `uid=0(root) ...`。
   > 临时 root 仅在内核内存中生效，**设备重启后失效**，需要重新点击「一键执行」。

### 第二步：解锁 Bootloader

1. 在保留临时 root 的状态下，点击右上角 **「⋮（更多选项）」→「解锁BL」**；
2. 应用会先自动校验状态，以下情况只弹提示、不会进入风险流程：
   - 已有 root 且 BL 未解锁 → 正常进入 5 个风险弹窗；
   - 当前无临时 root → 提示 **「当前无临时root权限，请先获取」**；
   - Bootloader 已经解锁 → 提示 **「当前 Bootloader 已经解锁」**（已解锁优先提示，无需重复解锁）；
3. 依次阅读并通过 5 个弹窗（每个弹窗强制阅读 2 秒，倒计时结束前「确认」为灰色不可点，结束后变红可点；「取消」为绿色，点击任一弹窗的取消都会中止操作）：
   1. **指定机型**：仅在 iQOO 11 Pro（V2254A / PD2254D）上验证，其他机型大概率变砖；
   2. **指定系统版本**：仅在 OriginOS 5（Android 15，系统版本号 15.2.12.2，内核 5.15.178-g3dc7c01077b8-dirty）验证，其他系统版本大概率变砖；
   3. **清空所有数据**：解锁会清空全部数据，请提前备份；清数据后会自动重启并进入首次开机引导；
   4. **设备损坏保底说明**：若重启后出现「设备已损坏 / 系统损坏」提示，这是非预期情况下清数据不彻底时的保底处理指引——请手动选择 **「清除全部数据」**（**切勿选择「修复系统」**）即可正常开机；正常情况下不会出现该提示，因为程序会在重启前自动清除数据；
   5. **免责声明**：确认自愿承担风险；
4. 点击最后一个弹窗的红色「确认」后，应用自动执行：写入 `devinfo`（仅修改 2 字节）→ 回读逐字节校验 → 自动清除数据 → 重启；
5. 等待重启并完成首次开机引导（可能需要几分钟，首次开机较慢）。解锁后可通过以下命令验证：

```bash
adb shell getprop ro.boot.flash.locked        # 0
adb shell getprop ro.boot.verifiedbootstate   # orange
adb shell getprop ro.boot.vbmeta.device_state # unlocked
```

> ⚠️ 若重启后出现「设备已损坏 / 系统损坏」界面：请务必选择 **「清除全部数据」**，不要选择「修复系统」。该提示是程序在非预期情况下清除数据不彻底时的保底处理路径。

### 解锁失败 / 无法开机怎么办？

- **获取临时 root 时手机重启**：属于漏洞利用失败的正常现象，重新打开 App 再点「一键执行」即可；
- **清除数据后首次开机慢**：首次启动需要初始化数据，请耐心等待；
- **需要重新回锁**：回锁同样存在较高风险，本工具未提供回锁按钮；如确需回锁，请在具备临时 root 且了解风险的前提下，将原厂 `devinfo` 备份写回并清除数据。

---

## ⚙️ 工作原理（简述）

1. **Shizuku 提权执行域**：通过 Shizuku 服务端以 `shell` 域（UID 2000，`Seccomp_filters=0`）派生进程，`vhangup` 等系统调用不再被 seccomp 拦截；相比之下普通应用（`untrusted_app`）会被 seccomp `SIGSYS` 拦截。
2. **临时 root**：在 shell 域运行 GPU exploit（基于 CVE-2025-21479，针对高通 Adreno GPU / `msm_kgsl`），命中后 patch `__arm64_sys_vhangup` 并执行以 root 身份运行的 `ROOT_CMD`，生成 `uid=0` 的 root 命令执行通道；`/data/local/tmp/uar_rootme` 可在本次启动内执行 root 命令。
3. **解锁 Bootloader**：校验状态后，以 root 读取并备份 `/dev/block/by-name/devinfo`（4 KB，magic `ANDROID-BOOT!`），确认 0x0D/0x0E 为 `00 00` 后仅将其改为 `01 01`，写入并回读逐字节比对；随后调用 Android recovery 擦除数据并重启，引导后 `flash.locked=0`、`verifiedbootstate=orange`、`vbmeta.device_state=unlocked`。

> 说明：解锁通过修改 `devinfo` 实现（`secure: yes` 不变，属于 Bootloader 状态 spoof），解锁后设备进入 orange 状态，可能会影响部分银行/支付/DRM 应用。

---

## 📁 项目结构

```text
.
├── README.md / README_EN.md        # 中文 / 英文说明（顶部有语言切换）
├── LICENSE                         # MIT License
├── docs/
│   ├── BUILD.md                    # 构建说明
│   └── images/                     # 截图与图标
├── magisk-modules/                 # Magisk 模块（解锁 BL + Magisk 后使用）
│   ├── README.md                   # 模块说明（自写模块 + YABP 链接）
│   ├── vivo_ota_max_version_v1.0.zip  # 自写模块可安装 zip
│   └── vivo_ota_max_version/       # 自写模块源码
├── app/
│   ├── apktool.yml                 # apktool 工程配置
│   ├── icon_1024.png               # 1024×1024 透明图标（已去水印）
│   ├── libs/arm64-v8a/
│   │   ├── libexploit.so           # GPU exploit（第三方，见致谢）
│   │   └── librootme.so            # root 命令执行小工具
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/uar/rootapp/MainActivity.java
│       ├── assets/
│       │   ├── root_script.sh      # 临时 root：一键执行脚本
│       │   ├── unlock_script.sh    # 解锁 BL：总控脚本（shell 域）
│       │   └── unlock_stage.sh     # 解锁 BL：root 阶段（写 devinfo + 清数据 + 重启）
│       └── res/mipmap-*/ic_launcher.png
└── prebuilt/
    └── iQOO11Pro-root-unlock-v4.7.apk   # 预编译签名安装包
```

---

## 🔨 构建

- 预编译 APK：`prebuilt/iQOO11Pro-root-unlock-v4.7.apk`（versionName 4.7 / versionCode 11）。
- 完整构建方法（Android Studio / apktool 命令行）见 **[docs/BUILD.md](docs/BUILD.md)**。
- **签名密钥不在仓库中**；预编译包使用仓库持有者的自用密钥签名，自行构建请使用你自己的 keystore，勿将 keystore/密码提交到仓库。

---

## 🧩 Magisk 模块（解锁 BL 后使用）

> **重要：本节两个都是 [Magisk](https://github.com/topjohnwu/Magisk) 模块，不是普通 APK，不能直接点击安装。**
> 必须先用本项目完成 **Bootloader 解锁**、设备安装 Magisk（`magiskd` 正常运行）后，在 **Magisk App → 模块 → 从本地安装** 刷入 zip 并重启。**BL 锁定状态下使用会触发 AVB 校验失败导致无法开机。**

| 模块 | 用途 | 获取方式 |
| :--- | :--- | :--- |
| **vivo_ota_max_version**（自写，含源码 + zip） | 把系统版本号伪装为最大值 `PD2254D_A_99.99.99.99.W99.V9999L999`，屏蔽 vivo 系统更新提示；不改系统分区，卸载并重启即恢复原版本号 | 本仓库 [`magisk-modules/`](magisk-modules/README.md) |
| **YetAnotherBootloopProtector**（YABP，第三方） | 连续 3 次启动失败自动禁用所有模块并重启，防止 bootloop | 上游 [Magisk-Modules-Alt-Repo/YetAnotherBootloopProtector](https://github.com/Magisk-Modules-Alt-Repo/YetAnotherBootloopProtector) |

- **vivo_ota_max_version**：适配 iQOO 11 Pro（PD2254）/ OriginOS 5（Android 15，`PD2254D_A_15.2.12.2.W10`）。安装时从 `ro.build.display.id` 提取型号前缀并拼出最大值，通过 `system.prop` + `post-fs-data.sh`（resetprop）+ `service.sh`（复查）三重写入 7 个版本属性。验证：`adb shell getprop ro.vivo.product.version` 应返回伪装值；「系统升级」显示「系统已经是最新版本」。
- **YABP**：本仓库不重复分发其 zip（其安装脚本会逐文件校验 `.sha256`，二次打包会安装失败），请直接到上游 Releases 下载官方原版，通过 Magisk App 安装。支持白名单与 SystemUI 监控（默认关闭）。
- 完整说明见 [`magisk-modules/README.md`](magisk-modules/README.md)。

---

## ⚠️ 已知限制

- 仅 **iQOO 11 Pro（V2254A / PD2254D）+ OriginOS 5（15.2.12.2 / Android 15）+ 内核 5.15.178-g3dc7c01077b8-dirty** 实测通过；其他机型/版本未验证，**大概率变砖**。
- 临时 root 重启后失效；解锁 Bootloader 会**清空所有数据**。
- GPU exploit 成功率约 10%，失败可能导致手机 panic 重启；**同一启动周期内一次失败后建议重启手机重试**。
- 解锁后 Bootloader 为解锁 / orange 状态，可能影响 OTA、部分银行/支付/DRM 应用。
- 刷新/升级系统或恢复出厂设置前，请先确认解锁状态是否保留。

---

## 🔄 同机型、不同系统版本的用户请参考

本仓库的漏洞利用、偏移与Magisk模块**仅适配指定组合**：iQOO 11 Pro（V2254A / PD2254D）、OriginOS 5（Android 15）、系统版本 `PD2254D_A_15.2.12.2.W10`、内核 `5.15.178-g3dc7c01077b8-dirty`。**换成其他系统版本或内核一般不会直接可用，请勿照搬直接刷写。**

如果你是**同一机型、但系统版本号或内核不同**的用户，可以尝试以下适配思路：

1. **借助 AI Agent 尝试适配**：将本仓库（源码、脚本、说明一并打包或给出仓库地址）连同**你自己设备上正在使用的完整系统固件包**一起提供给任意 AI Agent，说明你的机型、当前系统版本号与内核版本，请它分析差异并尝试适配（例如重新定位漏洞利用所需的内核符号/偏移、核对 `devinfo` 布局、调整 Magisk 模块的版本属性前缀等）。AI 能否适配成功取决于版本差异大小，结果需要你自己验证，**本仓库不对适配结果提供保证**。
2. **获取完整固件包的最简单方法**：通过 **vivo 官方降级工具**（vivo 官方提供的固件下载/降级渠道）获取与你设备对应的完整固件包，从中提取 `payload.bin` 及各分区镜像（本项目的补丁与偏移分析正是基于完整固件包完成的）。
   - ⚠️ **注意局限**：vivo 官方降级工具通常只提供**历史/可降级的固件版本**，**往往无法获取最新版本的固件包**。如果你的设备已是最新版且官方渠道没有对应包，可能需要另找渠道或自行从设备提取分区。

> 再次强调：本仓库记录的是特定版本组合下的实践，跨版本适配属于新的探索，过程有变砖风险。任何适配操作前请先完整备份，并自行评估风险。

---

## 🙏 致谢

- [topjohnwu/Magisk](https://github.com/topjohnwu/Magisk) — 本项目的 Magisk 模块（`vivo_ota_max_version`）所依赖的 root 环境；模块需在解锁 BL 后于 Magisk 中使用。
- [Magisk-Modules-Alt-Repo/YetAnotherBootloopProtector](https://github.com/Magisk-Modules-Alt-Repo/YetAnotherBootloopProtector) — 推荐的防 bootloop 保底 Magisk 模块（本仓库仅提供链接，zip 请到上游 Releases 获取）。
- [Shizuku](https://github.com/RikkaApps/Shizuku) — 提供免 root 的 shell 域执行通道。
- [Type010/cve-2025-21479-iqoo11pro](https://github.com/Type010/cve-2025-21479-iqoo11pro)（作者：酷安 @XiaoYYH）— iQOO 11 Pro GPU exploit。
- 社区 devinfo 解锁研究：`Qingizi7/iQOO_Neo8_bl-unlock`、`nyako-cake/x90pro-plus-root-guide` 等公开资料。
- 图标素材由 **AI 生成**，经去水印处理为透明背景。

> 第三方二进制（`libexploit.so`）版权归其上游作者所有，权利与许可以其上游仓库为准；如需可自行从上游获取并按 [docs/BUILD.md](docs/BUILD.md) 替换。

---

## 🔒 隐私与安全

- 本仓库源码与预编译 APK **不包含**设备序列号、局域网 IP、账号密码、签名密钥（keystore）或本机绝对路径等敏感信息；
- App 运行日志仅保存在设备本地（`/data/local/tmp/uar_*.log`、`/sdcard/UAR_*.txt`），不会上传到网络；
- 请勿在 Issue / PR / 截图中公开你的设备序列号或敏感信息。

---

## 📄 License

本项目源码基于 [MIT License](LICENSE) 开源；第三方组件与二进制遵循各自上游许可，本仓库不对其正确性、安全性或适用性提供任何保证。本项目仅为技术记录与工具归档，是否使用及如何使用请自行评估判断。
