#!/usr/bin/env bash
# Build offline with a user-owned PKCS12 keystore outside this directory.
set -euo pipefail
umask 077
cd "$(dirname "$0")"
: "${ANDROID_HOME:?Set ANDROID_HOME to the Android SDK directory}"
: "${HDMI_KEYSTORE:?Set HDMI_KEYSTORE to an absolute path to your own PKCS12 file}"
if [[ "$HDMI_KEYSTORE" != /* || ! -f "$HDMI_KEYSTORE" ]]; then
    echo "Expected an existing keystore at an absolute path" >&2
    exit 1
fi
if [[ -n "${JAVA_HOME:-}" ]]; then export PATH="$JAVA_HOME/bin:$PATH"; fi
bt="$ANDROID_HOME/build-tools/35.0.0"
verify="$ANDROID_HOME/build-tools/36.0.0"
jar="$ANDROID_HOME/platforms/android-35/android.jar"
work="$(mktemp -d ./build.XXXXXXXX)"
trap 'rm -rf "$work"' EXIT
mkdir "$work/classes" "$work/tests" dist
javac --release 8 -encoding UTF-8 -classpath "$jar" -d "$work/classes" src/local/db52c7/hdmiboot/*.java
javac --release 8 -encoding UTF-8 -classpath "$jar:$work/classes" -d "$work/tests" test/RouteTest.java
java -cp "$work/tests:$work/classes:$jar" local.db52c7.hdmiboot.RouteTest
"$bt/d8" --min-api 29 --lib "$jar" --output "$work" "$work"/classes/local/db52c7/hdmiboot/*.class
"$bt/aapt2" link -I "$jar" --manifest AndroidManifest.xml -o "$work/base.apk"
(cd "$work" && zip -q -X base.apk classes.dex)
"$bt/zipalign" -f 4 "$work/base.apk" "$work/aligned.apk"
"$bt/apksigner" sign --ks "$HDMI_KEYSTORE" --ks-key-alias hdmi \
    --v4-signing-enabled false --out "$work/HDMIBoot.apk" "$work/aligned.apk"
"$verify/apksigner" verify --verbose --print-certs "$work/HDMIBoot.apk"
"$verify/aapt" dump permissions "$work/HDMIBoot.apk"
mv "$work/HDMIBoot.apk" dist/
shasum -a 256 dist/HDMIBoot.apk
