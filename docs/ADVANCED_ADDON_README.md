# AURA AI — Advanced Add-on 2 (v4)

Complemento de código fuente para `AURA_AI_Project_Complete_v2.zip`. Conserva la base original y añade módulos reutilizables para inteligencia local, voz, Living Core, memoria cifrada, aprendizaje local, multimedia, seguridad, VPN y evolución.

## Qué se amplió en esta versión

- Memoria local AES-256-GCM protegida por Android Keystore.
- Worker de aprendizaje que importa texto autorizado desde `filesDir`, comprueba SHA-256 y guarda el contenido cifrado; no usa red ni ejecuta archivos.
- Perfiles de voz asignables por personaje y selección opcional de voces TTS instaladas.
- Cues de expresiones y sincronización labial básica para un renderer 3D futuro.
- Router multimedia que bloquea proveedores remotos por defecto.
- Puerta de consentimiento de Android para VPN.
- Verificación de actualización con firma ECDSA y política de extracción ZIP segura para datos.
- Tests unitarios adicionales y guía de integración revisada.

## Límites importantes

Este ZIP no contiene llama.cpp compilado, modelo GGUF, renderer 3D, modelos de avatar, motores generativos de imagen/vídeo, backend WireGuard ni servidor VPN. Los módulos que dependen de esos componentes quedan documentados como pendientes, no como funciones terminadas. No se ha compilado contra el proyecto del usuario ni probado en el teléfono.

## Integración

1. Descomprime este ZIP.
2. Ejecuta `bash scripts/merge_into_project.sh /ruta/al/proyecto/aura_ai_bundle`.
3. Revisa `docs/DEPENDENCIES_AND_INTEGRATION.md` y añade solo las dependencias necesarias.
4. Ejecuta `./gradlew testDebugUnitTest` y `./gradlew assembleDebug` desde el proyecto base.

Consulta `docs/FEATURE_STATUS.md` para el estado exacto de cada módulo.

## Verificación final (build y Redmi)
Se agregan `scripts/verify_android_build.sh` para ejecutar unit tests + APK debug + lint, y `scripts/device_smoke_test.sh` para instalar/abrir el APK con ADB y recoger evidencias. Consulta `docs/BUILD_AND_DEVICE_VERIFICATION.md` y `docs/REDMI_DEVICE_TEST_PLAN.md`. Estos scripts preparan pruebas reproducibles, pero no equivalen a una compilación aprobada ni a una certificación en un Redmi hasta ejecutarse allí.

## Compatibilidad específica Redmi (v4)
Se añade una auditoría de solo lectura para Redmi Note 10 Pro 4G y una clase Kotlin que consulta las capacidades del Android donde se ejecuta AURA. Ver `docs/REDMI_COMPATIBILITY_AUDIT.md`. El script necesita ADB conectado; el perfil técnico no sustituye la prueba física ni certifica rendimiento.
