#!/usr/bin/env bash
# Installs a bundle on the running emulator the way Google Play would: only the parts meant for that phone.
# An APK built here holds everything, so it cannot show what a phone would miss (until 1.8 it was the languages).
#
#     bash tools/emulator/play-install.sh app/build/outputs/bundle/release/app-release.aab
#
# The parts are signed with the debug key, so they do not install over a release. Use a session that keeps
# nothing: `emulator -avd NAME -read-only -no-snapshot-save`, then `adb uninstall eu.kastroguru.astrokey`.
set -euo pipefail
sdk=${ANDROID_HOME:-$HOME/Android/Sdk}
jars=$HOME/.gradle/caches/modules-2/files-2.1      # bundletool came with the Android Gradle plugin
newest() { find "$jars/$1" -name "$2" ! -name '*-sources.jar' | sort -V | tail -1; }
class_path=$(newest com.android.tools.build/bundletool 'bundletool-*.jar')
for library in com.google.guava/guava:guava-*-jre.jar com.google.guava/failureaccess:*.jar com.google.protobuf/protobuf-java:protobuf-java-3*.jar com.google.protobuf/protobuf-java-util:*.jar \
    com.google.dagger/dagger:*.jar com.google.code.gson/gson:*.jar org.jetbrains.kotlin/kotlin-stdlib:*.jar javax.inject/javax.inject:*.jar \
    com.android.tools.build/aapt2-proto:*.jar org.bitbucket.b_c/jose4j:*.jar; do
    class_path+=:$(newest "${library%%:*}" "${library#*:}")
done
parts=$(mktemp -d)
trap 'rm -rf "$parts"' EXIT
bundletool() { java -Djava.io.tmpdir="$parts" -cp "$class_path" com.android.tools.build.bundletool.BundleToolMain "$@"; }

bundletool build-apks --bundle="$1" --output="$parts/app.apks" --connected-device --adb="$sdk/platform-tools/adb" \
    --aapt2="$(find "$sdk/build-tools" -name aapt2 | sort -V | tail -1)"
unzip -l "$parts/app.apks" | grep '\.apk$'
echo "download: $(bundletool get-size total --apks="$parts/app.apks" | tail -1 | cut -d, -f1) bytes"
bundletool install-apks --apks="$parts/app.apks" --adb="$sdk/platform-tools/adb"
