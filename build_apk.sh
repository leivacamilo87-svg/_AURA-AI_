#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-17-openjdk-amd64}"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
export ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-$ANDROID_HOME}"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"
[[ -x "$JAVA_HOME/bin/java" ]] || { echo "ERROR: Java no encontrado en $JAVA_HOME" >&2; exit 1; }
[[ -d "$ANDROID_HOME/platforms/android-36" ]] || { echo "ERROR: falta Android SDK Platform 36 en $ANDROID_HOME" >&2; exit 1; }
[[ -d "$ANDROID_HOME/build-tools/36.0.0" ]] || { echo "ERROR: falta Android Build Tools 36.0.0 en $ANDROID_HOME" >&2; exit 1; }
java -version
./gradlew --no-daemon clean testDebugUnitTest assembleDebug
APK="$ROOT/app/build/outputs/apk/debug/app-debug.apk"
[[ -f "$APK" ]] || { echo "ERROR: Gradle terminó pero no se encontró el APK esperado." >&2; exit 1; }
echo
echo "AURA APK creado: $APK"
