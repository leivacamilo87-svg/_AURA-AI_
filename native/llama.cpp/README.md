# Espacio para runtime llama.cpp

No se incluye el código upstream. Descarga una versión oficial fijada, revisa su licencia e implementa los métodos JNI declarados en `LocalInferenceBridge.kt`. Compila con NDK para ABI arm64-v8a y empaqueta `libaura_llama.so`. Hasta entonces la inferencia local no está disponible; la app no debe fingir respuestas generadas por el modelo.
