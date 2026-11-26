# Dependencias e integración del Add-on 2

Este documento se aplica a `AURA_AI_Project_Complete_v2.zip` (base Kotlin/Compose, minSdk 26, Java 17, Kotlin 2.2.x, Gradle Wrapper 8.13). Antes de editar Gradle, conserva las versiones que ya tenga el proyecto y evita declarar dependencias duplicadas.

## Dependencias Android

Añadir al bloque `dependencies` de `app/build.gradle.kts` solo si no existen:

```kotlin
implementation("androidx.biometric:biometric:1.1.0")
implementation("androidx.work:work-runtime-ktx:2.10.1")
testImplementation("junit:junit:4.13.2")
```

`androidx.biometric` usa `FragmentActivity` para `BiometricPrompt`; la Activity que lo invoque debe ser compatible. WorkManager programa la importación local. No se necesita permiso de Internet para `LearningScheduler`.

## Permisos y manifiesto

- `USE_BIOMETRIC`: para autenticación biométrica.
- `RECORD_AUDIO`: solicitar también en tiempo de ejecución antes de reconocer voz.
- `INTERNET`: solo si la persona habilita proveedores remotos o descargas explícitas.
- No declares `BIND_VPN_SERVICE` en la app como sustituto de un servicio VPN. Un `VpnService` real debe declararse con `android.permission.BIND_VPN_SERVICE` como protección del servicio, implementarse y mostrar notificación foreground según Android.

Revisa `docs/ANDROID_MANIFEST_SNIPPET.xml`. No agregues permisos que no utilices.

## Integrar fuentes

Desde la carpeta del addon:

```bash
bash scripts/merge_into_project.sh /ruta/al/proyecto/aura_ai_bundle
```

El script revisa colisiones antes de copiar. Si ya existe un archivo con el mismo nombre, se detiene sin sobrescribir. Para reemplazar deliberadamente, revisa primero las diferencias y usa `--backup-and-replace`; se conserva copia de los archivos reemplazados.

Después, ejecuta desde el proyecto base:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

Si falla, conserva el primer error completo y corrige antes de instalar.

## Memoria cifrada y aprendizaje

`EncryptedKnowledgeStore` guarda texto en `filesDir/aura/knowledge` cifrado con AES-256-GCM y una clave no exportable de Android Keystore. El ID se autentica como AAD para impedir intercambiar archivos cifrados entre registros. El Worker acepta solo archivos UTF-8 de hasta 2 MiB dentro de `filesDir`, con hash SHA-256 coincidente y autorización explícita. La app debe copiar la importación al almacenamiento privado, calcular su hash y luego llamar `LearningScheduler.enqueue(...)`. No se rastrea Internet ni se ejecutan documentos como código.

## Voces por personaje

`CharacterVoiceRegistry` asigna un `VoiceProfile` distinto a cada ID de personaje en memoria; la app debe guardar/restaurar `snapshot()` en su repositorio de personajes para persistirlo. `AndroidSpeechController.installedVoices()` permite mostrar nombres de voces españolas instaladas. Guarda el `engineVoiceName` elegido en el perfil. Si esa voz desaparece o no coincide con el idioma, `speak` devuelve `false`; no se inventa una voz. TTS y reconocimiento dependen del motor/idiomas disponibles en Android y pueden variar por fabricante.

## IA local llama.cpp

`LocalInferenceBridge` es un contrato JNI, no contiene `libaura_llama.so`. Para activarlo hay que fijar una versión concreta de llama.cpp, obtener su código upstream y licencia, compilar con Android NDK/CMake para `arm64-v8a`, implementar las tres funciones JNI declaradas y distribuir un modelo GGUF con licencia compatible. En el Redmi Note 10 Pro empieza con un modelo pequeño cuantizado y contexto corto; mide memoria, temperatura y velocidad antes de subirlos. No se incluye modelo porque su tamaño/licencia y compatibilidad deben elegirse por separado.

## Avatar 3D y lip-sync

`AvatarMotionMapper` traduce estados y nivel de audio normalizado (0..1) a cues de expresión y apertura de boca. Hace falta un renderer 3D real, un rig que incluya blendshapes/visemas y assets glTF/GLB licenciados. La apariencia y los cues no constituyen por sí mismos un avatar renderizado.

## Imagen y vídeo

`MediaProviderRouter` bloquea IDs `remote:` salvo que la llamada pase `allowRemote=true`. Implementa `MediaGenerationProvider` con un motor local o proveedor concreto, valida MIME/archivo y solicita consentimiento antes de enviar prompts o imágenes. No se incluyen modelos de difusión, pesos de vídeo ni claves de API.

## WireGuard

`VpnConsentPolicy.permissionRequest(context)` obtiene el Intent de consentimiento Android; no crea un túnel. Para un túnel real integra el backend oficial WireGuard Android (biblioteca `com.wireguard.android:tunnel`, versión compatible fijada por el proyecto), implementa servicio y ciclo de vida, importa perfiles con protección de claves y usa un servidor WireGuard real. El usuario debe aceptar el diálogo del sistema. DNS, kill switch y reconexión necesitan pruebas específicas; no se simulan aquí.

## Evolución segura

`SignedUpdateVerifier` valida SHA-256 y firma `SHA256withECDSA` usando una clave pública X.509 fijada en la app. La clave privada de firma debe permanecer fuera del APK y del repositorio. `SafeArchivePolicy` solo extrae datos en un directorio de staging vacío, con límites de cantidad/tamaño y rechaza APK/DEX/JAR/SO. No uses un hash descargado junto al archivo como única prueba de confianza. Actualizar APK requiere el flujo de instalación de Android y confirmación del usuario; no ejecutes código arbitrario ni actualices silenciosamente.

## Pruebas y limitaciones

Los tests unitarios incluidos cubren lógica pura; los módulos que usan Android requieren compilación Android. Este addon no se ha compilado en el Codespace del usuario ni probado en el Redmi. La compilación y las pruebas reales deben ejecutarse allí antes de considerar una función terminada.
