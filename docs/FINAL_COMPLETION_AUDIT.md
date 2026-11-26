# Auditoría de finalización — AURA AI

Fecha de preparación: 2026-11-25  
Paquete: AURA AI Combined Development Bundle

## Resultado honesto

Este paquete reúne una aplicación Android inicial, módulos auxiliares, diagnóstico integrado del dispositivo y herramientas de verificación. **No es todavía la aplicación final con todas las capacidades solicitadas.** No se debe anunciar como completa ni instalar como versión estable sin compilar y probar.

## Funciones que tienen código conectado en esta base

| Función | Estado verificable en el código | Límite conocido |
|---|---|---|
| App Android Compose | Pantalla principal, navegación y ajustes | Build Android no ejecutado en este entorno |
| Chat | Historial y envío de mensajes | Sin LLM local; respuesta local de respaldo es determinista |
| Proveedor remoto | Cliente HTTPS tipo OpenAI y credencial cifrada | Requiere endpoint/modelo/API key del usuario; prompt sale al proveedor |
| Historial | AES-GCM con clave Android Keystore | No sustituye una auditoría completa de seguridad |
| Memoria | SQLite local con guardar/buscar/eliminar | **No cifrada actualmente**; no enviar recuerdos sensibles hasta completar el cifrado |
| Importación | Importa texto elegido por el usuario y lo fragmenta | No entrena el modelo ni navega Internet por sí solo |
| Voz | Android TTS y reconocimiento instalado | Calidad, voces y disponibilidad dependen del motor del teléfono |
| Personajes | Perfiles de estilo y locale | No son agentes independientes; memoria aislada aún no implementada |
| Diagnóstico del dispositivo | Pantalla de ajustes consulta modelo, hardware/SoC cuando Android lo expone, API, ABI, RAM, almacenamiento y funciones declaradas | No certifica cámara, biometría, GPU, MIUI ni rendimiento sostenido |
| Integridad de paquetes | Verificadores SHA-256/firma y extracción segura auxiliares | No existe canal de actualización completo ni despliegue/rollback activo |

## Trabajo que todavía requiere implementación o recursos externos

1. **LLM local real:** Android NDK, código JNI/C++, llama.cpp compilado para `arm64-v8a`, integración de ciclo de vida, gestión de GGUF, cancelación, streaming, límites térmicos y benchmarks. El contrato JNI actual no es un motor.
2. **Memoria privada completa:** migrar SQLite a almacenamiento cifrado (por ejemplo, SQLCipher correctamente integrado o cifrado por registro con migración transaccional), controles de exportación/borrado y pruebas de recuperación. La memoria actual no está cifrada.
3. **Voces diferenciadas:** enumerar voces TTS instaladas, guardar selección por personaje, probar idiomas/calidad, interrupción y STT offline. No se incluye una colección de voces licenciadas.
4. **Personajes autónomos:** identidad persistente, memoria separada, configuración y herramientas por personaje; no afirmar que los perfiles actuales son agentes autónomos.
5. **Living Core 3D:** elegir e integrar renderizador (por ejemplo, SceneView/Filament u otro compatible), modelos 3D licenciados, rig, expresiones, animaciones y lip-sync. El orbe actual es 2D.
6. **Image/Video Studio:** integrar un motor local viable o un proveedor real, credenciales, cola, archivos, límites, costes y consentimiento. Los contratos actuales no generan medios.
7. **AURA Ghost:** bloqueo automático, integración real de BiometricPrompt con una `FragmentActivity`, protección de claves vinculada a autenticación, política de backups y pruebas de recuperación. La confirmación de credencial actual es parcial.
8. **AURA VPN:** integrar el cliente WireGuard Android, `VpnService`, importación de perfiles, consentimiento, DNS/kill switch, manejo de claves y un servidor VPN real. El validador de perfiles no crea un túnel.
9. **AURA Evolution:** entorno de pruebas aislado, revisión de cambios, firma, instalación reversible y rollback; sin ejecutar código arbitrario descargado.
10. **Pruebas de aceptación:** compilación Gradle, pruebas unitarias/instrumentadas, APK firmado, instalación en Redmi M2101K6R, pruebas MIUI 14, batería, memoria, temperatura y regresión.

## Restricciones que no se pueden resolver solo con código fuente

- Un LLM local requiere descargar/seleccionar un archivo de modelo GGUF con licencia adecuada; no se empaqueta ningún modelo en este ZIP.
- Generación de vídeo avanzada y modelos 3D grandes pueden superar la capacidad térmica/RAM del Redmi y requerir servicios externos o hardware distinto.
- Un servicio VPN necesita un servidor y credenciales/llaves legítimas.
- Voces de terceros, modelos 3D y motores multimedia requieren licencias y, en algunos casos, compras o cuentas del usuario.
- Un test remoto en emulador no reproduce exactamente MIUI, sensores, drivers, thermal throttling ni gestión de batería Xiaomi.

## Comprobaciones realizadas al preparar este paquete

- ZIP de origen extraído y contenido inspeccionado.
- Se conectó el diagnóstico de compatibilidad a Ajustes para mostrar una lectura local del dispositivo.
- Se añadió `scripts/project_preflight.sh` para validaciones estructurales offline.
- Los scripts shell se someten a `bash -n`.
- **No se pudo ejecutar Gradle:** este entorno no pudo resolver `services.gradle.org` y no tiene Android SDK configurado.
- **No se ejecutó en un Redmi físico:** no hay ADB conectado ni resultado del dispositivo.

## Criterio de finalización

Una capacidad solo pasa a “terminada y probada” cuando el APK compila, la función real está conectada, se ejecuta en Android y supera pruebas repetibles. Un contrato, interfaz, botón, stub o documento no cuenta como motor funcional.
