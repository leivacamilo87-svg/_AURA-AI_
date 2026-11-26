# Ampliación AURA AI 0.3.0-dev

Esta entrega añade código útil y contratos más concretos, pero **no completa por sí sola todos los motores avanzados**.

## Añadido
- `CharacterMemoryStore`: memoria cifrada AES-GCM por personaje, con namespace separado.
- `GgufModelRepository`: importación explícita desde URI a almacenamiento privado, validación GGUF y SHA-256.
- `RedmiInferenceProfile`: valores conservadores iniciales (2-4 hilos, contexto 1024, salida 256); requieren benchmark.
- `AvatarAssetContract`: valida archivos glTF/GLB y referencia de licencia, no renderiza.
- `VpnEngineContract`: define la integración del backend, no crea túneles.
- `08_EVOLUTION/development_memory/`: estado persistente y tareas para reanudar.

## Aún bloqueado por implementación/recursos
1. `libaura_llama.so` real: compilar llama.cpp con Android NDK y escribir JNI compatible con la versión elegida.
2. Cifrado/migración de la base SQLite existente. El nuevo almacén cifrado de archivos no cifra automáticamente esa base.
3. Integración del almacén de memoria de personaje en la UI y pruebas instrumentadas.
4. Motor 3D real, modelos licenciados, rig y lip-sync.
5. Proveedores reales de imagen/vídeo y sus credenciales/consentimiento.
6. Cliente oficial WireGuard Android, VpnService, servidor y pruebas de DNS/kill switch.
7. Ghost completo: bloqueo automático y BiometricPrompt conectado a claves protegidas.
8. Build Gradle, APK y pruebas físicas.

## Validación de esta entrega
Se verificará la estructura del ZIP y la sintaxis de scripts. La compilación Kotlin/Android no se considera validada si no se ejecuta Gradle con JDK y Android SDK instalados.
