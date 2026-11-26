#!/usr/bin/env bash
# Merge this bundle into the parent repository, backing up collisions, then build/test.
set -euo pipefail
BUNDLE_DIR="$(cd "$(dirname "$0")" && pwd)"
if [[ "$(basename "$BUNDLE_DIR")" == "aura_ai_bundle" ]]; then ROOT="$(cd "$BUNDLE_DIR/.." && pwd)"; else ROOT="$BUNDLE_DIR"; fi
STAMP="$(date +%Y%m%d-%H%M%S)"
BACKUP="$ROOT/.aura-backups/$STAMP"
mkdir -p "$BACKUP"
echo "AURA: integrando archivos en $ROOT"
while IFS= read -r -d '' src; do
  rel="${src#"$BUNDLE_DIR"/}"
  [[ "$rel" == "install_aura.sh" ]] && continue
  [[ "$rel" == ".git"* ]] && continue
  dest="$ROOT/$rel"
  mkdir -p "$(dirname "$dest")"
  if [[ -e "$dest" ]] && ! cmp -s "$src" "$dest" 2>/dev/null; then
    mkdir -p "$BACKUP/$(dirname "$rel")"
    cp -a "$dest" "$BACKUP/$rel"
    echo "Respaldo: $rel"
  fi
  if [[ -d "$src" ]]; then mkdir -p "$dest"; else cp -f "$src" "$dest"; fi
done < <(find "$BUNDLE_DIR" -type f -print0)
if [[ "$BUNDLE_DIR/install_aura.sh" != "$ROOT/install_aura.sh" ]]; then cp -f "$BUNDLE_DIR/install_aura.sh" "$ROOT/install_aura.sh"; fi
chmod +x "$ROOT/gradlew" "$ROOT/build_apk.sh" "$ROOT/install_aura.sh"
cd "$ROOT"
echo "AURA: verificando Java, SDK y Gradle..."
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-17-openjdk-amd64}"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
export ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-$ANDROID_HOME}"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"
command -v java >/dev/null || { echo "ERROR: Java no está en PATH." >&2; exit 1; }
java -version
[[ -d "$ANDROID_HOME/platforms/android-36" ]] || { echo "ERROR: no se encuentra platforms/android-36 en $ANDROID_HOME" >&2; exit 1; }
[[ -d "$ANDROID_HOME/build-tools/36.0.0" ]] || { echo "ERROR: no se encuentra Build Tools 36.0.0 en $ANDROID_HOME" >&2; exit 1; }
./gradlew --version
./gradlew --no-daemon clean testDebugUnitTest assembleDebug
APK="$ROOT/app/build/outputs/apk/debug/app-debug.apk"
[[ -f "$APK" ]] || { echo "ERROR: no se generó el APK." >&2; exit 1; }
echo
echo "ÉXITO: APK generado en $APK"
echo "Los respaldos de archivos reemplazados están en: $BACKUP"
