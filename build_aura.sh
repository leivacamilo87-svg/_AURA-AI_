#!/usr/bin/env bash
# build_aura.sh — Build script para AURA AI v0.6+
# Uso: ./build_aura.sh [debug|release]
# Requiere: JDK 17+, Android SDK (API 36), Gradle 8.13+

set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BUILD_TYPE="${1:-debug}"

echo "🔨 Building AURA AI v0.6 ($BUILD_TYPE)..."
echo "📁 Project: $PROJECT_DIR"

# Verificar JDK
if ! command -v java &> /dev/null; then
    echo "❌ Java no encontrado. Instala JDK 17+"
    exit 1
fi
JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | cut -d'.' -f1)
if [[ "$JAVA_VERSION" -lt 17 ]]; then
    echo "❌ Java $JAVA_VERSION detectado. Se requiere JDK 17+"
    exit 1
fi
echo "☕ Java: $(java -version 2>&1 | head -1)"

# Verificar Android SDK
if [[ -z "${ANDROID_HOME:-}" ]]; then
    # Intentar ubicaciones comunes
    for loc in "$HOME/Android/Sdk" "$HOME/Library/Android/sdk" "/opt/android-sdk" "/usr/local/android-sdk"; do
        if [[ -d "$loc/platforms/android-36" ]]; then
            export ANDROID_HOME="$loc"
            break
        fi
    done
fi

if [[ -z "${ANDROID_HOME:-}" ]] || [[ ! -d "$ANDROID_HOME/platforms/android-36" ]]; then
    echo "❌ Android SDK API 36 no encontrado."
    echo "   Establece ANDROID_HOME o instala API 36 via Android Studio/sdkmanager"
    exit 1
fi
echo "📱 Android SDK: $ANDROID_HOME (API 36)"

# Verificar/crear local.properties
if [[ ! -f "$PROJECT_DIR/local.properties" ]]; then
    echo "sdk.dir=$ANDROID_HOME" > "$PROJECT_DIR/local.properties"
    echo "📝 Creado local.properties"
fi

# Aceptar licencias si es necesario
LICENSE_FILE="$ANDROID_HOME/licenses/android-sdk-license"
if [[ ! -f "$LICENSE_FILE" ]]; then
    echo "⚠️  Licencias de Android SDK no aceptadas."
    read -p "¿Aceptar licencias de Google Android SDK? (y/N): " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        mkdir -p "$ANDROID_HOME/licenses"
        echo "24333f8a63b6825ea9c5514f83c2829b004d1fee" > "$LICENSE_FILE"
        echo "✅ Licencias aceptadas"
    else
        echo "❌ Build requiere licencias aceptadas"
        exit 1
    fi
fi

# Ejecutar Gradle
cd "$PROJECT_DIR"

GRADLE_OPTS=(
    "--no-daemon"
    "-Dorg.gradle.jvmargs=-Xmx2g"
    "-Dorg.gradle.workers.max=2"
    "-Dorg.gradle.native=false"
    "-Dorg.gradle.vfs.watch=false"
    "-Dkotlin.compiler.execution.strategy=in-process"
    "-Pandroid.aapt2FromMavenOverride=$(command -v aapt2 || echo '')"
)

if [[ "$BUILD_TYPE" == "release" ]]; then
    TASK=":app:bundleRelease"
    OUTPUT="app/build/outputs/bundle/release/app-release.aab"
else
    TASK=":app:assembleDebug"
    OUTPUT="app/build/outputs/apk/debug/app-debug.apk"
fi

echo "🚀 Ejecutando: ./gradlew $TASK"
./gradlew $TASK "${GRADLE_OPTS[@]}"

if [[ -f "$OUTPUT" ]]; then
    SIZE=$(du -h "$OUTPUT" | cut -f1)
    echo ""
    echo "✅ BUILD EXITOSO"
    echo "📦 Output: $OUTPUT ($SIZE)"
    echo ""
    echo "Para instalar en dispositivo:"
    echo "  adb install -r $OUTPUT"
else
    echo "❌ Build falló - output no encontrado"
    exit 1
fi
