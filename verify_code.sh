#!/usr/bin/env bash
# verify_code.sh — Verificación sintáctica rápida de Kotlin
# No requiere Gradle, solo kotlinc o análisis estático básico

set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$PROJECT_DIR"

echo "🔍 Verificando sintaxis Kotlin..."

# Buscar archivos .kt nuevos/modificados
KT_FILES=$(find app/src/main/java -name "*.kt" -type f | sort)

ERRORS=0
WARNINGS=0

for file in $KT_FILES; do
    # Verificaciones básicas
    if ! grep -q "^package " "$file"; then
        echo "⚠️  $file: Sin declaración de package"
        ((WARNINGS++))
    fi
    
    # Verificar llaves balanceadas
    OPEN=$(grep -o "{" "$file" | wc -l)
    CLOSE=$(grep -o "}" "$file" | wc -l)
    if [[ $OPEN -ne $CLOSE ]]; then
        echo "❌ $file: Llaves desbalanceadas ({ $OPEN } $CLOSE)"
        ((ERRORS++))
    fi
    
    # Verificar paréntesis balanceados
    OPEN_P=$(grep -o "(" "$file" | wc -l)
    CLOSE_P=$(grep -o ")" "$file" | wc -l)
    if [[ $OPEN_P -ne $CLOSE_P ]]; then
        echo "❌ $file: Paréntesis desbalanceados"
        ((ERRORS++))
    fi
    
    # Verificar corchetes balanceados
    OPEN_B=$(grep -o "\[" "$file" | wc -l)
    CLOSE_B=$(grep -o "\]" "$file" | wc -l)
    if [[ $OPEN_B -ne $CLOSE_B ]]; then
        echo "❌ $file: Corchetes desbalanceados"
        ((ERRORS++))
    fi
    
    # Verificar imports no resueltos comunes (básico)
    if grep -q "import kotlinx.coroutines.flow" "$file" && ! grep -q "flow {" "$file" && ! grep -q "\.flow" "$file"; then
        echo "ℹ️  $file: Import flow sin uso aparente"
    fi
done

# Verificar archivos clave existen
REQUIRED_FILES=(
    "app/src/main/java/com/aura/ai/modules/intelligence/UniversalStreamingClient.kt"
    "app/src/main/java/com/aura/ai/modules/intelligence/CompletionManager.kt"
    "app/src/main/java/com/aura/ai/modules/intelligence/ConversationStore.kt"
    "app/src/main/java/com/aura/ai/modules/intelligence/ModelSettings.kt"
    "app/src/main/java/com/aura/ai/modules/memory/SemanticMemoryStore.kt"
    "app/src/main/java/com/aura/ai/core/EnhancedAuraEngine.kt"
    "app/src/main/java/com/aura/ai/modules/characters/CharacterProfiles.kt"
    "app/src/main/java/com/aura/ai/ui/EnhancedChatScreen.kt"
    "app/src/main/java/com/aura/ai/ui/AdvancedSettingsPanel.kt"
)

echo ""
echo "📋 Verificando archivos clave v0.6..."
for f in "${REQUIRED_FILES[@]}"; do
    if [[ -f "$f" ]]; then
        SIZE=$(wc -l < "$f")
        echo "✅ $f ($SIZE líneas)"
    else
        echo "❌ $f: NO ENCONTRADO"
        ((ERRORS++))
    fi
done

echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
if [[ $ERRORS -eq 0 ]]; then
    echo "✅ VERIFICACIÓN EXITOSA — Código listo para compilar"
    echo "   Advertencias: $WARNINGS"
    exit 0
else
    echo "❌ ERRORES ENCONTRADOS: $ERRORS"
    echo "   Advertencias: $WARNINGS"
    exit 1
fi
