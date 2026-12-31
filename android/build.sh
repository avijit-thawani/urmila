#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
sdk=${ANDROID_HOME:-"$HOME/Library/Android/sdk"}
export PATH="${JAVA_HOME:?Set JAVA_HOME to JDK 17}/bin:$sdk/build-tools/35.0.0:$PATH"
jar=$sdk/platforms/android-35/android.jar
umask 077
mkdir -p build
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
javac --release 8 -classpath "$jar" -d "$tmp" *.java
aapt2 link -I "$jar" --manifest AndroidManifest.xml -A assets -o "$tmp/base.apk"
(
 cd "$tmp"
 d8 --min-api 29 --lib "$jar" org/urmila/nudge/*.class
 zip -q base.apk classes.dex
)
zipalign -f 4 "$tmp/base.apk" build/aligned.apk
key=build/local.keystore
if [[ ! -e $key ]]; then
 head -c 32 /dev/urandom | base64 > build/local.pass
 keytool -genkeypair -alias debug -keystore "$key" -storepass:file build/local.pass -keypass:file build/local.pass -dname CN=Debug -keyalg RSA -validity 10000
fi
apksigner sign --ks "$key" --ks-pass file:build/local.pass --out build/urmila.apk build/aligned.apk
apksigner verify build/urmila.apk
