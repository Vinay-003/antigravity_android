#!/bin/bash
set -eu
cd "$(dirname "$0")"
test -s android/assets/linux.zip || { echo "Missing private runtime android/assets/linux.zip. See README.md." >&2; exit 1; }
sdk=${ORBIT_SDK:-/tmp/agbuild}
bt=${BUILD_TOOLS:-$sdk/android-15}
jar=${ANDROID_JAR:-$sdk/android-35/android.jar}
mkdir -p build/classes
"$bt/aapt2" compile --dir android/res -o build/res.zip
"$bt/aapt2" link -I "$jar" --manifest android/AndroidManifest.xml -A android/assets -o build/app.apk build/res.zip
javac -source 8 -target 8 -bootclasspath "$jar:$bt/core-lambda-stubs.jar" -d build/classes android/*.java
"$bt/d8" --lib "$jar" --min-api 30 --output build build/classes/dev/phone/agn/*.class
(cd build && zip -q app.apk classes.dex)
"$bt/zipalign" -f 4 build/app.apk build/aligned.apk
key="$HOME/.android/orbit.p12"
mkdir -p "$HOME/.android"
if [ ! -f "$key" ]; then
 umask 077
 keytool -genkeypair -keystore "$key" -alias orbit -keyalg RSA -validity 10000 -storepass android -dname CN=Orbit
fi
"$bt/apksigner" sign --ks "$key" --ks-pass pass:android --out AGY-Hub.apk build/aligned.apk
"$bt/apksigner" verify --verbose AGY-Hub.apk
