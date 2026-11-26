# Auditoría de compatibilidad — Redmi Note 10 Pro 4G

## Perfil objetivo conocido

- Modelo objetivo declarado: Redmi Note 10 Pro 4G (familia M2101K6R).
- SoC: Qualcomm Snapdragon 732G.
- Memoria del equipo: 6 GB físicos + expansión virtual configurada por el usuario. Android no debe tratar la expansión virtual como RAM física garantizada.
- Sistema indicado: Android 13 / MIUI 14 (API 33).
- ABI esperada para librerías nativas modernas: `arm64-v8a`. El script comprueba lo que informa el teléfono; no presupone que el modelo instalado de ROM exponga exactamente el mismo conjunto.

Este perfil procede de los datos del dispositivo facilitados durante el proyecto. Las variantes regionales, ROM y actualizaciones pueden cambiar propiedades observadas. El código consulta el teléfono y no fuerza valores de la ficha técnica.

## Qué se incorpora

1. `scripts/redmi_compatibility_audit.sh`: auditoría de solo lectura por ADB. Recoge fabricante, modelo, codename, Android/API, ABI, RAM, espacio disponible, lista de features y snapshot térmico cuando el sistema lo expone.
2. `app/src/main/java/com/aura/ai/advanced/compatibility/DeviceCompatibilityProbe.kt`: API Android para que AURA pueda consultar en ejecución fabricante/modelo, API, ABIs, RAM, espacio libre y capacidades declaradas por PackageManager. No recopila IMEI, número de serie, ubicación ni identificadores de cuenta y no transmite datos.
3. `docs/REDMI_DEVICE_TEST_PLAN.md`: lista de comprobaciones funcionales en el teléfono.

## Ejecutar la auditoría ADB

Desde un ordenador con Android platform-tools y el teléfono autorizado:

```bash
bash scripts/redmi_compatibility_audit.sh
```

Se crea una carpeta `aura-redmi-compatibility-*` con `REPORT.txt` y evidencias de solo lectura. No cambia ajustes, no instala APK y no modifica el teléfono.

Si solo se dispone del teléfono y Codespaces, ADB USB normalmente no atraviesa el navegador/Codespaces. En ese caso se puede generar el APK en Codespaces y probarlo manualmente en el Redmi; la auditoría ADB queda pendiente hasta disponer de ADB local o ADB inalámbrico configurado.

## Matriz de compatibilidad objetivo

| Área | Objetivo | Cómo se comprueba | Estado actual |
|---|---|---|---|
| Android | API 33 o superior | `getprop` / `Build.VERSION.SDK_INT` | No medido en esta ejecución |
| CPU/ABI | Snapdragon 732G; `arm64-v8a` | `getprop ro.product.cpu.abilist` | Esperado; falta lectura del teléfono |
| RAM | 6 GB físicos nominales | `/proc/meminfo`, `ActivityManager` | No medido en esta ejecución |
| Almacenamiento | espacio libre suficiente para APK/modelos | `df /data`, `StatFs` | No medido en esta ejecución |
| Cámara/micrófono | según hardware y permisos | `PackageManager` + pruebas reales | Detección añadida; flujo pendiente |
| Biometría | AndroidX Biometric + hardware inscrito | `BiometricManager`/prueba manual | API de sondeo añadida; hardware no certificado |
| Temperatura | observar estado térmico y throttling | `dumpsys thermalservice` + prueba prolongada | Snapshot opcional; no benchmark |
| GPU/NPU | aceleración disponible para motor elegido | benchmark del motor real | Pendiente; no inferida por el modelo de SoC |
| MIUI 14 | restricciones de batería/segundo plano | pruebas reales con app instalada | Pendiente |

## Interpretación correcta

- `PASS` solo significa que una propiedad observada coincide con una condición simple del perfil; no certifica la app completa.
- `WARN` requiere revisión, no significa necesariamente incompatibilidad.
- La RAM disponible fluctúa y la expansión virtual no equivale a RAM física de alto rendimiento.
- Un emulador Android genérico sirve para pruebas de API, pero no reproduce MIUI, sensores, drivers, gestión térmica ni políticas de batería Xiaomi.
- Firebase Test Lab u otros laboratorios remotos solo sirven si ofrecen un dispositivo físico adecuado; no se afirma que tengan este modelo exacto disponible.
- La compatibilidad final requiere compilar, instalar y ejecutar las funciones en el Redmi real.

## Ajustes de rendimiento recomendados como punto de partida

- Mantener inferencia local desactivada hasta comprobar memoria disponible.
- Empezar con GGUF 2B/3B cuantizado, contexto de 2048 y concurrencia baja; medir antes de aumentar.
- No mantener simultáneamente modelos de voz, lenguaje y generación visual grandes en RAM.
- Usar WorkManager para tareas diferibles y respetar restricciones de batería/red.
- Probar sesiones prolongadas y detener/reducir carga cuando Android reporte presión térmica.
