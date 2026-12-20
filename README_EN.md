[简体中文](README.md) ｜ **English**

# Temporary Root for iQOO 11 Pro (`临时root-iQOO11Pro`)

> **Temporary Root & Bootloader Unlock tool for iQOO 11 Pro (V2254A / PD2254D)**  
> A Shizuku-based Android app (no PC required): tap once to obtain temporary root, then unlock the Bootloader through 5 mandatory risk dialogs.

<p align="center">
  <img src="docs/images/icon_1024.png" width="150" alt="App Icon">
</p>

> **⚠️ HIGH-RISK OPERATION — READ EVERYTHING FIRST**  
> This tool uses a GPU kernel exploit, modifies the `devinfo` partition, and wipes all user data. **It has only been tested on:**
> - Device: **iQOO 11 Pro (V2254A / PD2254D)**
> - OS: **OriginOS 5 (Android 15)**, build **PD2254D_A_15.2.12.2.W10**
> - Kernel: **5.15.178-g3dc7c01077b8-dirty**
>
> **Other models and OS versions are UNTESTED and very likely to be bricked. Unlocking the Bootloader wipes ALL data permanently — back up first! This project is an unverified technical experiment; assess the risks yourself before use.**

---

## ✨ Features

- **One-tap temporary root**: no PC needed. Runs the GPU exploit inside Shizuku's `shell` domain (UID 2000, `Seccomp_filters=0`) to bypass the `untrusted_app` seccomp restriction; shows a green "✓ 已有 root 权限" state when it succeeds.
- **In-app Bootloader unlock**: top-right **More options → 解锁BL**. It first verifies temporary root and Bootloader state, then walks through **5 mandatory 2-second-read risk dialogs** (the confirm button counts down and only turns red/clickable at 0; cancel is green). After the final confirmation it writes `devinfo`, verifies the read-back, wipes data and reboots automatically.
- **Live status UI**: top card shows Shizuku connection state (with a green "连接" button when disconnected); the bottom panel fills the remaining space and shows the root state. Without root it shows the risk hint and the one-tap execute button.
- **Safety fallback**: `devinfo` is backed up and fully verified before writing; if the legacy "device corrupted" prompt ever appears, follow the in-app guidance and manually choose "清除全部数据" (wipe all data).
- **AI-generated transparent icon & clean Chinese UI**, watermark removed, adapted to the iQOO 11 Pro display.

---

## 📱 Screenshots

| No-root home (with hint) | Temporary root acquired | Precheck prompt |
| :---: | :---: | :---: |
| <img src="docs/images/app_home_no_root.png" width="250"> | <img src="docs/images/app_root_success.png" width="250"> | <img src="docs/images/precheck_no_root.png" width="250"> |

The 5 mandatory risk dialogs for Bootloader unlock (each requires a 2-second countdown before the red Confirm becomes clickable):

| 1/5 Target model | 2/5 Target OS version | 3/5 Wipe all data |
| :---: | :---: | :---: |
| <img src="docs/images/dialog1_model.png" width="250"> | <img src="docs/images/dialog2_version.png" width="250"> | <img src="docs/images/dialog3_wipe.png" width="250"> |

| 4/5 Device-corrupted fallback | 5/5 Disclaimer |
| :---: | :---: |
| <img src="docs/images/dialog4_damage.png" width="250"> | <img src="docs/images/dialog5_disclaimer.png" width="250"> |

---

## 📋 Prerequisites

