**简体中文** ｜ [English](README_EN.md)

# 临时root-iQOO11Pro

> **iQOO 11 Pro（V2254A / PD2254D）临时 Root 获取 & Bootloader 解锁工具**  
> 一个基于 Shizuku 的免电脑安卓 App：内置 **GhostLock 内核提权（CVE-2026-43499）**、**GPU 图形提权（CVE-2025-21479）** 与 **UAR 内核提权（CVE-2026-143204）** 三套临时 root 方案可切换，一键获取临时 root 后，再经 5 个强制阅读的风险弹窗完成 Bootloader 解锁。

<p align="center">
  <img src="docs/images/icon_1024.png" width="150" alt="App Icon">
</p>

> **⚠️ 高危操作警告（请务必阅读全文与 App 内全部提示）**  
> 本工具涉及内核与 GPU 漏洞利用、修改 `devinfo` 分区以及清除全部用户数据。**仅在一台以下环境实测通过：**
> - 机型：**iQOO 11 Pro（V2254A / PD2254D）**
> - 系统：**OriginOS 5（Android 15）**，版本号 **PD2254D_A_15.2.12.2.W10**
> - 内核：**5.15.178-g3dc7c01077b8-dirty**
>
> **其他机型、其他系统版本未经验证，强行使用大概率变砖 / 无法开机。解锁 Bootloader 会清空手机上的所有数据且不可恢复，请务必先备份！本项目为未经验证的技术尝试记录，是否使用请自行评估风险。**

---

## ✨ 功能特性

- **一键获取临时 root（三套方案可切换）**：无需电脑，通过 Shizuku 在 `shell` 域（UID 2000、`Seccomp_filters=0`）运行漏洞利用，绕过 `untrusted_app` 的 seccomp 限制。无 root 时提供方案选择卡片：
  - **GhostLock 内核提权（默认）**：CVE-2026-43499，实测综合成功率 **70%**、综合平均时间 **约 25.8 秒**；
  - **GPU 图形提权（原方案）**：CVE-2025-21479，实测综合成功率 **50%**、综合平均时间 **约 59.4 秒**；
  - **UAR 内核提权（第三方案，实验性，不推荐）**：CVE-2026-143204，实测综合成功率 **30%**、综合平均时间 **约 11.7 秒**（单次点击仅尝试一次，失败多为内核 panic 重启）；卡片使用淡红底/红描边的**不推荐样式**并标红 **【不推荐】**，仍允许用户选择；选择该方案点击「一键执行」时会额外弹出警告弹窗（绿色【取消】/ 红色【我以知晓并继续】），告知获取后可能明显变卡、每次熄屏到亮屏更慢、手动关闭「USB 调试」会直接导致崩溃重启并丢失临时 root；
  - 每张卡片展示方案名称与 3 行细节（利用漏洞 CVE、综合成功率、综合平均时间）；GhostLock 与 GPU 在单次点击内自动重试，UAR 单次点击只尝试一次；手机重启即本次失败；成功后显示绿色「✓ 已有 root 权限」。
- **App 内解锁 Bootloader**：右上角「更多选项 → 解锁BL」，先自动校验临时 root 与 Bootloader 状态；通过后依次经过 **5 个强制阅读 2 秒的风险弹窗**（确认按钮倒计时结束才变红可点、取消按钮为绿色），确认后自动写入 `devinfo`、校验回读、清除数据并重启。
- **回锁 Bootloader（仅内测，发布版不含）**：菜单中的「回锁BL（内测）」仅在 `INTERNAL_BUILD = true` 的源码编译版本中出现；**对外发布的 `prebuilt` APK 不显示该选项**。需先获取临时 root（GhostLock / GPU / UAR 任意一种均可，不自动获取，无 root 时弹窗提示），确认后把 `devinfo` 从 `01 01` 写回原厂 `00 00`、清除数据并重启。回锁高风险，详见下方免责声明。
- **状态实时展示**：顶部显示 Shizuku 连接状态（未连接时提供「连接」按钮）；下方铺满剩余空间显示 root 状态面板，无 root 时展示方案选择框、风险提示与「一键执行」按钮。
- **安全兜底**：写入 `devinfo` 前先备份并做完整校验；若出现「设备已损坏 / 系统损坏」提示，可按弹窗指引手动选择「清除全部数据」恢复开机。
- **透明图标与简洁中文界面**：图标素材由 AI 生成、经去水印处理为透明背景，适配 iQOO 11 Pro 屏幕分辨率。

---

## 📱 界面截图

