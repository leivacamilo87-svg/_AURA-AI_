# Reanudar AURA AI
1. Leer PROJECT_STATE.json, PENDING_TASKS.json y DEVELOPMENT_LOG.md.
2. Conservar este árbol y crear copia antes de cambios grandes.
3. Ejecutar `bash scripts/project_preflight.sh`.
4. Configurar JDK 17 + Android SDK/NDK y ejecutar `./gradlew testDebugUnitTest assembleDebug`.
5. Corregir errores reales antes de añadir nuevas funciones.
6. No marcar como terminado un motor si solo existe su interfaz/contrato.
7. Probar en Redmi M2101K6R; registrar RAM, temperatura, batería y resultados.
