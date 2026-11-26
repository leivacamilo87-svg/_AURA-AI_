# Hoja de ruta técnica AURA AI

## Ya conectado en esta base 0.2.0
- Chat local de respaldo, historial cifrado, perfiles AURA/LUMEN/NOVA.
- Memoria SQLite e importación de archivos de texto.
- TTS Android y dictado STT mediante servicio de reconocimiento instalado.
- Cliente de chat remoto HTTPS tipo OpenAI, con endpoint/modelo configurables y API key cifrada en Android Keystore.
- Confirmación de identidad con credencial de bloqueo Android.

## Pendiente para completar
1. **IA local:** NDK, JNI, llama.cpp, selección/importación de GGUF, descarga segura, límites de contexto/hilos y pruebas térmicas/RAM.
2. **Memoria segura y semántica:** cifrado de SQLite, embeddings locales, índice vectorial, memoria por personaje y controles de retención/exportación.
3. **Voz:** selección real de voces instaladas por personaje, interrupción de TTS, escucha continua opcional y STT offline cuando exista motor compatible.
4. **Living Core 3D:** renderizador, modelos humanos realistas/anime con licencias, rig, animaciones, expresiones, lip-sync y niveles de calidad adaptativos.
5. **Studio:** motor o proveedor de imágenes/vídeo elegido, gestión de archivos, colas, límites, credenciales y costes.
6. **Ghost:** biometría con AndroidX Biometric/Keystore, bloqueo automático, cifrado integral, protección de backups y auditoría de permisos.
7. **VPN:** integrar WireGuard Android, preparar importación de configuración, consentimiento del usuario, servicio VPN, kill switch/DNS y servidor propio o alquilado.
8. **Evolution:** sandbox sin acceso arbitrario a secretos, análisis, pruebas, firma, actualización reversible y rollback. Nunca ejecutar código arbitrario descargado.
9. **Calidad:** pruebas unitarias/instrumentadas, accesibilidad, consumo de batería, rendimiento, privacidad y validación física en Redmi Note 10 Pro.

## Restricciones técnicas
- El Redmi Note 10 Pro tiene recursos limitados para LLM y generación multimedia. Modelos pequeños cuantizados pueden requerir pruebas y no se garantiza una velocidad concreta.
- La generación avanzada de vídeo y algunos modelos 3D/IA probablemente necesitarán un proveedor externo o hardware más potente.
- Las llamadas remotas envían el prompt al endpoint configurado. No configurar un endpoint implica que el chat se mantiene en modo local básico, no que exista un LLM local.
- VPN necesita un servidor con salida a Internet; la app por sí sola no proporciona servidores ni anonimato absoluto.