| 无 root 首页（默认 GhostLock 方案） | 切换 GPU 方案 | 切换 UAR 方案（红色【不推荐】） |
| :---: | :---: | :---: |
| <img src="docs/images/app_home_no_root.png" width="250"> | <img src="docs/images/app_home_gpu_selected.png" width="250"> | <img src="docs/images/app_home_uar_selected.png" width="250"> |

| 执行中（UAR 单次尝试） | 获取临时 root 成功 | 解锁前预检提示（无临时 root） |
| :---: | :---: | :---: |
| <img src="docs/images/app_running.png" width="250"> | <img src="docs/images/app_root_success.png" width="250"> | <img src="docs/images/precheck_no_root.png" width="250"> |

选择 UAR 方案后点击「一键执行」会额外弹出不推荐警告（绿【取消】/ 红【我以知晓并继续】）：

| UAR 方案额外确认弹窗 |
| :---: |
| <img src="docs/images/app_uar_warning.png" width="250"> |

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
3. **安装本工具**：安装 `prebuilt/iQOO11Pro-root-unlock-v4.15.apk`（或自行编译，见 [docs/BUILD.md](docs/BUILD.md)）。

> 注：Android 重启后 Shizuku 服务可能不会自动运行，需要重新按上述步骤启动；清空数据后已安装的应用（含 Shizuku 与本工具）也会被清除，需要重新安装。

---

## 🚀 使用说明

### 第一步：选择方案并获取临时 root

1. 打开 **临时root-iQOO11Pro**；
2. 顶部应显示 **Shizuku 已连接**；若显示「Shizuku 未连接」，点击「连接」打开 Shizuku 启动服务后返回；
3. 在下方 **「临时root方案（点击切换）」** 中选择方案（点击卡片切换，默认 **GhostLock 内核提权**；选择会保存，重开应用保持）：

| 方案 | 利用漏洞 | 综合成功率 | 综合平均时间 | 失败表现 |
| :--- | :--- | :---: | :---: | :--- |
| **GhostLock 内核提权**（默认） | CVE-2026-43499（Linux 内核 futex PI / rtmutex 竞争） | **70%** | **约 25.8 秒** | 内核 panic 重启，约 50–60 秒出结果 |
| **GPU 图形提权**（原方案） | CVE-2025-21479（Qualcomm KGSL GPU 页表提权） | **50%** | **约 59.4 秒** | panic 重启（约 9 分钟）或持续重试超过 12 分钟 |
| **UAR 内核提权**（第三方案，**不推荐**） | CVE-2026-143204（Linux 内核 TCP OOO UAF，RebirthRoot 5.15 移植） | **30%** | **约 11.7 秒** | 多数为内核 panic 重启（约 55–60 秒），少数泄漏未命中在约 10 秒内结束，需重启后再试 |

   > 统计口径：1 次点击 = 点一次「一键执行」；GhostLock / GPU 脚本在执行过程中会自动重试，重试均计入同一次点击，UAR 单次点击只尝试一次；**不重启即获得 root 计为成功，手机重启计为失败**；综合成功率 = 成功点击次数 / 总点击次数，综合平均时间 = 成功点击的平均耗时。App 内卡片只展示百分比与平均时间。以上为测试机小样本实测（GhostLock 10 次点击、GPU 6 次点击、UAR 10 次点击）：UAR 10 次点击 3 次成功（30%，成功耗时 19.1 / 8.0 / 8.0 秒），叠加此前 adb 验证 2/9，合计 5/19 ≈ 26%，综合成功率明显低于前两套方案，仅建议作为备用/研究路线；
   > **UAR 方案为不推荐方案（卡片标红【不推荐】）**：实测存在以下副作用——获取临时 root 后手机可能明显变卡；每次从熄屏到亮屏都需要更长时间；在开发者选项中手动关闭「USB 调试」会直接导致手机崩溃重启并丢失临时 root。仍允许用户自行选择，但点击执行前必须通过额外弹窗确认；
4. 点击底部蓝色 **「一键执行」** 按钮；首次使用会弹出 Shizuku 授权弹窗，请选择 **「始终允许」**；
   - **若当前选择的是 UAR（不推荐）方案**：会额外弹出「⚠ UAR 方案不推荐使用」警告弹窗，列出上述卡顿/亮屏变慢/关闭 USB 调试导致崩溃重启并丢失临时 root 等问题；点绿色 **【取消】** 不执行任何脚本并返回，点红色 **【我以知晓并继续】** 才会开始执行（GhostLock / GPU 方案不会弹出此弹窗）；
