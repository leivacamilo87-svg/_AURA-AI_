#!/usr/bin/env bash
# Read-only compatibility audit for Redmi Note 10 Pro / Android 13 target.
set -Eeuo pipefail
OUT="${1:-aura-redmi-compatibility-$(date +%Y%m%d-%H%M%S)}"
mkdir -p "$OUT"
command -v adb >/dev/null || { echo "ERROR: adb no está instalado; instala Android platform-tools." >&2; exit 2; }
adb start-server >/dev/null
if [[ "$(adb get-state 2>/dev/null || true)" != "device" ]]; then
  echo "ERROR: conecta el Redmi con depuración USB autorizada, o usa adb por Wi-Fi." >&2
  adb devices -l | tee "$OUT/adb-devices.txt"
  exit 4
fi
getprop() { adb shell getprop "$1" 2>/dev/null | tr -d '\r'; }
MODEL="$(getprop ro.product.model)"
DEVICE="$(getprop ro.product.device)"
MANUFACTURER="$(getprop ro.product.manufacturer)"
ANDROID="$(getprop ro.build.version.release)"
API="$(getprop ro.build.version.sdk)"
ABI="$(getprop ro.product.cpu.abi)"
ABILIST="$(getprop ro.product.cpu.abilist)"
RAM_KB="$(adb shell awk '/MemTotal/ {print $2}' /proc/meminfo | tr -d '\r')"
RAM_MB=$(( ${RAM_KB:-0} / 1024 ))
STORAGE="$(adb shell df -h /data | tail -n 1 | tr -s ' ' | tr -d '\r')"
THERMAL="$(adb shell dumpsys thermalservice 2>/dev/null | head -n 80 | tr -d '\r' || true)"
{
  echo "AURA AI - REDMI COMPATIBILITY AUDIT"
  echo "Date UTC: $(date -u +%FT%TZ)"
  echo "Manufacturer: $MANUFACTURER"
  echo "Model: $MODEL"
  echo "Device codename: $DEVICE"
  echo "Android release: $ANDROID"
  echo "API level: $API"
  echo "Primary ABI: $ABI"
  echo "ABI list: $ABILIST"
  echo "Total RAM approx MB: $RAM_MB"
  echo "Storage: $STORAGE"
  echo
  echo "Checks (reference target: Redmi Note 10 Pro 4G, Snapdragon 732G, Android 13, 6 GB RAM):"
  [[ "$MANUFACTURER" == *[Xx]iaomi* || "$MANUFACTURER" == *[Rr]edmi* ]] && echo "PASS manufacturer resembles Xiaomi/Redmi" || echo "WARN manufacturer string differs; verify exact model manually"
  [[ "$MODEL" == *"Note 10 Pro"* ]] && echo "PASS model name resembles Redmi Note 10 Pro" || echo "WARN model string does not identify Redmi Note 10 Pro exactly"
  [[ "$API" =~ ^[0-9]+$ ]] && (( API >= 33 )) && echo "PASS Android API >= 33" || echo "WARN Android API is below 33 or unknown"
  [[ "$ABILIST" == *arm64-v8a* ]] && echo "PASS arm64-v8a ABI available" || echo "WARN arm64-v8a ABI not reported"
  (( RAM_MB >= 5500 )) && echo "PASS RAM near/above 6 GB nominal class" || echo "WARN reported RAM below 5.5 GB; tune model size and concurrency"
  echo
  echo "THERMAL SERVICE SNAPSHOT (device-specific; availability varies):"
  echo "$THERMAL"
  echo
  echo "IMPORTANT: this audit reads device properties only. It does not benchmark GPU/NPU, validate camera/biometric flows, or certify MIUI behavior."
} | tee "$OUT/REPORT.txt"
adb shell dumpsys meminfo > "$OUT/system-memory.txt" 2>&1 || true
adb shell pm list features > "$OUT/android-features.txt" 2>&1 || true
adb shell getprop > "$OUT/all-properties.txt" 2>&1 || true
echo "Saved report: $OUT/REPORT.txt"
