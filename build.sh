#!/bin/bash
# Build AwiMultiApp by Mang Awi AI — pipeline manual tanpa Gradle:
# aapt2 (resources) -> kotlinc -> d8 (dex) -> zipalign -> apksigner (release keystore).
set -e
ROOT="$(cd "$(dirname "$0")" && pwd)"
SDK="$HOME/workspace/android-sdk"
export JAVA_HOME="$HOME/workspace/jdk17"
export PATH="$JAVA_HOME/bin:$PATH"
AAPT2="$SDK/build-tools/34.0.0/aapt2"
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
KOTLINC="$HOME/workspace/kotlinc/bin/kotlinc"
BUILD="$ROOT/build"
SRC="$ROOT/app/src/main/java/id/mangawi/awimultiapp"
PASS=$(grep -oP 'storepass/keypass: \K.*' "$ROOT/keystore-info.txt")

rm -rf "$BUILD"
mkdir -p "$BUILD/gen" "$BUILD/classes" "$BUILD/dex"

echo "== 1. compile resources =="
"$AAPT2" compile --dir "$ROOT/app/src/main/res" -o "$BUILD/app-res.zip"

echo "== 2. link APK (tanpa dex) =="
"$AAPT2" link -I "$ANDROID_JAR" \
  --manifest "$ROOT/app/src/main/AndroidManifest.xml" \
  -o "$BUILD/app-unsigned.apk" \
  --auto-add-overlay \
  -R "$BUILD/app-res.zip" \
  --java "$BUILD/gen"

echo "== 3. compile Kotlin =="
"$KOTLINC" -J-Xmx1024m -jvm-target 1.8 -cp "$ANDROID_JAR" -d "$BUILD/classes" \
  "$SRC/AwiMultiApp.kt" "$SRC/CloneStore.kt" "$SRC/Ui.kt" \
  "$SRC/WebCloneActivity.kt" "$SRC/AddCloneActivity.kt" "$SRC/MainActivity.kt"

echo "== 4. dex (d8) =="
jar cf "$BUILD/classes.jar" -C "$BUILD/classes" .
"$SDK/build-tools/34.0.0/d8" --lib "$ANDROID_JAR" --min-api 24 --release \
  --output "$BUILD/dex" "$BUILD/classes.jar" "$HOME/workspace/kotlinc/lib/kotlin-stdlib.jar"

echo "== 5. masukkan classes.dex ke APK =="
python3 - "$BUILD/app-unsigned.apk" "$BUILD/dex" <<'PY'
import sys, zipfile, glob, os
apk, dexdir = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(apk, 'a', zipfile.ZIP_DEFLATED) as z:
    for f in sorted(glob.glob(os.path.join(dexdir, 'classes*.dex'))):
        z.write(f, os.path.basename(f))
print("dex ditambahkan:", sorted(os.path.basename(f) for f in glob.glob(os.path.join(dexdir, 'classes*.dex'))))
PY

echo "== 6. zipalign + sign (release keystore) =="
"$SDK/build-tools/34.0.0/zipalign" -f 4 "$BUILD/app-unsigned.apk" "$BUILD/app-aligned.apk"
"$SDK/build-tools/34.0.0/apksigner" sign --ks "$ROOT/awimultiapp-release.jks" \
  --ks-pass "pass:$PASS" --key-pass "pass:$PASS" \
  --out "$ROOT/AwiMultiApp-v1.0.apk" "$BUILD/app-aligned.apk"

echo "== 7. verifikasi =="
"$SDK/build-tools/34.0.0/apksigner" verify --verbose --print-certs "$ROOT/AwiMultiApp-v1.0.apk" | head -12
"$AAPT2" dump badging "$ROOT/AwiMultiApp-v1.0.apk" | head -6
ls -la "$ROOT/AwiMultiApp-v1.0.apk"
echo "SELESAI"
