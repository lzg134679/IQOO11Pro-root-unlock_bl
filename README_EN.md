[简体中文](README.md) ｜ **English**

# Temporary Root for iQOO 11 Pro (`临时root-iQOO11Pro`)

> **Temporary Root & Bootloader Unlock tool for iQOO 11 Pro (V2254A / PD2254D)**  
> A Shizuku-based Android app (no PC required) with three switchable temporary-root methods — **GhostLock kernel privilege escalation (CVE-2026-43499)**, **GPU graphics privilege escalation (CVE-2025-21479)** and **UAR kernel privilege escalation (CVE-2026-143204)**: obtain temporary root with one tap, then unlock the Bootloader through 5 mandatory risk dialogs.

<p align="center">
  <img src="docs/images/icon_1024.png" width="150" alt="App Icon">
</p>

> **⚠️ HIGH-RISK OPERATION — READ EVERYTHING FIRST**  
> This tool uses kernel and GPU exploits, modifies the `devinfo` partition, and wipes all user data. **It has only been tested on:**
> - Device: **iQOO 11 Pro (V2254A / PD2254D)**
> - OS: **OriginOS 5 (Android 15)**, build **PD2254D_A_15.2.12.2.W10**
> - Kernel: **5.15.178-g3dc7c01077b8-dirty**
>
> **Other models and OS versions are UNTESTED and very likely to be bricked. Unlocking the Bootloader wipes ALL data permanently — back up first! This project is an unverified technical experiment; assess the risks yourself before use.**

---

## ✨ Features

- **One-tap temporary root (three switchable methods)**: no PC needed. Runs the exploit inside Shizuku's `shell` domain (UID 2000, `Seccomp_filters=0`) to bypass the `untrusted_app` seccomp restriction. Without root, the app shows selectable method cards:
  - **GhostLock kernel escalation (default)**: CVE-2026-43499, measured overall success rate **70%**, average time **~25.8 s**;
  - **GPU graphics escalation (original method)**: CVE-2025-21479, measured overall success rate **50%**, average time **~59.4 s**;
  - **UAR kernel escalation (third method, experimental, NOT RECOMMENDED)**: CVE-2026-143204, measured overall success rate **30%**, average time **~11.7 s** (one single attempt per tap; failures are mostly kernel panics / reboots). Its card uses a not-recommended style (light red background / red outline) with a red **【不推荐】** badge, yet remains selectable. Choosing it and tapping 「一键执行」 shows an extra warning dialog (green 【取消】 / red 【我以知晓并继续】) listing the side effects: noticeable lag after obtaining temp root, longer time from screen-off to screen-on, and disabling 「USB 调试」 in Developer options causing an immediate crash/reboot and loss of temporary root;
  - Each card shows a large method name plus 3 detail lines (exploited CVE, overall success rate, overall average time). GhostLock and GPU retry automatically within one tap, while UAR makes exactly one attempt per tap; a phone reboot means this tap failed; on success the panel turns green "✓ 已有 root 权限".
- **In-app Bootloader unlock**: top-right **More options → 解锁BL**. It first verifies temporary root and Bootloader state, then walks through **5 mandatory 2-second-read risk dialogs** (the confirm button counts down and only turns red/clickable at 0; cancel is green). After the final confirmation it writes `devinfo`, verifies the read-back, wipes data and reboots automatically.
- **Re-lock Bootloader (internal build only, NOT in release)**: the "回锁BL（内测）" menu item appears only when compiled with `INTERNAL_BUILD = true`. **The release `prebuilt` APK does NOT show this option.** To use it, download the source and build with `INTERNAL_BUILD = true`. It requires an existing temporary root (GhostLock / GPU / UAR — any of the three; it does NOT auto-acquire root and will prompt you if none is active), then writes `devinfo` back to `00 00`, wipes data and reboots. Re-locking is high risk — see the disclaimer below.
- **Live status UI**: top card shows Shizuku connection state (with a green "连接" button when disconnected); the bottom panel fills the remaining space and shows the root state. Without root it shows the method selector, risk hint and the one-tap execute button.
- **Safety fallback**: `devinfo` is backed up and fully verified before writing; if the legacy "device corrupted" prompt ever appears, follow the in-app guidance and manually choose "清除全部数据" (wipe all data).
- **AI-generated transparent icon & clean Chinese UI**, watermark removed, adapted to the iQOO 11 Pro display.

