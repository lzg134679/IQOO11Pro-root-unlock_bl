# 构建说明 / Build Guide

> 本仓库源码对应预编译版本 `prebuilt/iQOO11Pro-root-unlock-v4.15.apk`（versionName 4.15 / versionCode 19）。
>
> **回锁 BL 选项（内测）**：源码 `MainActivity.java` 中 `INTERNAL_BUILD = true` 时，菜单会显示「回锁BL（内测）」；对外发布的 `prebuilt` APK 由 `INTERNAL_BUILD = false` 编译，**不含该菜单项**。回锁功能需要自行下载源码、把 `INTERNAL_BUILD` 设为 `true` 编译才会出现。相关脚本：`assets/relock_script.sh` / `assets/relock_stage.sh`（打包为 `librelock_script.so` / `librelock_stage.so`）。
> 欢迎使用下面任一方式重新构建；**请使用你自己的签名密钥，且不要把 keystore 或密码提交到仓库**。

## 方式一：Android Studio / Gradle（推荐）

1. 新建一个 Android 应用工程：
   - Application ID / package：`com.uar.rootapp`
   - minSdk：`26`，targetSdk：`29`（保持 `extractNativeLibs` 为 `true`）
   - 语言：Java
2. 合入源码与资源：
   - `app/src/main/java/com/uar/rootapp/MainActivity.java`
   - `app/src/main/AndroidManifest.xml`（权限 `moe.shizuku.manager.permission.API_V23`、`ShizukuProvider`、`android:label="临时root-iQOO11Pro"`、图标等）
   - `app/src/main/res/mipmap-*/ic_launcher.png`
3. 合入运行库文件（放在 `app/src/main/jniLibs/arm64-v8a/`，**文件名必须保持 `lib*.so`**）：
   - `libexploit.so` = `app/libs/arm64-v8a/libexploit.so`（GPU exploit，第三方，CVE-2025-21479）
   - `librootme.so` = `app/libs/arm64-v8a/librootme.so`
   - `libghostlock.so` = `app/libs/arm64-v8a/libghostlock.so`（GhostLock CLI，第三方，CVE-2026-43499）
   - `libghostprofile.so` = `app/libs/arm64-v8a/libghostprofile.so`（本机内核 profile，直接复制并改名）
   - `libuar_stage.so` = `app/libs/arm64-v8a/libuar_stage.so`（UAR exploit，CVE-2026-143204，RebirthRoot 5.15 移植）
   - `libuar_payload.so` = `app/libs/arm64-v8a/libuar_payload.so`（UAR root shell 监听器，127.0.0.1:14444）
   - `libroot_script.so` = `app/src/main/assets/root_script.sh`（纯文本脚本，直接改名放入）
   - `libunlock_script.so` = `app/src/main/assets/unlock_script.sh`
   - `libunlock_stage.so` = `app/src/main/assets/unlock_stage.sh`
   - `librelock_script.so` = `app/src/main/assets/relock_script.sh`（回锁 BL 总控，仅内测）
   - `librelock_stage.so` = `app/src/main/assets/relock_stage.sh`（回锁 BL root 阶段，仅内测）
   > App 通过 `getApplicationInfo().nativeLibraryDir` 找到这些文件；脚本类文件以 `lib*.so` 形式打包后会被系统解压到 native 库目录，供 `sh` 执行。
4. 依赖 Shizuku API：可使用 Shizuku 官方发布的 13.1.5 API/AIDL/Shared（如 `dev.rikka.shizuku:api:13.1.5`、`dev.rikka.shizuku:provider:13.1.5`，或从对应 AAR 提取 `classes.jar`）。`MainActivity` 通过反射调用 `Shizuku.newProcess(String[], String[], String)`；若你的 Shizuku 版本访问受限，可将该方法改为 public（本仓库预编译 APK 所基于的工程即做了此处理）。
5. 使用 Android Studio 生成并签名 APK（Build → Generate Signed Bundle/APK），或命令行 `./gradlew assembleRelease`。

## 方式二：apktool + javac + D8 命令行（与预编译 APK 的实际流程一致）

环境：JDK 17+（本项目实测使用 Zulu 25）、`android.jar`（API 30）、`r8.jar`（含 D8）、`apktool.jar` 2.11.1、自己的 keystore。

```bash
# 1) 编译 Java -> class -> dex
javac -encoding UTF-8 -source 8 -target 8 \
      -bootclasspath android.jar \
      -cp "shizuku-api-classes.jar:shizuku-aidl-classes.jar:shizuku-shared-classes.jar" \
      -d out app/src/main/java/com/uar/rootapp/MainActivity.java

java -cp r8.jar com.android.tools.r8.D8 --release --min-api 26 \
     --lib android.jar --output dexout out/com/uar/rootapp/*.class

# 2) 将 classes.dex 打成仅含 dex 的 zip，用 apktool 反编出 smali
python -c "import zipfile;z=zipfile.ZipFile('tiny.apk','w',zipfile.ZIP_DEFLATED);z.write('dexout/classes.dex','classes.dex');z.close()"
java -jar apktool.jar d tiny.apk -o tiny_dec -f

# 3) 组装 apktool 工程（参考本仓库 app/ 的 apktool.yml、AndroidManifest.xml、res）
#    工程内需要：
#    - smali/com/uar/rootapp/        <- tiny_dec/smali/com/uar/rootapp/
#    - smali/rikka/..., smali/moe/... <- Shizuku API 13.1.5 (api/provider/aidl/shared) 反编的 smali
#    - res/mipmap-*/ic_launcher.png   <- 本仓库 app/src/main/res/
#    - lib/arm64-v8a/ 下放置 libexploit.so、librootme.so、libghostlock.so、libghostprofile.so、
#      libuar_stage.so、libuar_payload.so，以及改名后的
#      libroot_script.so、libunlock_script.so、libunlock_stage.so、
#      librelock_script.so、librelock_stage.so（回锁，仅内测）
#
#    注意：Windows 下 apktool 调 aapt2 不支持含中文的工程绝对路径，
#    请先把工程复制到纯 ASCII 路径（例如 C:\build\app_project）再打包。

# 4) 打包并签名（请替换成你自己的 keystore / alias）
java -jar apktool.jar b app_project -o unsigned.apk
apksigner sign --ks my-release-key.jks --ks-key-alias mykey \
      --out iQOO11Pro-root-unlock-v4.15.apk unsigned.apk
# 或（本项目预编译包使用的旧式 v1 签名）：
# jarsigner -keystore my.keystore -sigalg SHA256withRSA -digestalg SHA-256 \
#           -signedjar signed.apk unsigned.apk mykey
```

> 说明：`apktool.yml` 中 `versionInfo` 对应 `versionCode: '19'` / `versionName: '4.15'`；`AndroidManifest.xml` 中的 `versionCode/versionName` 需保持一致。

## 验证安装包

```bash
adb install -r prebuilt/iQOO11Pro-root-unlock-v4.15.apk
adb shell dumpsys package com.uar.rootapp | grep -E "versionName|versionCode"
adb shell cmd package resolve-activity --brief com.uar.rootapp
```

## 签名与安全说明

- 仓库**不包含**任何签名证书/keystore/密码；预编译 APK 由仓库持有者的自用密钥签名，仅供直接安装体验。
- 若需长期分发，请创建并妥善保管自己的 keystore；`libexploit.so`、`libghostlock.so`、`libuar_stage.so`、`libuar_payload.so` 为第三方二进制，分发前请遵守其上游许可。
- 发布前请确认你没有把设备序列号、局域网 IP、账号密码、个人路径等信息写入脚本或配置。
