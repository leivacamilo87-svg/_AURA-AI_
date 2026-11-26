# Estado técnico del Add-on 2 — revisión ampliada

Leyenda: **Implementado en este paquete** = código fuente incluido; **requiere integración** = conectar desde la app base; **externo** = necesita motor, assets, modelo, servidor o credenciales que no se pueden fabricar dentro de este ZIP.

| Área | Implementado en este paquete | Pendiente real / dependencias |
|---|---|---|
| IA local GGUF | Validador GGUF, SHA-256 y puente JNI con comprobación de biblioteca | Compilar `llama.cpp` para `arm64-v8a` con NDK/CMake, escribir/validar el JNI nativo, incluir modelo GGUF compatible y medir RAM/temperatura en el Redmi. No se incluye motor ni modelo. |
| Voz | Android TTS y SpeechRecognizer, perfiles por personaje, selección opcional de voz instalada del motor | Solicitar `RECORD_AUDIO`, conectar callbacks de reconocimiento a la UI y probar voces instaladas. El timbre depende del motor TTS del teléfono; no hay clonación de voz. |
| Living Core | Estados, orbe/persona 3D, estilos realista/anime, cues de expresión y amplitud de boca | Renderer real (Filament/SceneView), modelos glTF/GLB riggeados, animaciones y lip-sync audiovisual. Los cues no dibujan un avatar. |
| Memoria privada | Almacén de texto AES-256-GCM con clave Android Keystore, AAD por ID y archivos privados | Integrar con la memoria/chat existentes, definir retención/exportación y probar recuperación/rotación de claves. Perder/borrar datos de app o invalidar la clave puede hacer ilegibles los registros. |
| Aprendizaje | Worker real que valida autorización, ruta privada, tamaño y SHA-256; guarda texto cifrado; scheduler sin red | La app debe copiar primero el archivo importado a `filesDir`, calcular SHA-256 y pedir autorización explícita. Solo importa texto UTF-8; no hace crawling ni entrenamiento de pesos. |
| Estudio multimedia | Router de proveedores con bloqueo de remoto por defecto y validador de salida | Implementar proveedor local/remoto concreto. Imágenes/vídeos IA requieren modelos, GPU/servidor o API; credenciales y envío remoto requieren consentimiento. |
| AURA Ghost | Adaptador BiometricPrompt y almacenamiento cifrado con Keystore | Integrar bloqueo UI, PIN y políticas de sesión en la app. No promete invisibilidad ni protección contra un dispositivo comprometido. |
| VPN | Validador de configuración y puerta de consentimiento Android `VpnService.prepare()` | Integrar backend WireGuard Android, servicio foreground, ciclo de vida, DNS/kill switch y servidor/endpoint/claves. Sin servidor no hay VPN operativa. |
| Evolution | SHA-256, verificación ECDSA de firma con clave pública fijada, extracción de datos ZIP con límites y rechazo de APK/DEX/JAR/SO | Configurar clave pública de publicación, pipeline de releases y rollback. Instalación de APK requiere flujo Android `PackageInstaller` y confirmación del usuario; no se instala código silenciosamente. |
| Pruebas | Tests unitarios de políticas, perfiles y cues | Ejecutar con Gradle en el proyecto base y añadir pruebas instrumentadas en el teléfono. Este paquete no se ha compilado contra el Codespace del usuario. |

## Criterio de finalización

No marcar una función como terminada solo porque exista una interfaz. Debe estar conectada a la app, ejecutarse en el dispositivo objetivo, pasar pruebas y tener dependencias/licencias documentadas. Este paquete es una ampliación de código fuente, no una APK lista para instalar.

## Verificación de entrega
- [x] Script de build: ejecuta `testDebugUnitTest`, `assembleDebug` y `lintDebug`, guarda informe y hash del APK.
- [x] Script ADB: instalación, lanzamiento, captura de propiedades, memoria, batería y logcat.
- [x] Plan manual específico para Redmi Note 10 Pro / Android 13.
- [ ] Build Android real aprobado: pendiente de ejecutar en Codespaces con red, JDK y Android SDK disponibles.
- [ ] Prueba física Redmi aprobada: pendiente de ejecutar en el teléfono del usuario.

## Compatibilidad Redmi (añadido en v4)

- [x] Script ADB de lectura de propiedades, ABI, RAM, almacenamiento, features y snapshot térmico opcional.
- [x] Sondeo Android en ejecución para capacidades generales del dispositivo, sin transmisión de datos.
- [x] Matriz de compatibilidad objetivo para Redmi Note 10 Pro 4G / Snapdragon 732G / Android 13.
- [ ] Auditoría ejecutada contra el Redmi físico: pendiente de acceso ADB.
- [ ] Pruebas funcionales MIUI 14, sensores, biometría, temperatura y rendimiento: pendientes en el dispositivo real.
