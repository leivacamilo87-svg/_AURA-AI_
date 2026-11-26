#!/usr/bin/env bash
set -euo pipefail
MODE="safe"
if [[ "${1:-}" == "--backup-and-replace" ]]; then MODE="replace"; shift; fi
TARGET="${1:-}"
if [[ -z "$TARGET" || ! -d "$TARGET" ]]; then
  echo "Uso: $0 [--backup-and-replace] /ruta/al/proyecto-AURA-AI" >&2
  exit 2
fi
SOURCE="$(cd "$(dirname "$0")/.." && pwd)/app/src/main/java/com/aura/ai/advanced"
DEST="$TARGET/app/src/main/java/com/aura/ai/advanced"
mapfile -d '' FILES < <(find "$SOURCE" -type f -print0)
COLLISIONS=()
for file in "${FILES[@]}"; do
  rel="${file#"$SOURCE"/}"
  out="$DEST/$rel"
  [[ -e "$out" ]] && COLLISIONS+=("$out")
done
if (( ${#COLLISIONS[@]} > 0 )) && [[ "$MODE" != "replace" ]]; then
  printf 'Se encontraron colisiones; no se copió ningún archivo:\n' >&2
  printf ' - %s\n' "${COLLISIONS[@]}" >&2
  echo "Compara los archivos. Si realmente deseas reemplazarlos, usa --backup-and-replace." >&2
  exit 3
fi
BACKUP="$TARGET/.aura-advanced-backup-$(date +%Y%m%d-%H%M%S)"
mkdir -p "$DEST"
for file in "${FILES[@]}"; do
  rel="${file#"$SOURCE"/}"
  out="$DEST/$rel"
  mkdir -p "$(dirname "$out")"
  if [[ -e "$out" ]]; then
    mkdir -p "$BACKUP/$(dirname "$rel")"
    cp -a "$out" "$BACKUP/$rel"
  fi
  cp -a "$file" "$out"
done
echo "Módulos copiados a: $DEST"
if [[ -d "$BACKUP" ]]; then echo "Respaldos: $BACKUP"; fi
echo "Revisa docs/DEPENDENCIES_AND_INTEGRATION.md antes de compilar."
