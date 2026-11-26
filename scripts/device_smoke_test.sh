#!/usr/bin/env bash
# Install and collect a non-destructive smoke-test report from a connected Android device.
set -Eeuo pipefail
APK="${1:-}"
PACKAGE="${2:-com.aura.ai.debug}"
OUT="${3:-aura-device-test-$(date +%Y%m%d-%H%M%S)}"
if [[ -z "$APK" || ! -f "$APK" ]]; then
  echo "Uso: $0 /ruta/app-debug.apk [package.id] [directorio-informe]" >&2
  exit 2
fi
command -v adb >/dev/null || { echo "ERROR: adb no está instalado." >&2; exit 2; }
mkdir -p "$OUT"
adb start-server >/dev/null
STATE="$(adb get-state 2>/dev/null || true)"
if [[ "$STATE" != "device" ]]; then
  echo "ERROR: no hay dispositivo autorizado. Comprueba USB debugging y acepta la huella RSA." >&2
  adb devices -l | tee "$OUT/adb-devices.txt"
  exit 4
fi
adb shell getprop > "$OUT/device-properties.txt"
adb shell getprop ro.product.model | tee "$OUT/model.txt"
adb shell getprop ro.build.version.release | tee "$OUT/android-version.txt"
adb shell getprop ro.build.version.sdk | tee "$OUT/android-api.txt"
adb install -r "$APK" | tee "$OUT/install.txt"
adb logcat -c
adb shell monkey -p "$PACKAGE" -c android.intent.category.LAUNCHER 1 | tee "$OUT/launch.txt"
sleep 8
adb shell dumpsys meminfo "$PACKAGE" > "$OUT/memory.txt" || true
adb shell dumpsys activity activities > "$OUT/activities.txt" || true
adb shell dumpsys battery > "$OUT/battery.txt" || true
adb logcat -d -t 5000 > "$OUT/logcat.txt"
if grep -E "FATAL EXCEPTION|Fatal signal|ANR in ${PACKAGE}" "$OUT/logcat.txt" > "$OUT/crash-markers.txt"; then
  echo "RESULT=REVIEW_REQUIRED: se encontraron marcadores de fallo; revisa crash-markers.txt y logcat.txt" | tee "$OUT/RESULT.txt"
  exit 5
fi
echo "RESULT=SMOKE_TEST_PASSED_NO_CRASH_MARKERS" | tee "$OUT/RESULT.txt"
echo "Nota: esto no valida todas las pantallas ni sensores; completa la lista manual de docs/REDMI_DEVICE_TEST_PLAN.md."
