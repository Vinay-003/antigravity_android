# AGY Hub for Android

An independent Android compatibility experiment for developers who want to work with files on an ARM64 phone. A WebView displays the Hub served by a local Linux process under PRoot. The app needs no laptop or Termux. Sign-in and model requests need internet access.

**Source snapshot v0.2.** This repository contains the Android wrapper only. A fresh clone cannot run the full app. Google's Antigravity server, Linux runtime and personal APK are excluded. This project is unaffiliated with Google.

## Run the folder validation tests

With JDK 21, from the repository root, run

```sh
mkdir -p build/tests
javac -d build/tests android/Folder.java tests/FolderTest.java
java -cp build/tests FolderTest
```

## Build with an existing private runtime

Use Android SDK platform 35, Build Tools 35.0.0, JDK 21 and zip. Supply a trusted, authorized ARM64 runtime as `android/assets/linux.zip`. The tested layout includes host/proot, host/loader and their libraries, bin/language_server (2.43.1), bin/bash, bin/busybox, lib/ and etc/ including CA certificates. See android/Linux.java for startup details. There is no automated runtime installer.

```sh
export ANDROID_JAR="$ANDROID_HOME/platforms/android-35/android.jar"
export BUILD_TOOLS="$ANDROID_HOME/build-tools/35.0.0"
bash build.sh
adb install -r AGY-Hub.apk
```

The script uses a development key at ~/.android/orbit.p12 with a public development password. Keep builds private. Android 11+ is required. The app targets API 28 for executable compatibility.

## Try a workspace

Start with the default private workspace. For shared files, tap the top strip, grant All files access, then tap again and choose one backed-up folder. Open /phone in Hub. Switching folders restarts the server and reuses that path. Save work and start a new conversation after switching.

Internal storage exposes accessible shared storage under /phone. Test shared storage checks Movies, Download and DCIM and writes a temporary file under Documents/AGY-Test. Android restrictions still apply to other apps' private files and protected directories.

PRoot provides no isolation guarantee. Folder selection does not narrow the Android permission. Commands can change real files. Use trusted projects only. The WebView uses local HTTP. End-to-end authenticated coding and Electron-dependent features remain unverified.

Maintained by [Vinay-003](https://github.com/Vinay-003). See [contributing](CONTRIBUTING.md).
