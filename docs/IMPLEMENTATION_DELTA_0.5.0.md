# AURA AI 0.5.0-dev — cambios de robustez

## Implementado en código
- La migración de la memoria heredada falla de forma cerrada: si la lectura falla, conserva la base original y no escribe una memoria vacía.
- Si existe memoria cifrada pero no puede descifrarse, la app no la sobrescribe como si fuera nueva.
- Se limita la colección en memoria a 300 entradas, coherente con el límite persistido.
- `SecretStore` comprueba el resultado de `SharedPreferences.commit()` y comunica errores de persistencia.
- Importación GGUF con copia en bloques, tope de 3 GiB y reserva mínima de 512 MiB libres para reducir el riesgo de agotar el almacenamiento.
- Pruebas unitarias adicionales para cabecera GGUF, modelo inexistente y límites de contexto.

## Validación realizada en este entorno
- Compilación aislada de `GgufModel.kt` con Kotlin/JVM: correcta.
- Los scripts shell se validan con `bash -n`.
- Preflight estructural del proyecto: se ejecuta por separado y no equivale a compilar Android.

## Pendiente
- Gradle/Android SDK no están instalados en este entorno; no se pudo ejecutar `testDebugUnitTest` ni `assembleDebug`.
- Las pruebas Android de Keystore y migración deben ejecutarse en dispositivo/emulador.
- llama.cpp requiere compilar e incluir `libaura_llama.so` para `arm64-v8a`; todavía no se incluye.
- WireGuard, avatar humano 3D, imagen y vídeo no están integrados como motores operativos.
