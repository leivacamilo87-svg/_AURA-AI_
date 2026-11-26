# Registro de validación 0.5.0-dev

- `bash -n gradlew install_aura.sh build_apk.sh scripts/*.sh`: PASS.
- `scripts/project_preflight.sh`: PASS estructural.
- `kotlinc` sobre `GgufModel.kt`: PASS (compilación aislada JVM de la validación GGUF).
- JSON de memoria de desarrollo: PASS.
- Android Gradle build: NO EJECUTADO; no hay Gradle instalado ni Android SDK configurado en el entorno actual.
- APK: no generado.
- Dispositivo Redmi Note 10 Pro: no probado.

Un preflight estructural y la compilación aislada de una clase Kotlin no equivalen a compilar ni certificar la aplicación Android completa.
