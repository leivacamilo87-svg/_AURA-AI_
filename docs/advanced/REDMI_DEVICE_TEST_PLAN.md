# Pruebas en Redmi Note 10 Pro (Android 13 / MIUI 14)

Este plan se ejecuta DESPUÉS de compilar e instalar el APK. El paquete no puede certificar el teléfono sin ejecutar estas pruebas en el dispositivo real.

## Preparación
1. En el teléfono, activa Opciones de desarrollador > Depuración USB.
2. Conecta el teléfono al equipo que ejecutará `adb` y acepta la huella RSA.
3. Compila desde Codespaces/Linux con `scripts/verify_android_build.sh /ruta/al/proyecto`.
4. Descarga el APK `app/build/outputs/apk/debug/app-debug.apk` y ponlo en el equipo con ADB.
5. Ejecuta `scripts/device_smoke_test.sh /ruta/app-debug.apk com.aura.ai.debug`.

## Lista manual (marcar solo después de probar)
- [ ] Instalación limpia sin error.
- [ ] La app abre y permanece en primer plano durante 2 minutos.
- [ ] Navegación por todas las pantallas disponibles; no hay cierres ni pantallas bloqueadas.
- [ ] Chat local/interfaz responde; si el motor GGUF no está instalado, se muestra claramente que falta el modelo y no se simula una respuesta local.
- [ ] TTS: reproducir, detener y cambiar voz/idioma; registrar qué voces ofrece el motor Android instalado.
- [ ] STT: conceder micrófono, dictar una frase y denegar el permiso para verificar el manejo del rechazo.
- [ ] Biometría: probar huella/PIN del dispositivo y cancelar; nunca registrar credenciales.
- [ ] Memoria: guardar y recuperar un texto de prueba; cerrar y reabrir la app; confirmar persistencia y que el contenido no aparece en logs.
- [ ] Aprendizaje: importar un TXT autorizado; probar archivo demasiado grande, hash incorrecto y archivo fuera del directorio privado (deben rechazarse).
- [ ] Multimedia: sin proveedor configurado debe indicar “no disponible”; no enviar contenido a red por defecto.
- [ ] VPN: solicitar consentimiento Android; no afirmar conexión si no existe túnel/servidor configurado.
- [ ] Evolución: paquete con firma/hash inválido o ZIP con rutas `../` debe rechazarse.
- [ ] Temperatura y consumo: usar la app 10 minutos y observar calentamiento, batería y fluidez; detener pruebas si el teléfono se calienta demasiado.
- [ ] Bloqueo y reinicio: cerrar, reabrir y reiniciar el teléfono; verificar recuperación sin pérdida inesperada.

## Criterios de aceptación
- Cero cierres/ANR durante el recorrido básico.
- Permisos denegados se manejan sin cerrar la app.
- Datos de memoria cifrados y no impresos en logcat.
- Sin conexiones externas inesperadas.
- Medir memoria con `dumpsys meminfo`; anotar valor PSS y temperatura observada. No hay umbral universal: registrar el resultado y compararlo entre versiones.

## Evidencias que guardar
Conservar el directorio generado por `device_smoke_test.sh`, el resultado de `verify_android_build.sh`, modelo/API del teléfono, versión de la app y una lista de pruebas manuales aprobadas/fallidas. No incluir conversaciones privadas, claves, PIN ni archivos personales.