5. 保持屏幕点亮、不要退出应用，等待脚本自动重试。获取过程中手机**可能会重启**：
   - **重启说明本次获取临时 root 失败（并非成功）**，请重新打开应用再次尝试；
   - 三种方案都可能因漏洞利用失败触发内核 panic 重启；**正常情况下成功获取临时 root 不会导致重启**；
   - **UAR 方案单次点击仅尝试一次**：若未重启但提示失败，说明堆布局未命中（quarantine 状态），请重启手机并重新连接 Shizuku 后再试；成功后请勿手动结束 exploit 进程（其退出清理会触发内核 panic）；
6. 成功后底部变为绿色 **「✓ 已有 root 权限」**，并显示 `uid=0(root) ...`。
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

- **获取临时 root 时手机重启**：属于漏洞利用失败的正常现象（三种方案都可能出现），重新打开 App 再点「一键执行」即可；GPU 方案失败可能耗时约 9–12 分钟，UAR 方案成功率较低（约 26%–30%），建议优先使用默认的 GhostLock 方案；
- **清除数据后首次开机慢**：首次启动需要初始化数据，请耐心等待；
- **需要重新回锁**：回锁同样存在较高风险，本工具未提供回锁按钮；如确需回锁，请在具备临时 root 且了解风险的前提下，将原厂 `devinfo` 备份写回并清除数据。

---

## ⚙️ 工作原理（简述）

1. **Shizuku 提权执行域**：通过 Shizuku 服务端以 `shell` 域（UID 2000，`Seccomp_filters=0`）派生进程，`vhangup` 等系统调用不再被 seccomp 拦截；相比之下普通应用（`untrusted_app`）会被 seccomp `SIGSYS` 拦截。
2. **临时 root（三套方案）**：均通过 Shizuku 在 shell 域运行，脚本 `root_script.sh` 由第 4 个参数 `ghost|gpu|uar` 选择：
   - **GhostLock 内核提权（默认）**：运行 GhostLock CLI（CVE-2026-43499，Linux 内核 futex PI / rtmutex 竞争提权，使用本机 `boot.img` / `uefi.img` 提取的内核 profile），命中后由 root 守护进程提供命令通道（`/data/local/tmp/gl_cmd.sh` → `/data/local/tmp/gl_out.txt`）；`/data/local/tmp/uar_rootme` 为桥接脚本，将命令转发给 root 守护进程执行（带 `gl_root_active` boot_id 心跳，重启后自动失效）；单次点击内最多自动重试 20 次；
   - **GPU 图形提权（原方案）**：运行 GPU exploit（CVE-2025-21479，高通 Adreno GPU / `msm_kgsl`），命中后 patch `__arm64_sys_vhangup` 并执行以 root 身份运行的 `ROOT_CMD`，生成 `uid=0` 的 root 命令执行通道；`/data/local/tmp/uar_rootme` 可在本次启动内执行 root 命令；
   - **UAR 内核提权（第三方案）**：运行移植自 RebirthRoot 的 `libuar_stage.so`（CVE-2026-143204，TCP OOO UAF：`TCP_DEFER_ACCEPT` + cBPF 拖包 + `connect(AF_UNSPEC)` 造成 OOO skb 悬垂指针；Stage A 用 `io_ring_ctx` 重占泄漏 cred/SQES/KASLR slide，Stage B 用 AF_UNIX 大包重占 fclone slab，经 CFI 白名单 destructor 将 `cred->cap_effective` 写为 `0xffffffffffffff00`、`selinux_state.enforcing` 置 0），再 ptrace 注入 `ueventd` 运行 `root_payload`，成功后在 `127.0.0.1:14444` 提供 root shell；`/data/local/tmp/uar_rootme` 为桥接脚本，经 `nc` 转发命令（带 `uar_root_active` boot_id 心跳）；每次点击仅尝试一次，失败多为内核 panic 重启；成功后需保留 exploit 进程休眠；
   - 三套方案成功标志均为 `/data/local/tmp/UAR_ROOT_OK`、`/sdcard/UAR_ROOT_OK`、`/sdcard/UAR_ROOT_ID.txt`（附 `/sdcard/UAR_ROOT_BOOTID.txt` 当前 boot_id）。
