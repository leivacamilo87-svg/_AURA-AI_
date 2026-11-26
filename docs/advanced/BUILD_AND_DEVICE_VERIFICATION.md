# Verificación de compilación y dispositivo

## Estado real
- Se incorporan scripts repetibles para ejecutar pruebas unitarias, ensamblar APK debug y ejecutar lint.
- Se incorpora un smoke test ADB para instalar, abrir y recoger memoria, batería, propiedades y logcat.
- **No se declara compilación Android aprobada ni prueba Redmi aprobada** hasta ejecutar esos scripts en un entorno con Android SDK/Gradle accesibles y en el teléfono real.

## Integración
1. Integra los fuentes del complemento con `scripts/merge_into_project.sh /ruta/al/proyecto`.
2. Revisa `ci/addon-dependencies.gradle.kts` y copia las dependencias al bloque `dependencies` de `app/build.gradle.kts` si aún no están.
3. Verifica que `app/src/main/AndroidManifest.xml` contenga solo los permisos necesarios. Micrófono requiere `RECORD_AUDIO`; biometría requiere `USE_BIOMETRIC`. No agregues permisos de VPN especiales: Android pide consentimiento mediante `VpnService.prepare()`.
4. Desde la raíz del proyecto, ejecuta `scripts/verify_android_build.sh /ruta/al/proyecto`.
5. Si el APK se genera, transfiérelo a un equipo con ADB y ejecuta `scripts/device_smoke_test.sh /ruta/app-debug.apk com.aura.ai.debug`.
6. Completa `REDMI_DEVICE_TEST_PLAN.md` manualmente.

## Dependencias externas
- Gradle Wrapper del proyecto y JDK 17.
- Android SDK Platform 36 y Build Tools 36.0.0, según la configuración base actual.
- Repositorios Google Maven/Maven Central accesibles para descargar AndroidX.
- ADB en el equipo que se conecte al Redmi.

Un fallo de descarga DNS/HTTP no demuestra un error del código: registra el mensaje y repite en un entorno con red. Un fallo de Kotlin/Gradle sí debe corregirse antes de instalar.

## Auditoría específica Redmi

También se incluye `scripts/redmi_compatibility_audit.sh` y la clase `DeviceCompatibilityProbe.kt`. Consulta `docs/REDMI_COMPATIBILITY_AUDIT.md` para la matriz, interpretación y límites. La auditoría ADB no requiere instalar la app y es de solo lectura, pero sí requiere un ADB accesible al teléfono.