---

## 📱 Screenshots

| No-root home (default GhostLock method) | GPU method selected | UAR method selected (red 【不推荐】) |
| :---: | :---: | :---: |
| <img src="docs/images/app_home_no_root.png" width="250"> | <img src="docs/images/app_home_gpu_selected.png" width="250"> | <img src="docs/images/app_home_uar_selected.png" width="250"> |

| Running (UAR single attempt) | Temporary root acquired | Precheck prompt (no temporary root) |
| :---: | :---: | :---: |
| <img src="docs/images/app_running.png" width="250"> | <img src="docs/images/app_root_success.png" width="250"> | <img src="docs/images/precheck_no_root.png" width="250"> |

Selecting the UAR method and tapping 「一键执行」 shows an extra not-recommended warning dialog (green 【取消】 / red 【我以知晓并继续】):

| UAR extra confirmation dialog |
| :---: |
| <img src="docs/images/app_uar_warning.png" width="250"> |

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
3. **Install this app**: install `prebuilt/iQOO11Pro-root-unlock-v4.15.apk` (or build it yourself — see [docs/BUILD.md](docs/BUILD.md)).

> Note: Shizuku may not auto-start after a reboot; start it again as above. A data wipe also removes installed apps (Shizuku and this app), so reinstall them afterwards.

---

## 🚀 How to Use

### Step 1 — Choose a method and obtain temporary root

1. Open **临时root-iQOO11Pro**.
2. The top card should show **Shizuku 已连接**; if it shows "Shizuku 未连接", tap "连接", start Shizuku, then return.
3. Choose a method under **「临时root方案（点击切换）」** (tap a card to switch; default **GhostLock 内核提权**; the choice is persisted across app restarts):

| Method | Exploited CVE | Overall success rate | Overall average time | Failure behaviour |
| :--- | :--- | :---: | :---: | :--- |
| **GhostLock kernel escalation** (default) | CVE-2026-43499 (Linux futex PI / rtmutex race) | **70%** | **~25.8 s** | kernel panic reboot, ends in ~50–60 s |
| **GPU graphics escalation** (original) | CVE-2025-21479 (Qualcomm KGSL GPU page-table exploit) | **50%** | **~59.4 s** | panic reboot (~9 min) or keeps retrying past 12 min |
| **UAR kernel escalation** (third method, **NOT RECOMMENDED**) | CVE-2026-143204 (Linux TCP OOO UAF, RebirthRoot 5.15 port) | **30%** | **~11.7 s** | mostly kernel panic reboot (~55–60 s); occasionally leak miss ends in ~10 s — reboot before retrying |

   > Measurement definition: one tap = one press of 「一键执行」; GhostLock / GPU retry automatically within that single tap, while UAR makes only one attempt per tap; **root obtained without a reboot = success, phone reboot = failure**; overall success rate = successful taps / total taps; average time = mean duration of successful taps. The in-app cards show only the percentage and average time. These are small-sample measurements on the test device (GhostLock 10 taps, GPU 6 taps, UAR 10 taps): UAR succeeded 3/10 = 30% (success times 19.1 / 8.0 / 8.0 s); combined with the earlier adb validation 2/9, total 5/19 ≈ 26%. UAR is clearly less reliable than the other two and is offered as a backup / research route only.
   > **UAR is a not-recommended method (red 【不推荐】 badge on its card)**: measured side effects — the phone may become noticeably laggy after obtaining temporary root; every screen-off → screen-on transition takes longer; manually disabling 「USB 调试」 in Developer options immediately crashes/reboots the phone and loses temporary root. It remains selectable, but an extra warning dialog must be confirmed before execution;
4. Tap the blue **「一键执行」** button at the bottom. On first use, grant Shizuku permission via **「始终允许」**.
   - **If the UAR (not-recommended) method is selected**: an extra dialog "⚠ UAR 方案不推荐使用" appears listing the lag / slower wake / crash-reboot-and-root-loss on disabling USB debugging issues. Tap green 【取消】 to abort without running any script, or red 【我以知晓并继续】 to proceed (GhostLock / GPU never show this dialog).
