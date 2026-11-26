#!/usr/bin/env bash
# Lightweight Gradle 8.13 bootstrapper for Codespaces; downloads official distribution on first run.
set -euo pipefail
VERSION="8.13"
CACHE_ROOT="${GRADLE_USER_HOME:-$HOME/.gradle}/aura-bootstrap"
DIST="$CACHE_ROOT/gradle-$VERSION"
if [[ ! -x "$DIST/bin/gradle" ]]; then
  mkdir -p "$CACHE_ROOT"
  TMP="$CACHE_ROOT/gradle-$VERSION.zip.part"
  echo "AURA: descargando Gradle $VERSION (solo la primera vez)..."
  curl --fail --location --retry 3 --connect-timeout 20 "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -o "$TMP"
  unzip -q -o "$TMP" -d "$CACHE_ROOT"
  rm -f "$TMP"
fi
exec "$DIST/bin/gradle" "$@"
