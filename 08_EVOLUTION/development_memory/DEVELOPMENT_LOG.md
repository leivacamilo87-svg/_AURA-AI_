# AURA AI — Registro de desarrollo

## 2026-11-25 — ampliación 0.3.0-dev
- Se inspeccionó el ZIP fuente combinado y sus informes de estado.
- Se añadió memoria cifrada separada por personaje reutilizando AES-GCM + Android Keystore.
- Se añadió importación de GGUF elegido por el usuario a almacenamiento privado y validación de cabecera/hash.
- Se añadió perfil conservador inicial de inferencia para móvil; no es benchmark del Redmi.
- Se añadieron contratos explícitos para activos glTF y motor WireGuard, sin fingir renderizado/túnel.
- No se ejecutó Gradle ni se generó APK: el entorno de trabajo no tiene SDK Android comprobado.

## 2026-11-25 — Development pass 0.4.0-dev

- Replaced plaintext SQLite memory implementation with encrypted JSON records stored via AES-GCM/Android Keystore.
- Added one-time migration from the previous `aura_memory.db`; legacy DB is removed only after encrypted persistence succeeds.
- Connected Settings identity check to AndroidX BiometricPrompt (strong biometric or device credential).
- Added explicit remote-provider consent, off by default; configured endpoints no longer receive chat text unless consent is enabled.
- Added `LocalModelRuntime` facade for GGUF validation, native library availability, conservative thread/context settings and background inference calls.
- Added local runtime policy tests.
- Build attempt: blocked before Gradle configuration because `services.gradle.org` could not resolve in this environment; no APK or passing test claim.


## 2026-11-25 — Development pass 0.5.0-dev
- Protected legacy memory migration against silent data loss.
- Fail-closed handling for unreadable encrypted memory.
- Enforced the 300-entry in-memory cap.
- Checked encrypted secret persistence results.
- Added GGUF import size/free-space guards.
- Added GGUF validator unit tests.
- Android build and device verification remain pending due missing Gradle/Android SDK in this environment.
