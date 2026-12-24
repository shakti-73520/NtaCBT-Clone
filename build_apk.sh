#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SDK_DIR="$HOME/android-sdk"
KEYSTORE="$ROOT_DIR/memoneet_release.jks"
OUT_APK="$ROOT_DIR/MemoNeet-QuestionBank-release.apk"

echo "=== [1/5] Checking Gradle & ARM64 aapt2 ==="
if ! command -v gradle >/dev/null 2>&1; then
  pkg install -y gradle
fi
if ! command -v aapt2 >/dev/null 2>&1; then
  pkg install -y aapt2
fi
AAPT2_BIN="$(command -v aapt2)"

echo "=== [2/5] Checking Android SDK & Build-Tools ==="
if [ ! -x "$SDK_DIR/cmdline-tools/latest/bin/sdkmanager" ]; then
  mkdir -p "$SDK_DIR/cmdline-tools"
  curl -L -o "$TMPDIR/cmdline-tools.zip" "https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"
  unzip -q -o "$TMPDIR/cmdline-tools.zip" -d "$SDK_DIR/cmdline-tools"
  mv "$SDK_DIR/cmdline-tools/cmdline-tools" "$SDK_DIR/cmdline-tools/latest"
  rm -f "$TMPDIR/cmdline-tools.zip"
fi

if [ ! -d "$SDK_DIR/platforms/android-35" ] || [ ! -d "$SDK_DIR/build-tools/35.0.0" ]; then
  yes | "$SDK_DIR/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$SDK_DIR" \
    "platform-tools" "platforms;android-35" "build-tools;35.0.0"
fi

echo "=== [3/5] Checking Release Keystore ==="
if [ ! -f "$KEYSTORE" ]; then
  keytool -genkeypair -v -keystore "$KEYSTORE" -alias memoneet \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass memoneet123 -keypass memoneet123 \
    -dname "CN=MemoNeet, OU=QBank, O=MemoNeet, L=India, S=India, C=IN"
fi

echo "sdk.dir=$SDK_DIR" > "$ROOT_DIR/local.properties"

echo "=== [4/5] Building Signed Release APK ==="
cd "$ROOT_DIR"
ANDROID_HOME="$SDK_DIR" gradle assembleRelease -Pandroid.aapt2FromMavenOverride="$AAPT2_BIN"

echo "=== [5/5] Moving Signed APK to Project Root ==="
BUILT_APK="$ROOT_DIR/app/build/outputs/apk/release/app-release.apk"
if [ ! -f "$BUILT_APK" ]; then
  echo "ERROR: Expected APK not found at $BUILT_APK"
  exit 1
fi
cp -f "$BUILT_APK" "$OUT_APK"
ls -lh "$OUT_APK"
echo "SUCCESS: Signed Release APK ready at $OUT_APK"
