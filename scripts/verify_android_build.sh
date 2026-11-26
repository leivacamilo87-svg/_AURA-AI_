#!/usr/bin/env bash
# Run from the merged AURA Android project root (the directory containing gradlew).
set -Eeuo pipefail
ROOT="${1:-$PWD}"
if [[ ! -x "$ROOT/gradlew" ]]; then
  echo "ERROR: no se encontró gradlew ejecutable en: $ROOT" >&2
  echo "Uso: $0 /ruta/al/proyecto-AURA-AI" >&2
  exit 2
fi
cd "$ROOT"
if [[ -z "${JAVA_HOME:-}" ]]; then
  echo "AVISO: JAVA_HOME no está definido; Gradle intentará localizar Java." >&2
fi
if [[ -z "${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}" ]]; then
  echo "ERROR: define ANDROID_HOME o ANDROID_SDK_ROOT con la ruta del Android SDK." >&2
  exit 2
fi
mkdir -p build/reports/aura
REPORT="build/reports/aura/build-verification.txt"
{
  echo "AURA Android build verification"
  date -u '+UTC %Y-%m-%d %H:%M:%S'
  echo "Project: $ROOT"
  java -version 2>&1 || true
  echo "ANDROID_HOME=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-unset}}"
} | tee "$REPORT"
set +e
./gradlew --no-daemon --stacktrace testDebugUnitTest assembleDebug lintDebug 2>&1 | tee -a "$REPORT"
RESULT=${PIPESTATUS[0]}
set -e
if [[ $RESULT -ne 0 ]]; then
  echo "RESULT=FAILED (ver el informe anterior; puede ser red, SDK, dependencias o código)" | tee -a "$REPORT"
  exit "$RESULT"
fi
APK="$ROOT/app/build/outputs/apk/debug/app-debug.apk"
if [[ ! -f "$APK" ]]; then
  echo "ERROR: Gradle terminó pero no apareció $APK" | tee -a "$REPORT"
  exit 3
fi
sha256sum "$APK" | tee -a "$REPORT"
echo "RESULT=PASSED" | tee -a "$REPORT"
echo "APK=$APK" | tee -a "$REPORT"
