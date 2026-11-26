# AURA AI v0.6 — Asistente IA Avanzado

[![Build](https://github.com/tu-usuario/aura-ai/actions/workflows/build.yml/badge.svg)](https://github.com/tu-usuario/aura-ai/actions/workflows/build.yml)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)
[![Kotlin](https://img.shields.io/badge/kotlin-2.0.0-orange.svg)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/compose-1.7.0-green.svg)](https://developer.android.com/jetpack/compose)

**AURA AI** es un asistente IA open-source, local-first y multi-proveedor con capacidades equivalentes a ChatGPT/Claude/Gemini.

## ✨ Características Principales

### 🎯 Paridad con IAs Comerciales
| Característica | AURA | ChatGPT | Claude | Gemini |
|---|:---:|:---:|:---:|:---:|
| **Streaming en tiempo real** | ✅ | ✅ | ✅ | ✅ |
| **Multi-proveedor** | ✅ | ❌ | ❌ | ❌ |
| **Memoria semántica (RAG)** | ✅ | ✅ | ✅ | ✅ |
| **Parámetros configurables** | ✅ | ✅ | ✅ | ✅ |
| **Cancelación de respuestas** | ✅ | ✅ | ✅ | ✅ |
| **Multi-conversación** | ✅ | ✅ | ✅ | ✅ |
| **Open Source** | ✅ | ❌ | ❌ | ❌ |
| **Local-first / Privacidad** | ✅ | ❌ | ❌ | ❌ |

### 🧠 Motor Inteligente
- **UniversalStreamingClient** — Auto-detecta OpenAI, Anthropic, Gemini
- **CompletionManager** — Router unificado con fallback a motor local
- **EnhancedAuraEngine** — Combina IA remota + memoria + contexto

### 💾 Memoria Semántica Avanzada
- **RAG local** con embeddings TF-IDF (vector 256-dim)
- **Similitud coseno** para recuperación contextual
- **Memoria por conversación** — Aislada y persistente
- **Importancia configurable** — Prioriza recuerdos relevantes

### 🎨 3 Personalidades
| Persona | Estilo | Ideal para |
|---|---|---|
| **AURA** | Analítica, precisa, empática | General, código, análisis |
| **LUMEN** | Zen, reflexiva, paciente | Filosofía, consejos, calma |
| **NOVA** | Creativa, enérgica, exploradora | Brainstorming, escritura, ideas |

### ⚙️ Control Total
- **Temperature** (0.0-2.0) — Precisión ↔ Creatividad
- **Max Tokens** (256-8192) — Longitud de respuesta
- **Top-P** (0.0-1.0) — Diversidad de vocabulario
- **Streaming ON/OFF** — Tiempo real vs respuesta completa

---

## 🚀 Inicio Rápido

### Prerrequisitos
- Android Studio Koala+ / IntelliJ IDEA
- JDK 17+
- Android SDK API 36
- Dispositivo Android 8.0+ (API 26+)

### Compilar Localmente

```bash
# Clonar
git clone https://github.com/tu-usuario/aura-ai.git
cd aura-ai

# Hacer ejecutable el script de build
chmod +x build_aura.sh

# Build debug (APK)
./build_aura.sh debug

# Build release (AAB para Play Store)
./build_aura.sh release
```

### Build Automatizado (GitHub Actions)
1. Fork este repo
2. Push a `main` o crea tag `v0.6.0`
3. Actions compila APK/AAB automáticamente
4. Descarga desde **Actions → Artifacts** o **Releases**

---

## 📱 Configuración en la App

### 1. Proveedor LLM
```
Ajustes → Modelo Remoto
├── Endpoint: https://api.openai.com/v1 (o Anthropic/Gemini)
├── API Key: [cifrada con Android Keystore]
├── Modelo: gpt-4o / claude-3-5-sonnet / gemini-pro
└── Consentimiento: [ON/OFF] — Requerido para envío remoto
```

### 2. Parámetros Avanzados
```
Ajustes → Parámetros Avanzados
├── Temperature: 0.7  (slider 0.0-2.0)
├── Max Tokens: 2048  (slider 256-8192)
├── Top-P: 1.0        (slider 0.0-1.0)
└── Streaming: [ON]
```

### 3. Personalidad
```
Chat → Avatar (arriba a la derecha)
├── 🌟 AURA — Analítica
├── 🌙 LUMEN — Zen
└── ⚡ NOVA — Creativa
```

### 4. Conversaciones
```
Menú (☰) → Conversaciones
├── Nueva conversación (+)
├── Lista con preview
├── Eliminar (swipe)
└── Memoria aislada por chat
```

---

## 🏗️ Arquitectura

```
app/src/main/java/com/aura/ai/
├── core/
│   ├── AuraEngine.kt           # Motor local básico (fallback)
│   └── EnhancedAuraEngine.kt   # Motor unificado v0.6
├── modules/
│   ├── intelligence/
│   │   ├── UniversalStreamingClient.kt  # Cliente SSE multi-API
│   │   ├── CompletionManager.kt         # Router + fallback
│   │   ├── ConversationStore.kt         # Multi-chat persistence
│   │   └── ModelSettings.kt             # Config + AdvancedParams
│   ├── memory/
│   │   ├── MemoryRepository.kt          # Historial cifrado
│   │   └── SemanticMemoryStore.kt       # RAG TF-IDF + coseno
│   ├── characters/
│   │   └── CharacterProfiles.kt         # 3 personalidades
│   ├── voice/
│   │   ├── SpeechInput.kt               # STT Android
│   │   └── SpeechOutput.kt              # TTS Android
│   └── security/
│       ├── SecretStore.kt               # Android Keystore
│       └── DeviceCredentialGate.kt      # BiometricPrompt
├── ui/
│   ├── EnhancedChatScreen.kt      # Streaming UI + Stop button
│   ├── AdvancedSettingsPanel.kt   # Sliders interactivos
│   └── MainActivity.kt            # Entry point
└── data/
    ├── ChatMessage.kt
    └── ChatStore.kt
```

### Flujo de Datos
```mermaid
graph LR
    A[Usuario] --> B[EnhancedAuraEngine]
    B --> C[SemanticMemoryStore.recall]
    C --> D[Contexto: Top 3 memorias]
    D --> E[CompletionManager]
    E --> F[UniversalStreamingClient]
    F --> G{Proveedor}
    G -->|OpenAI| H[/chat/completions SSE]
    G -->|Anthropic| I[/messages SSE]
    G -->|Gemini| J[:streamGenerateContent SSE]
    H & I & J --> K[Flow<StreamEvent>]
    K --> L[EnhancedChatScreen]
    L --> M[Streaming visual token-by-token]
    M --> N[SemanticMemoryStore.remember]
    N --> O[ConversationStore.append]
```

---

## 🔐 Privacidad y Seguridad

- **API Key**: Cifrada con **Android Keystore** (hardware-backed)
- **Historial**: AES-GCM + Keystore, migración segura v0.5+
- **Consentimiento**: Explícito, **OFF por defecto**
- **Datos locales**: Nunca salen del dispositivo sin consentimiento
- **Open Source**: Auditable, sin telemetría oculta

---

## 🧪 Testing

```bash
# Unit tests
./gradlew testDebugUnitTest

# Instrumented tests (requiere dispositivo/emulador)
./gradlew connectedAndroidTest

# Lint
./gradlew lintDebug
```

---

## 📦 Release

### Debug APK (desarrollo)
```bash
./build_aura.sh debug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

### Release AAB (Google Play)
```bash
./build_aura.sh release
# Output: app/build/outputs/bundle/release/app-release.aab
```

### Firmar Release
```bash
# Generar keystore (una vez)
keytool -genkey -v -keystore aura-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias aura

# Configurar signing en local.properties
echo "storeFile=../aura-release.jks" >> local.properties
echo "storePassword=****" >> local.properties
echo "keyAlias=aura" >> local.properties
echo "keyPassword=****" >> local.properties
```

---

## 🗺️ Roadmap

### v0.7 — UX Pulido
- [ ] Renderizado Markdown + syntax highlighting
- [ ] Export/Import conversaciones (JSON)
- [ ] Búsqueda full-text en historial
- [ ] Temas claro/oscuro/sistema

### v0.8 — Capacidades Avanzadas
- [ ] Image generation (DALL-E 3, Stable Diffusion)
- [ ] Voice mejorado (Whisper STT, voces naturales TTS)
- [ ] Function calling / Agentes autónomos
- [ ] RAG con embeddings reales (OpenAI/Cohere)

### v1.0 — Producción
- [ ] Multi-modal (imagen, audio, video input)
- [ ] Fine-tuning local LoRA
- [ ] Living Core 3D animado (WebGL/Compose Canvas)
- [ ] Sincronización cloud opcional (E2E encrypted)
- [ ] Plugin system para extensiones

---

## 🤝 Contribuir

1. Fork → Feature branch → PR
2. `ktlint` + `detekt` pasan
3. Tests añadidos para nuevas features
4. Documentación actualizada

---

## 📄 Licencia

Apache 2.0 — Ver [LICENSE](LICENSE)

---

## 🙏 Agradecimientos

- JetBrains — Kotlin & Compose
- Google — Android SDK & Jetpack
- OpenAI / Anthropic / Google — APIs de referencia
- Comunidad open-source — Inspiración y código

---

**Hecho con ❤️ para la comunidad open-source**

> "La mejor IA es la que tú controlas"