1. **Install Shizuku** (third-party open-source app): download from [Shizuku Releases](https://github.com/RikkaApps/Shizuku/releases) (v13.6.0 used during testing).
2. **Start the Shizuku service** (choose one):
   - **On-device (recommended, no PC)**: Settings → About phone → tap Build number 7 times to enable Developer options → Developer options → enable **Wireless debugging** → open Shizuku → **Start via wireless debugging** → pair with the 6-digit code from the Shizuku pairing notification → start the service. Grant notification permission to Shizuku.
   - **ADB**: connect via USB with USB debugging enabled and start Shizuku using the official ADB instructions.
3. **Install this app**: install `prebuilt/iQOO11Pro-root-unlock-v4.7.apk` (or build it yourself — see [docs/BUILD.md](docs/BUILD.md)).

> Note: Shizuku may not auto-start after a reboot; start it again as above. A data wipe also removes installed apps (Shizuku and this app), so reinstall them afterwards.

---

## 🚀 How to Use

### Step 1 — Obtain temporary root

1. Open **临时root-iQOO11Pro**.
2. The top card should show **Shizuku 已连接**; if it shows "Shizuku 未连接", tap "连接", start Shizuku, then return.
3. Tap the blue **「一键执行」** button at the bottom. On first use, grant Shizuku permission via **「始终允许」**.
4. Keep the screen on and stay in the app; it retries automatically. **The phone may reboot during the attempt**:
   - **A reboot means this attempt FAILED** (it is not a success). Reopen the app and try again.
   - The GPU exploit has a low success rate (about **10%**). After a failed sweep in the same boot, reboot the phone and retry.
   - **A normal successful run does NOT reboot the phone.**
5. On success the panel turns green: **「✓ 已有 root 权限」**, showing `uid=0(root) ...`.

> Temporary root lives only in kernel memory and **is lost after every reboot** — tap 「一键执行」 again when needed.

### Step 2 — Unlock the Bootloader

1. While temporary root is active, tap the top-right **⋮ (More options) → 「解锁BL」**.
2. Precheck results (no risk dialogs shown in these cases):
   - root active + Bootloader locked → enters the 5 risk dialogs;
   - no temporary root → **「当前无临时root权限，请先获取」**;
   - Bootloader already unlocked → **「当前 Bootloader 已经解锁」** (checked first; no need to unlock again).
3. Read and accept all 5 dialogs (each enforces a 2-second wait; Confirm is dim until the countdown ends and turns red; Cancel is green and aborts the operation):
   1. **Target model**: verified only on iQOO 11 Pro (V2254A / PD2254D); other models are very likely to brick.
   2. **Target OS version**: verified only on OriginOS 5 (Android 15, build 15.2.12.2, kernel 5.15.178-g3dc7c01077b8-dirty); other OS versions are very likely to brick.
   3. **Wipe all data**: unlocking erases everything — back up first; the device will reboot into the first-boot setup wizard after wiping.
   4. **Device-corrupted fallback**: if a "device corrupted / system damaged" screen appears after reboot, it is the expected fallback path when the automatic data wipe did not complete — manually choose **「清除全部数据」** (**never** choose 「修复系统」) to boot normally. Under normal conditions this screen does not appear because the tool wipes data automatically before rebooting.
   5. **Disclaimer**: you accept all risks voluntarily.
4. After confirming the last dialog, the app writes `devinfo` (only 2 bytes changed), verifies read-back byte-for-byte, wipes data and reboots.
5. Wait for the device to boot and finish the first-boot setup (the first boot can take several minutes). Verify:

```bash
adb shell getprop ro.boot.flash.locked        # 0
adb shell getprop ro.boot.verifiedbootstate   # orange
adb shell getprop ro.boot.vbmeta.device_state # unlocked
```

> ⚠️ If the "device corrupted / system damaged" prompt appears after reboot, choose **「清除全部数据」** — never 「修复系统」.

### Troubleshooting

- **Phone reboots while obtaining temporary root**: expected on a failed exploit attempt; reopen the app and tap 「一键执行」 again.
- **Slow first boot after wiping data**: first boot needs to initialize storage; wait a few minutes.
- **Re-locking**: re-locking is also risky; this app provides no re-lock button. Only attempt it with temporary root and a known-good original `devinfo` backup, then wipe data.

---

## ⚙️ How It Works (Brief)

1. **Shizuku execution domain**: Shizuku spawns processes in the `shell` domain (UID 2000, `Seccomp_filters=0`), so syscalls such as `vhangup` are not blocked by seccomp (unlike `untrusted_app`, where seccomp delivers `SIGSYS`).
2. **Temporary root**: the GPU exploit (based on CVE-2025-21479 for Qualcomm Adreno / `msm_kgsl`) runs in the shell domain. On success it patches `__arm64_sys_vhangup` and executes a root `ROOT_CMD`, yielding a uid=0 command channel; `/data/local/tmp/uar_rootme` executes root commands until the next reboot.
3. **Bootloader unlock**: after prechecks, a root stage backs up `/dev/block/by-name/devinfo` (4 KB, magic `ANDROID-BOOT!`), confirms flags at 0x0D/0x0E are `00 00`, changes only those two bytes to `01 01`, writes and verifies byte-for-byte read-back; then invokes Android recovery to wipe data and reboots. After boot: `flash.locked=0`, `verifiedbootstate=orange`, `vbmeta.device_state=unlocked`.

> Note: unlocking is implemented by modifying `devinfo` (`secure: yes` remains unchanged; Bootloader state spoofing). The device enters the orange state, which may affect some banking/payment/DRM apps.

---

## 📁 Repository Layout

```text
.
├── README.md / README_EN.md        # Chinese / English docs (language switch at top)
├── LICENSE                         # MIT License
├── docs/
│   ├── BUILD.md                    # Build instructions
│   └── images/                     # Screenshots & icon
├── magisk-modules/                 # Magisk modules (unlocked BL + Magisk only)
│   ├── README.md                   # Module docs (self-written module + YABP link)
│   ├── vivo_ota_max_version_v1.0.zip  # self-written installable zip
│   └── vivo_ota_max_version/       # self-written module source
├── app/
│   ├── apktool.yml                 # apktool project config
│   ├── icon_1024.png               # 1024×1024 transparent icon (watermark removed)
│   ├── libs/arm64-v8a/
│   │   ├── libexploit.so           # GPU exploit (third-party, see credits)
│   │   └── librootme.so            # tiny root command helper
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/uar/rootapp/MainActivity.java
│       ├── assets/
│       │   ├── root_script.sh      # temp-root script (one-tap execute)
│       │   ├── unlock_script.sh    # unlock BL controller (shell domain)
│       │   └── unlock_stage.sh     # unlock BL root stage (write devinfo + wipe + reboot)
│       └── res/mipmap-*/ic_launcher.png
└── prebuilt/
    └── iQOO11Pro-root-unlock-v4.7.apk   # prebuilt signed APK
```

---

## 🔨 Build

- Prebuilt APK: `prebuilt/iQOO11Pro-root-unlock-v4.7.apk` (versionName 4.7 / versionCode 11).
- Full build instructions (Android Studio / apktool CLI): see **[docs/BUILD.md](docs/BUILD.md)**.
- **The signing key is NOT in this repository.** The prebuilt APK is signed with the repository owner's own key; use your own keystore when building and never commit keystore files or passwords.

---

## 🧩 Magisk Modules (for unlocked BL + Magisk only)

> **Important: both items below are [Magisk](https://github.com/topjohnwu/Magisk) modules, NOT regular APKs — they cannot be installed by tapping.** They require an **unlocked Bootloader** (`ro.boot.flash.locked=0` / `verifiedbootstate=orange`) and a working Magisk installation (`magiskd` running). Install the zip via **Magisk App → Modules → Install from storage**, then reboot. **Using them with a locked Bootloader will fail AVB verification and may leave the device unable to boot.**

| Module | Purpose | Where to get it |
| :--- | :--- | :--- |
| **vivo_ota_max_version** (self-written, source + zip included) | Spoofs system version properties to the maximum value `PD2254D_A_99.99.99.99.W99.V9999L999` to suppress vivo's system-update prompt. Does not modify system partitions; uninstalling and rebooting restores the original version. | This repo: [`magisk-modules/`](magisk-modules/README.md) |
| **YetAnotherBootloopProtector** (YABP, third-party) | Disables all modules and reboots after 3 consecutive failed boots to prevent bootloops | Upstream: [Magisk-Modules-Alt-Repo/YetAnotherBootloopProtector](https://github.com/Magisk-Modules-Alt-Repo/YetAnotherBootloopProtector) |

- **vivo_ota_max_version**: built for iQOO 11 Pro (PD2254) / OriginOS 5 (Android 15, `PD2254D_A_15.2.12.2.W10`). At install time it derives the model prefix from `ro.build.display.id` and builds the maximum version, then writes 7 version properties via `system.prop` + `post-fs-data.sh` (resetprop) + `service.sh` (recheck). Verify with `adb shell getprop ro.vivo.product.version`; the system updater should report "already up to date".
- **YABP**: its zip is not redistributed here because its installer verifies every file's `.sha256` — repackaging would break installation. Download the official zip from upstream Releases and install via Magisk App. Supports whitelists and SystemUI monitoring (off by default).
- Full details: [`magisk-modules/README.md`](magisk-modules/README.md).

---

## ⚠️ Known Limitations

- Only tested on **iQOO 11 Pro (V2254A / PD2254D) + OriginOS 5 (15.2.12.2 / Android 15) + kernel 5.15.178-g3dc7c01077b8-dirty**. Other models/versions are untested and **very likely to brick**.
- Temporary root is lost on reboot; unlocking the Bootloader **erases all data**.
- GPU exploit success rate is about 10%; failures may cause a kernel panic reboot. **After a failed sweep, reboot the device before retrying.**
- After unlocking, the Bootloader is unlocked/orange, which may affect OTA updates and some banking/payment/DRM apps.
- Check that the unlocked state survives system updates or factory resets before relying on it.

---

## 🔄 For Same-Model Users on a Different OS Version

This repository's exploit, offsets and Magisk module are **only adapted to one specific combination**: iQOO 11 Pro (V2254A / PD2254D), OriginOS 5 (Android 15), build `PD2254D_A_15.2.12.2.W10`, kernel `5.15.178-g3dc7c01077b8-dirty`. **A different OS build or kernel will generally not work as-is — do not flash blindly.**

If you are on the **same model but a different OS build or kernel**, you may try the following:

1. **Ask an AI Agent to attempt adaptation**: provide this repository (source, scripts and docs, or its URL) together with the **complete firmware package currently used on your own device** to any AI Agent, state your model, current build number and kernel version, and ask it to analyze the differences and attempt an adaptation (e.g. re-locating the kernel symbols/offsets needed by the exploit, checking the `devinfo` layout, adjusting the Magisk module's version-property prefix, etc.). Whether an AI can adapt it successfully depends on how large the version gap is and must be verified by you; **no guarantee is provided**.
2. **Easiest way to obtain a complete firmware package**: use **vivo's official downgrade tool** (vivo's official firmware download/downgrade channel) to get the complete firmware matching your device, then extract `payload.bin` and partition images from it (the patches and offset analysis in this project are based on a complete firmware package).
   - ⚠️ **Limitation**: vivo's official downgrade tool usually only offers **older / downgradeable firmware versions** and **often cannot provide the latest build**. If your device is already on the newest build and no matching package is available officially, you may need another source or to extract partitions from the device itself.

> Again: this repository documents one specific version combination. Cross-version adaptation is a new exploration with real bricking risk. Back up everything and assess the risks yourself before any attempt.

---

## 🙏 Credits

- [topjohnwu/Magisk](https://github.com/topjohnwu/Magisk) — the root environment required by this repo's Magisk module (`vivo_ota_max_version`); modules must be used after unlocking the Bootloader.
- [Magisk-Modules-Alt-Repo/YetAnotherBootloopProtector](https://github.com/Magisk-Modules-Alt-Repo/YetAnotherBootloopProtector) — recommended anti-bootloop Magisk module (link only; get the zip from upstream Releases).
- [Shizuku](https://github.com/RikkaApps/Shizuku) — rootless shell-domain execution.
- [Type010/cve-2025-21479-iqoo11pro](https://github.com/Type010/cve-2025-21479-iqoo11pro) (author: Coolapk @XiaoYYH) — iQOO 11 Pro GPU exploit.
- Community devinfo research: `Qingizi7/iQOO_Neo8_bl-unlock`, `nyako-cake/x90pro-plus-root-guide`, and other public write-ups.
- App icon **generated by AI**, watermark removed, transparent background preserved.

> Third-party binaries (`libexploit.so`) remain the property of their upstream authors and are governed by their upstream licenses; replace them from the upstream repository if needed and follow [docs/BUILD.md](docs/BUILD.md).

---

## 🔒 Privacy & Security

- Neither the source code nor the prebuilt APK contains device serial numbers, LAN IPs, credentials, signing keystores, or local absolute paths;
- Runtime logs stay on-device only (`/data/local/tmp/uar_*.log`, `/sdcard/UAR_*.txt`) and are never uploaded;
- Please do not expose your device serial number or other sensitive data in issues, PRs, or screenshots.

---

## 📄 License

Source code is released under the [MIT License](LICENSE); third-party components and binaries keep their respective upstream licenses. This repository is a technical record and tool archive only, and provides no warranty as to correctness, safety, or suitability of any content. Whether and how to use it is left to the user's own judgment.
