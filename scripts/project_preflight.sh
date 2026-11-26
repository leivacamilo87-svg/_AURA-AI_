#!/usr/bin/env bash
# Offline structural checks for the AURA AI Android project.
set -Eeuo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
fail=0
ok() { printf 'PASS  %s\n' "$1"; }
warn() { printf 'WARN  %s\n' "$1"; }
err() { printf 'FAIL  %s\n' "$1"; fail=1; }

for f in settings.gradle.kts build.gradle.kts gradle/wrapper/gradle-wrapper.properties app/build.gradle.kts app/src/main/AndroidManifest.xml app/src/main/java/com/aura/ai/MainActivity.kt; do
  [[ -s "$f" ]] && ok "required file exists: $f" || err "required file missing/empty: $f"
done

if grep -q 'distributionUrl=.*gradle-8\.13' gradle/wrapper/gradle-wrapper.properties; then ok 'Gradle wrapper targets 8.13'; else warn 'Gradle wrapper version differs from the documented target'; fi
if grep -q 'compileSdk = 36' app/build.gradle.kts; then ok 'compileSdk 36 configured'; else warn 'compileSdk is not 36'; fi
if grep -q 'minSdk = 26' app/build.gradle.kts; then ok 'minSdk 26 configured'; else warn 'minSdk differs from the project baseline'; fi
if grep -q 'androidx.biometric:biometric' app/build.gradle.kts && grep -q 'work-runtime-ktx' app/build.gradle.kts; then ok 'biometric and WorkManager dependencies declared'; else err 'required add-on dependencies missing'; fi

script_count=0
while IFS= read -r -d '' script; do
  bash -n "$script" || err "shell syntax: $script"
  script_count=$((script_count + 1))
done < <(find scripts -maxdepth 1 -type f -name '*.sh' -print0)
ok "$script_count shell scripts passed bash -n"

if grep -RInE 'TODO|FIXME|IMPLEMENT_ME|YOUR_API_KEY_HERE' app/src/main/java; then
  warn 'placeholder markers found in source; inspect the lines above'
else
  ok 'no common TODO/API-key placeholder markers in app source'
fi

if command -v java >/dev/null 2>&1; then java -version 2>&1 | head -n 1; else warn 'Java is not installed; Android build cannot run here'; fi
if [[ -n "${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}" ]]; then ok 'Android SDK environment variable is configured'; else warn 'ANDROID_HOME/ANDROID_SDK_ROOT not set; full Android build is unavailable'; fi
if command -v adb >/dev/null 2>&1; then ok 'ADB is installed'; else warn 'ADB is not installed; physical-device automation unavailable'; fi

if (( fail != 0 )); then
  echo 'PREFLIGHT: FAILED'
  exit 1
fi
echo 'PREFLIGHT: STRUCTURAL CHECKS PASSED (this is not an Android build or device certification)'
