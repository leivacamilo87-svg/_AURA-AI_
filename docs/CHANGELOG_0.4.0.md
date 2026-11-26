# AURA AI 0.4.0-dev — cambios

## Cambios implementados
- Memoria persistente de usuario sustituida por almacenamiento cifrado AES-GCM respaldado por Android Keystore.
- Migración de la antigua base SQLite en texto claro: los datos se cifran antes de eliminar el archivo heredado.
- Autenticación bajo demanda conectada a AndroidX BiometricPrompt con biometría fuerte o credencial del dispositivo.
- Consentimiento explícito para uso de LLM remoto, apagado por defecto.
- Importador de modelos GGUF desde el selector de documentos de Android; copia a almacenamiento privado y valida la cabecera/formato.
- Pantalla de Ajustes muestra los modelos importados y permite intentar cargarlos.
- El chat usa el motor local si hay modelo cargado y biblioteca nativa disponible; si no, informa el error y no finge inferencia.
- Fachada `LocalModelRuntime` ejecuta apertura e inferencia en Dispatchers.IO y aplica el perfil conservador inicial.
- Pruebas unitarias para el perfil Redmi y rechazo de archivos no GGUF.

## No incluido / no completado
- No se incluye la biblioteca `libaura_llama.so` ni el código upstream de llama.cpp. La IA local real no funcionará hasta compilar e integrar ese runtime para arm64-v8a.
- No hay renderer humano 3D, generación de imagen/vídeo ni túnel WireGuard operativo.
- No se ha generado APK ni se han ejecutado pruebas instrumentadas en teléfono.

## Verificación
- Preflight estructural: PASS.
- `bash -n` para scripts: PASS.
- Intento de Gradle: bloqueado antes de iniciar Gradle porque el entorno no pudo resolver `services.gradle.org`.
- Compilación, unit tests y pruebas físicas: PENDIENTES.
