#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
KEYSTORE="$ROOT_DIR/memoneet_release.jks"
KEY_ALIAS="memoneet"
STORE_PASS="memoneet123"
BUILT_APK="$ROOT_DIR/app/build/outputs/apk/release/app-release.apk"
OUT_APK="$ROOT_DIR/MemoNeet-QuestionBank-release.apk"

echo "=== [1/4] Detecting environment ==="
if [ -n "${ANDROID_SDK_ROOT:-}" ] && [ -d "$ANDROID_SDK_ROOT" ]; then
  SDK_DIR="$ANDROID_SDK_ROOT"
elif [ -n "${ANDROID_HOME:-}" ] && [ -d "$ANDROID_HOME" ]; then
  SDK_DIR="$ANDROID_HOME"
elif [ -d "/opt/android/sdk" ]; then
  SDK_DIR="/opt/android/sdk"
elif [ -d "$HOME/android-sdk" ]; then
  SDK_DIR="$HOME/android-sdk"
else
  echo "ERROR: Android SDK not found. Set ANDROID_SDK_ROOT or ANDROID_HOME."
  exit 1
fi
export ANDROID_SDK_ROOT="$SDK_DIR"
export ANDROID_HOME="$SDK_DIR"

if [ -n "${GRADLE_USER_HOME:-}" ]; then
  export GRADLE_USER_HOME
elif [ -d "/opt/gradle/.gradle" ]; then
  export GRADLE_USER_HOME="/opt/gradle/.gradle"
fi

if command -v gradle >/dev/null 2>&1; then
  GRADLE_BIN="$(command -v gradle)"
elif [ -x "$ROOT_DIR/gradlew" ]; then
  GRADLE_BIN="$ROOT_DIR/gradlew"
else
  echo "ERROR: Neither 'gradle' nor './gradlew' was found."
  exit 1
fi

CPU_CORES="$(nproc 2>/dev/null || echo 4)"
echo "SDK:         $ANDROID_SDK_ROOT"
echo "Gradle:      $GRADLE_BIN"
echo "Gradle home: ${GRADLE_USER_HOME:-default}"
echo "CPU cores:   $CPU_CORES"

echo "=== [2/5] Verifying release keystore & all 4 bundled databases ==="
if [ ! -f "$KEYSTORE" ]; then
  echo "ERROR: Release keystore missing at $KEYSTORE (refusing to regenerate to preserve signing identity)."
  exit 1
fi
REQUIRED_DBS=(
  "memoneet_biology.db"
  "memoneet_chemistry.db"
  "memoneet_physics.db"
  "nta_mock_2019.db"
)
for db in "${REQUIRED_DBS[@]}"; do
  DB_PATH="$ROOT_DIR/app/src/main/assets/db/$db"
  if [ ! -s "$DB_PATH" ]; then
    echo "ERROR: Required database missing or empty: $DB_PATH"
    exit 1
  fi
  echo "  OK: $db ($(stat -c%s "$DB_PATH") bytes)"
done

echo "=== [3/5] Building signed release APK ==="
# Reuse the warm Gradle daemon matching gradle.properties (no clean, no --no-daemon, no local.properties)
"$GRADLE_BIN" -p "$ROOT_DIR" :app:assembleRelease \
  --build-cache \
  --parallel \
  --configuration-cache \
  --max-workers="$CPU_CORES" \
  -Dorg.gradle.daemon=true \
  -x lint -x lintVitalRelease -x test \
  --console=plain

if [ ! -f "$BUILT_APK" ]; then
  echo "ERROR: Expected signed release APK not found at $BUILT_APK"
  exit 1
fi

rm -f "$OUT_APK"
cp -f "$BUILT_APK" "$OUT_APK"
sync

echo "=== [4/5] Verifying all 4 databases packaged inside APK ==="
APK_LISTING="$(unzip -lv "$OUT_APK")"
for db in "${REQUIRED_DBS[@]}"; do
  EXPECTED_BYTES="$(stat -c%s "$ROOT_DIR/app/src/main/assets/db/$db")"
  if ! echo "$APK_LISTING" | grep -q "assets/db/$db"; then
    echo "ERROR: $db is MISSING from $OUT_APK!"
    exit 1
  fi
  PACKAGED_BYTES="$(echo "$APK_LISTING" | awk -v target="assets/db/$db" '$NF==target{print $1; exit}')"
  if [ "$PACKAGED_BYTES" != "$EXPECTED_BYTES" ]; then
    echo "ERROR: Size mismatch for $db! Expected=$EXPECTED_BYTES, Packaged=$PACKAGED_BYTES"
    exit 1
  fi
  echo "  Verified in APK: assets/db/$db ($PACKAGED_BYTES bytes)"
done
APK_BYTES="$(stat -c%s "$OUT_APK")"
if [ "$APK_BYTES" -lt 55000000 ]; then
  echo "ERROR: Release APK is unexpectedly small ($APK_BYTES bytes); expected ~60 MB with all 4 uncompressed DBs!"
  exit 1
fi

echo "=== [5/5] Verifying APK signature & output ==="
APKSIGNER_BIN="$(find "$ANDROID_SDK_ROOT/build-tools" -maxdepth 2 -name apksigner -type f 2>/dev/null | sort -V | tail -n 1 || true)"
if [ -n "$APKSIGNER_BIN" ] && [ -x "$APKSIGNER_BIN" ]; then
  APK_CERT="$("$APKSIGNER_BIN" verify --print-certs "$OUT_APK" | awk '/certificate SHA-256 digest:/{print tolower($NF); exit}')"
  KEY_CERT="$(keytool -list -v -keystore "$KEYSTORE" -alias "$KEY_ALIAS" -storepass "$STORE_PASS" 2>/dev/null | awk '/SHA256:/{gsub(/:/,"",$NF); print tolower($NF); exit}')"
  if [ -z "$APK_CERT" ] || [ -z "$KEY_CERT" ] || [ "$APK_CERT" != "$KEY_CERT" ]; then
    echo "ERROR: Signature mismatch! APK SHA-256=$APK_CERT, keystore SHA-256=$KEY_CERT"
    exit 1
  fi
  echo "Signature verified (matches $KEY_ALIAS): SHA-256 $APK_CERT"
else
  echo "Note: apksigner not found; skipped cert digest check."
fi

ls -lh "$OUT_APK"
echo "SUCCESS: Signed release APK (~60 MB, all 4 DBs verified) ready at $OUT_APK"