3. **解锁 Bootloader**：校验状态后，以 root 读取并备份 `/dev/block/by-name/devinfo`（4 KB，magic `ANDROID-BOOT!`），确认 0x0D/0x0E 为 `00 00` 后仅将其改为 `01 01`，写入并回读逐字节比对；随后由 **Shizuku shell 域**调用 Android recovery 擦除数据并重启，引导后 `flash.locked=0`、`verifiedbootstate=orange`、`vbmeta.device_state=unlocked`。清数据刻意放在 shell 域执行而非 root 阶段：当临时 root 来自 GhostLock（root 命令通道为 `u:r:kernel:s0`）时，kernel 域的 binder 上下文不匹配，`cmd recovery wipe` / `am` 会报 `Can't find service`，导致 `WIPE_FAIL`（v4.13 已修）。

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
│   │   ├── libexploit.so           # GPU exploit（CVE-2025-21479，第三方，见致谢）
│   │   ├── librootme.so            # GPU 方案 root 命令执行小工具
│   │   ├── libghostlock.so         # GhostLock CLI（CVE-2026-43499，第三方，见致谢）
│   │   ├── libghostprofile.so      # 本机内核 profile（1919 字节）
│   │   ├── libuar_stage.so         # UAR exploit（CVE-2026-143204，RebirthRoot 5.15 移植）
│   │   └── libuar_payload.so       # UAR root shell 监听器（127.0.0.1:14444）
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/uar/rootapp/MainActivity.java
│       ├── assets/
│       │   ├── root_script.sh      # 临时 root：一键执行脚本
│       │   ├── unlock_script.sh    # 解锁 BL：总控脚本（shell 域）
│       │   └── unlock_stage.sh     # 解锁 BL：root 阶段（仅写 devinfo；清数据由 shell 域总控脚本执行）
│       └── res/mipmap-*/ic_launcher.png
└── prebuilt/
    └── iQOO11Pro-root-unlock-v4.15.apk  # 预编译签名安装包（不含回锁BL选项）
```

---

## 🔨 构建

- 预编译 APK：`prebuilt/iQOO11Pro-root-unlock-v4.15.apk`（versionName 4.15 / versionCode 19）。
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
- 实测综合成功率（不重启获得 root 为成功，重启为失败；GhostLock/GPU 单次点击含脚本内自动重试，UAR 单次点击仅一次尝试）：**GhostLock 70%（10 次点击）、GPU 50%（6 次点击）、UAR 30%（10 次点击，叠加早期 adb 验证 2/9 合计约 26%）**，成功平均耗时分别约 **25.8 秒 / 59.4 秒 / 11.7 秒**；失败可能导致手机 panic 重启或长时间重试；样本量较小，仅供参考。
- **v4.12 修复解锁 BL 脚本 CRLF 行尾问题**：v4.8–v4.11 的 `unlock_script.sh` / `unlock_stage.sh` 被写入了 Windows CRLF 行尾，`/system/bin/sh` 将行尾 `\r` 当作变量内容（如 `WORK=/data/local/tmp\r`），导致解锁脚本启动时无法创建日志/结果文件而立即 `exit=1`（现象：点「解锁 BL」提示「解锁失败 exit=1，devinfo 未写入或校验未通过」）。v4.12 已将两个解锁脚本统一为 LF 行尾并验证：脚本可正常启动、识别 GhostLock/UAR root 桥接、进入写 devinfo 分支。
- **v4.13 修复解锁 BL 的 `WIPE_FAIL`**：当临时 root 来自 GhostLock（默认方案）时，root 命令通道运行在 `u:r:kernel:s0` 域。旧版解锁 stage 在该域内调用 `cmd recovery wipe f2fs` / `am broadcast MASTER_CLEAR` 会报 `Can't find service: recovery/activity`（rc=20），导致 devinfo 已写入 01 01、但清数据失败（`WIPE_FAIL`），再次点击则因 flags 已是 01 01 提示「无需重复解锁」，设备停在「已改 devinfo 但未清数据未重启」的中间态。v4.13 将清数据步骤从 root stage 移到 Shizuku **shell 域**的 `unlock_script.sh`：stage 只写 devinfo 并返回 `WRITTEN_OK`，由 shell 域执行 wipe 与重启（该域 binder 可用，实测正常）。
- **UAR 方案标记为不推荐**：除成功率最低、依赖本机内核精确版本外，获取临时 root 后还会明显变卡、每次熄屏到亮屏时间变长；在开发者选项中手动关闭「USB 调试」会直接导致手机崩溃重启并丢失临时 root。App 内以淡红底/红描边样式与红色【不推荐】标识展示，点击执行时额外弹窗确认（绿取消/红我以知晓并继续），仅建议作为研究/备用路线。
- 解锁后 Bootloader 为解锁 / orange 状态，可能影响 OTA、部分银行/支付/DRM 应用。
- 刷新/升级系统或恢复出厂设置前，请先确认解锁状态是否保留。
- **v4.14 新增「回锁 BL」内测功能，发布版不含**：对外 `prebuilt` APK 由 `INTERNAL_BUILD = false` 编译，菜单中**没有**回锁选项；只有下载源码、将 `INTERNAL_BUILD` 设为 `true` 自行编译的版本才会显示。功能需先有临时 root（不自动获取），把 `devinfo` 写回 `00 00` 并清数据重启。
- **v4.15 优化解锁/回锁点击后的响应体验**：点击「解锁BL」或「回锁BL」后立即弹出「正在检查设备状态…」进度框，不再出现点击后长时间无反应（此前需等 Shizuku ping + getprop + root 查询全部完成才弹出首个弹窗）。同时做了两项提速：① Bootloader 状态改用本地 `getprop` 读取（毫秒级，不再额外起 Shizuku shell）；② 已有 root 且同一次开机有效时走缓存快速路径，直接弹出首个风险弹窗（无需再次查询 rootme）；回锁的 root 检查也从主线程移到后台线程，避免卡 UI。

