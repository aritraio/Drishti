# Development environment setup

This guide records the **actual state** of the Mac development environment checked on 2026-12-24 and lists every remaining manual step needed before W02. No tools were installed and no shell dotfiles were modified automatically.

## Current Mac environment (verified read-only)

| Component | Observed status | Path or version |
| --- | --- | --- |
| Machine / OS | Ready | Apple M4, 16 GiB RAM, macOS 27.0.1 (`arm64`), 145 GiB free on `/` |
| Git | Ready | `/opt/homebrew/bin/git` (`2.56.1`) |
| Python | Ready (evaluation scripts / link checks) | `/usr/bin/python3` (`3.9.6`) |
| Homebrew | Ready | `/opt/homebrew/bin/brew` (`7.0.22`) |
| JDK 17 (Homebrew) | Installed, **not on default `JAVA_HOME`** | `/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home` (`17.0.21.1+0`) |
| System Java (`/usr/bin/java`) | Fails without `JAVA_HOME` | `Unable to locate a Java Runtime` |
| Android Command-Line Tools | Installed | `/opt/homebrew/share/android-commandlinetools/cmdline-tools/latest` |
| `android` CLI | Installed (reports usage metrics by default) | `/opt/homebrew/share/android-commandlinetools/cmdline-tools/latest/bin/android` (`1.1.17205650`) |
| Android Platform-Tools (`adb`) | Installed | `/opt/homebrew/bin/adb` (`37.0.3-16887417`) |
| Android SDK Platform | Installed | `platforms;android-36` (Android 16, API 36, rev 2) |
| Android SDK Build-Tools | Installed | `build-tools;36.0.0` |
| SDK Licenses | Accepted | 8 license files under `/opt/homebrew/share/android-commandlinetools/licenses` |
| `JAVA_HOME` / `ANDROID_HOME` env vars | **Not configured** | Unset in current shell; `~/.zprofile` only runs `brew shellenv`; no `~/.zshrc` exists |
| Gradle binary / wrapper | No global `gradle`; **no repo wrapper yet** | Expected in W02-B; `gradle-9.1.0-bin` is already cached under `~/.gradle/wrapper/dists/` |
| Cached Android Gradle deps | Present in `~/.gradle/caches` | AGP `9.0.1`, Kotlin `2.2.10` & `2.3.20`, Compose BOM `2026.03.01` (CameraX, MediaPipe and ML Kit are **not** cached yet) |
| Android Studio GUI | **Not installed** | Nothing matching Android Studio under `/Applications` |
| Connected Android device | **USB access verified** | Moto Edge 70 Fusion responded to read-only ADB inventory |

## Remaining Mac setup steps (run only when ready)

### 1. Export `JAVA_HOME` and `ANDROID_HOME`

You can either add these lines to `~/.zprofile` (or `~/.zshrc`) for permanent CLI access, or prefix individual commands:

```bash
export JAVA_HOME="/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home"
export ANDROID_HOME="/opt/homebrew/share/android-commandlinetools"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH"
```

Verify in a fresh terminal:

```bash
java -version
javac -version
adb version
sdkmanager --list_installed
```

> **Note:** `sdkmanager` prints a deprecation notice pointing to `android sdk`. When invoking `android`, pass `--no-metrics` to avoid CLI usage telemetry.

### 2. Choose headless CLI vs. Android Studio (optional)

- **Headless CLI:** `openjdk@17`, `android-commandlinetools`, `platform-tools`, `platforms;android-36`, and `build-tools;36.0.0` are already present. In W02-B, generate and verify the repository wrapper before building the Compose shell. A repo-local `local.properties` (ignored by `.gitignore`) can set:
  ```properties
  sdk.dir=/opt/homebrew/share/android-commandlinetools
  ```
- **Android Studio GUI (optional, ~1.3 GB+ download):** Install only if you want Layout Inspector, Compose Previews, Device Mirroring, or GUI profiler tools:
  ```bash
  brew install --cask android-studio
  ```
  If installed, point Android Studio's SDK location to `/opt/homebrew/share/android-commandlinetools` (or keep a single SDK directory so both CLI and IDE share packages).

### 3. Optional extra SDK packages (do not install until needed)

- No emulator system images are installed (`system-images/` absent). Because Drishti requires physical camera, TalkBack, offline TTS, and thermal verification on the **Moto Edge 70 Fusion**, skip emulator images unless you specifically need a headless Compose/TalkBack smoke test later.
- Wait until W02-B/W03-A to fetch CameraX, MediaPipe Tasks Vision, ML Kit bundled OCR, or EfficientDet-Lite model assets. Record source, version, size, licence, and redistribution status in [data rules](data.md#asset-register) before bundling any asset.

## Moto Edge 70 Fusion inspection steps (W01-B)

1. Enable **Developer options** and **USB debugging** on the phone, connect via USB, and accept the RSA prompt.
2. Run these read-only commands and copy the **non-personal** hardware/software values into [W01-B inventory](w01-b-inventory.md) (never commit serial numbers, IMEIs, accounts, or screenshots):

```bash
# Confirm connection (replace serial mentally; do not commit serials)
adb devices -l

# Model, Android version, API level, SDK, ABI & page size
adb shell getprop ro.product.manufacturer
adb shell getprop ro.product.model
adb shell getprop ro.build.version.release
adb shell getprop ro.build.version.sdk
adb shell getprop ro.build.version.security_patch
adb shell getprop ro.product.cpu.abi
adb shell getconf PAGE_SIZE

# RAM and free internal storage
adb shell grep -E 'MemTotal|MemAvailable' /proc/meminfo
adb shell df -h /data

# TalkBack / Android Accessibility Suite package & version
adb shell dumpsys package com.google.android.marvin.talkback | grep -E 'versionName|versionCode|enabled=' | head -n 10

# Installed TTS engines & default engine setting
adb shell cmd package query-services -a android.intent.action.TTS_SERVICE
adb shell settings get secure tts_default_synth

# Camera feature check & rear camera summary (check Camera2 hardware level)
adb shell pm list features | grep android.hardware.camera
adb shell dumpsys media.camera | grep -E 'Camera [0-9]+|Facing|INFO_SUPPORTED_HARDWARE_LEVEL' | head -n 30
```

3. On the phone UI (before airplane mode), inspect **Settings → Accessibility → TalkBack** and **Settings → System → Languages → Speech → Text-to-speech output → Preferred engine → Settings → Install voice data**:
   - Check whether **English (India) (`en-IN`)** offline voice data is installed; if not, download it on Wi-Fi before T01.
   - Confirm fallback **English (United States) (`en-US`)** or another offline `en` voice pack exists.
   - Never rely on network-only voices.

## Teammate setup note (A & B)

- Each developer keeps their own `local.properties` and any local evaluation/shadow-log folder **outside** Git (see [.gitignore](../.gitignore) and [data rules](data.md)).
- Keep `Drishti.md`, `specs.md`, and `evaluation/README.md` synchronized whenever a toolchain version or OS finding changes a decision in [decisions.md](../decisions.md).