5. Keep the screen on and stay in the app while the script retries automatically. **The phone may reboot during the attempt**:
   - **A reboot means this attempt FAILED** (it is not a success). Reopen the app and try again.
   - All three methods may trigger a kernel panic reboot when exploitation fails; **a normal successful run does NOT reboot the phone**.
   - **UAR makes exactly one attempt per tap**: if it reports failure without rebooting, the heap layout missed (quarantine state) — reboot the phone and reconnect Shizuku before retrying. After success, do not kill the exploit process manually (its teardown triggers a kernel panic).
6. On success the panel turns green: **「✓ 已有 root 权限」**, showing `uid=0(root) ...`.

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

- **Phone reboots while obtaining temporary root**: expected on a failed exploit attempt (possible with all three methods); reopen the app and tap 「一键执行」 again. GPU failures can take ~9–12 minutes and UAR success is low (~26–30%), so prefer the default GhostLock method.
- **Slow first boot after wiping data**: first boot needs to initialize storage; wait a few minutes.
- **Re-locking**: re-locking is also risky; this app provides no re-lock button. Only attempt it with temporary root and a known-good original `devinfo` backup, then wipe data.

---

## ⚙️ How It Works (Brief)

1. **Shizuku execution domain**: Shizuku spawns processes in the `shell` domain (UID 2000, `Seccomp_filters=0`), so syscalls such as `vhangup` are not blocked by seccomp (unlike `untrusted_app`, where seccomp delivers `SIGSYS`).
2. **Temporary root (three methods)**: all run in Shizuku's shell domain; `root_script.sh` picks one via its 4th argument `ghost|gpu|uar`:
   - **GhostLock kernel escalation (default)**: runs the GhostLock CLI (CVE-2026-43499, Linux kernel futex PI / rtmutex privilege escalation, using a kernel profile extracted from the device's `boot.img` / `uefi.img`). On success a root daemon provides a command channel (`/data/local/tmp/gl_cmd.sh` → `/data/local/tmp/gl_out.txt`); `/data/local/tmp/uar_rootme` is a bridge script forwarding commands to that daemon (with a `gl_root_active` boot_id heartbeat, so it expires after reboot); up to 20 automatic retries per tap;
   - **GPU graphics escalation (original)**: runs the GPU exploit (CVE-2025-21479, Qualcomm Adreno / `msm_kgsl`). On success it patches `__arm64_sys_vhangup` and executes a root `ROOT_CMD`, yielding a uid=0 command channel; `/data/local/tmp/uar_rootme` executes root commands until the next reboot;
   - **UAR kernel escalation (third method)**: runs `libuar_stage.so`, ported from RebirthRoot (CVE-2026-143204, TCP OOO UAF: `TCP_DEFER_ACCEPT` + cBPF packet delaying + `connect(AF_UNSPEC)` leaves a dangling OOO skb; Stage A reclaims it with an `io_ring_ctx` to leak cred/SQES/KASLR slide; Stage B returns the fclone slab to the buddy allocator and reclaims it with AF_UNIX large messages, then CFI-whitelisted destructors write `cred->cap_effective = 0xffffffffffffff00` and `selinux_state.enforcing = 0`). It then ptraces into `ueventd` to run `root_payload`, which serves a root shell on `127.0.0.1:14444`; `/data/local/tmp/uar_rootme` is a bridge script forwarding commands via `nc` (with a `uar_root_active` boot_id heartbeat). One attempt per tap; failures are mostly kernel panics; keep the exploit process sleeping after success;
   - Success markers for all: `/data/local/tmp/UAR_ROOT_OK`, `/sdcard/UAR_ROOT_OK`, `/sdcard/UAR_ROOT_ID.txt` (plus `/sdcard/UAR_ROOT_BOOTID.txt` with the current boot_id).
3. **Bootloader unlock**: after prechecks, a root stage backs up `/dev/block/by-name/devinfo` (4 KB, magic `ANDROID-BOOT!`), confirms flags at 0x0D/0x0E are `00 00`, changes only those two bytes to `01 01`, writes and verifies byte-for-byte read-back; the data wipe and reboot are then executed by the **Shizuku shell domain** (not the root stage). After boot: `flash.locked=0`, `verifiedbootstate=orange`, `vbmeta.device_state=unlocked`. The wipe is deliberately kept in the shell domain: when temporary root comes from GhostLock (root command channel is `u:r:kernel:s0`), the kernel domain's binder context is mismatched and `cmd recovery wipe` / `am` fail with `Can't find service`, causing `WIPE_FAIL` (fixed in v4.13).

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
│   │   ├── libexploit.so           # GPU exploit (CVE-2025-21479, third-party, see credits)
│   │   ├── librootme.so            # tiny root command helper (GPU method)
│   │   ├── libghostlock.so         # GhostLock CLI (CVE-2026-43499, third-party, see credits)
│   │   ├── libghostprofile.so      # device kernel profile (1919 bytes)
│   │   ├── libuar_stage.so         # UAR exploit (CVE-2026-143204, RebirthRoot 5.15 port)
│   │   └── libuar_payload.so       # UAR root shell listener (127.0.0.1:14444)
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/uar/rootapp/MainActivity.java
│       ├── assets/
│       │   ├── root_script.sh      # temp-root script (one-tap execute)
│       │   ├── unlock_script.sh    # unlock BL controller (shell domain)
│       │   └── unlock_stage.sh     # unlock BL root stage (write devinfo only; wipe/reboot done by shell-domain controller)
│       └── res/mipmap-*/ic_launcher.png
└── prebuilt/
    └── iQOO11Pro-root-unlock-v4.15.apk  # prebuilt signed APK (no re-lock option)
```

---

## 🔨 Build

- Prebuilt APK: `prebuilt/iQOO11Pro-root-unlock-v4.15.apk` (versionName 4.15 / versionCode 19).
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
- Measured overall success rate (root without reboot = success, reboot = failure; GhostLock/GPU auto-retry inside one tap, UAR makes one attempt per tap): **GhostLock 70% (10 taps), GPU 50% (6 taps), UAR 30% (10 taps; combined with early adb validation 2/9 it is 5/19 ≈ 26%)**; average time on success about **25.8 s / 59.4 s / 11.7 s** respectively. Failures may cause a kernel panic reboot or long retries; small sample, for reference only.
- **v4.12 fixes a CRLF line-ending bug in the unlock BL scripts**: in v4.8–v4.11, `unlock_script.sh` / `unlock_stage.sh` were saved with Windows CRLF line endings; `/system/bin/sh` treated the trailing `\r` as part of variable values (e.g. `WORK=/data/local/tmp\r`), so the unlock script could not create its log/result files and exited with `exit=1` immediately (symptom: tapping unlock BL shows "unlock failed (exit=1), devinfo not written"). v4.12 converts both unlock scripts to LF and verifies the script starts normally, detects the GhostLock/UAR root bridge, and reaches the devinfo-write stage.
- **v4.13 fixes `WIPE_FAIL` in the BL unlock flow**: when temporary root comes from GhostLock (the default method), its root command channel runs in the `u:r:kernel:s0` domain. The old unlock stage called `cmd recovery wipe f2fs` / `am broadcast MASTER_CLEAR` from that domain, which failed with `Can't find service: recovery/activity` (rc=20), so `devinfo` was already written to `01 01` but the data wipe failed (`WIPE_FAIL`); a second tap then reported "no need to unlock again" because flags were already `01 01`, leaving the device in an intermediate state (devinfo changed but data not wiped, no reboot). v4.13 moves the wipe out of the root stage into the Shizuku **shell domain** `unlock_script.sh`: the stage only writes `devinfo` and returns `WRITTEN_OK`, and the shell domain performs the wipe and reboot (binder works there; verified on device).
- **UAR is marked NOT RECOMMENDED**: besides having the lowest success rate and hard dependency on the exact kernel build, obtaining temporary root with it makes the phone noticeably laggy, slows every screen-off → screen-on transition, and manually disabling 「USB 调试」 in Developer options immediately crashes/reboots the phone and loses temporary root. The app shows it with a light-red/red-outlined not-recommended card style and a red 【不推荐】 badge, and requires an extra confirmation dialog (green cancel / red "我以知晓并继续") before execution — research/backup use only.
- After unlocking, the Bootloader is unlocked/orange, which may affect OTA updates and some banking/payment/DRM apps.
- Check that the unlocked state survives system updates or factory resets before relying on it.
- **v4.14 adds a "Re-lock BL" internal-build feature; it is NOT in release builds**: the release `prebuilt` APK is compiled with `INTERNAL_BUILD = false` and has **no** re-lock menu entry. Only a self-compiled build with `INTERNAL_BUILD = true` shows it. It requires an existing temporary root (never auto-acquired), writes `devinfo` back to `00 00`, wipes data and reboots.
- **v4.15 improves tap-to-response UX for unlock/re-lock**: tapping 「解锁BL」/「回锁BL」 now immediately shows a "正在检查设备状态…" progress dialog instead of appearing frozen while Shizuku ping + getprop + root query run. Also: (1) Bootloader state is read via local `getprop` (milliseconds, no extra Shizuku shell); (2) when a valid same-boot root is already cached, the fast path pops the first risk dialog directly without re-querying rootme; the re-lock root check was also moved off the UI thread.

> ### ⚠️ Re-lock BL disclaimer (internal feature)
>
> Re-locking the Bootloader is a **high-risk experimental feature**, provided only in the open-source build and NOT shipped in the release APK. By using it you acknowledge and agree:
>
> 1. Re-locking changes `devinfo` from unlocked to locked and wipes all data (irreversible).
> 2. If data is not fully wiped, the phone may show a "device corrupted / system damaged" screen — you must manually choose "清除全部数据" (wipe all data), **never** "修复系统" (repair system); the device may still fail to boot.
> 3. After re-locking, Magisk and other unlock-dependent persistent root will stop working; OTA, fingerprint payment and DRM behavior may change.
> 4. This feature has only been attempted on the specific model/OS version verified by this project; **other models/versions will very likely be bricked**.
> 5. Any device damage, failure to boot, data loss, warranty voiding or other direct/indirect loss is **your sole responsibility; the developer accepts no liability**. The software is provided "as is", without any express or implied warranty.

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
- GhostLock / [LSPrivilege](https://github.com/LSPosed/LSPrivilege) (CVE-2026-43499, bundling kernel profile collections) and [ghostlock-app](https://github.com/fython/ghostlock-app) — Linux kernel futex PI / rtmutex escalation CLI and profile extractor; this repo's `libghostlock.so` is compiled from that source with vivo 5.15 adaptation patches (skip tagB write, verify timeout, CPU count fix, root command channel).
- [xplicit-dev/RebirthRoot](https://github.com/xplicit-dev/RebirthRoot) (5.10 Android port of CVE-2026-143204), [ChaYeWuu/XRING-CVE-2026-143204](https://github.com/ChaYeWuu/XRING-CVE-2026-143204) (6.18 port, reference) and [V4bel/UAR](https://github.com/V4bel/UAR) (public analysis + Ubuntu PoC) — this repo's `libuar_stage.so` / `libuar_payload.so` are built by porting RebirthRoot to the device's 5.15.178 kernel (relocated `sk_buff`/`cred`/`io_ring_ctx` offsets and CFI jump-table addresses, removed fsync calls, musl and SELinux shell-domain adaptation).
- Community devinfo research: `Qingizi7/iQOO_Neo8_bl-unlock`, `nyako-cake/x90pro-plus-root-guide`, and other public write-ups.
- App icon **generated by AI**, watermark removed, transparent background preserved.

> Third-party binaries (`libexploit.so`, `libghostlock.so`, `libuar_stage.so`, `libuar_payload.so`) remain the property of their respective upstream authors and are governed by their upstream licenses; fetch them from upstream if needed and follow [docs/BUILD.md](docs/BUILD.md).

---

## 🔒 Privacy & Security

- Neither the source code nor the prebuilt APK contains device serial numbers, LAN IPs, credentials, signing keystores, or local absolute paths;
- Runtime logs stay on-device only (`/data/local/tmp/uar_*.log`, `/sdcard/UAR_*.txt`) and are never uploaded;
- Please do not expose your device serial number or other sensitive data in issues, PRs, or screenshots.

---

## 📄 License

Source code is released under the [MIT License](LICENSE); third-party components and binaries keep their respective upstream licenses. This repository is a technical record and tool archive only, and provides no warranty as to correctness, safety, or suitability of any content. Whether and how to use it is left to the user's own judgment.