> ### ⚠️ 回锁 BL 免责声明（内测功能）
>
> 回锁 Bootloader 属于**高风险实验功能**，仅在开源源码中提供，不随 release 安装包分发。使用即表示您已充分理解并同意：
>
> 1. 回锁会把 `devinfo` 从解锁态改回锁定态，并清空全部数据（不可恢复），操作不可逆。
> 2. 回锁后若数据清除不彻底，开机可能出现「设备已损坏 / 系统损坏」提示，需在手机上手动选择「清除全部数据」（切勿选「修复系统」）；仍可能无法正常开机。
> 3. 回锁后 Magisk 等依赖解锁态的持久 root 将失效，OTA / 指纹支付 / DRM 等状态会改变。
> 4. 本功能仅在本项目验证的特定机型与系统版本上做过尝试，**其他机型/版本必然大概率变砖**。
> 5. 由此导致的设备损坏、无法开机、数据丢失、保修失效或其他任何直接或间接损失，**均由您自行承担，开发者不承担任何责任**。本软件按「现状」提供，不附带任何明示或暗示担保。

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
- GhostLock / [LSPrivilege](https://github.com/LSPosed/LSPrivilege)（CVE-2026-43499，含内核 profile 集合）与 [ghostlock-app](https://github.com/fython/ghostlock-app) — Linux 内核 futex PI / rtmutex 提权 CLI 与 profile 提取器；本仓库的 `libghostlock.so` 基于其源码应用 vivo 5.15 适配补丁（跳过 tagB 写入、verify 超时、CPU 数量修正、root 命令通道）后编译。
- [xplicit-dev/RebirthRoot](https://github.com/xplicit-dev/RebirthRoot)（CVE-2026-143204 的 5.10 Android 移植）、[ChaYeWuu/XRING-CVE-2026-143204](https://github.com/ChaYeWuu/XRING-CVE-2026-143204)（6.18 移植，供参考）与 [V4bel/UAR](https://github.com/V4bel/UAR)（公开分析与 Ubuntu PoC）— 本仓库的 `libuar_stage.so` / `libuar_payload.so` 基于 RebirthRoot 移植到本机 5.15.178（重定位 `sk_buff`/`cred`/`io_ring_ctx` 偏移与 CFI 跳表地址、去 fsync、适配 musl 与 SELinux shell 域）后编译。
- 社区 devinfo 解锁研究：`Qingizi7/iQOO_Neo8_bl-unlock`、`nyako-cake/x90pro-plus-root-guide` 等公开资料。
- 图标素材由 **AI 生成**，经去水印处理为透明背景。

> 第三方二进制（`libexploit.so`、`libghostlock.so`、`libuar_stage.so`、`libuar_payload.so`）版权归其上游作者所有，权利与许可以其上游仓库为准；如需可自行从上游获取并按 [docs/BUILD.md](docs/BUILD.md) 替换。

---

## 🔒 隐私与安全

- 本仓库源码与预编译 APK **不包含**设备序列号、局域网 IP、账号密码、签名密钥（keystore）或本机绝对路径等敏感信息；
- App 运行日志仅保存在设备本地（`/data/local/tmp/uar_*.log`、`/data/local/tmp/uar.log`、`/sdcard/UAR_*.txt`），不会上传到网络；
- 请勿在 Issue / PR / 截图中公开你的设备序列号或敏感信息。

---

## 📄 License

本项目源码基于 [MIT License](LICENSE) 开源；第三方组件与二进制遵循各自上游许可，本仓库不对其正确性、安全性或适用性提供任何保证。本项目仅为技术记录与工具归档，是否使用及如何使用请自行评估判断。
