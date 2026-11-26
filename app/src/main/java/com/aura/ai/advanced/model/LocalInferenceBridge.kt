package com.aura.ai.advanced.model

/**
 * JNI contract for a separately built llama.cpp Android library.
 * Loading this class does not provide inference by itself. The native library
 * `aura_llama` must be built with the Android NDK and linked to llama.cpp.
 */
class LocalInferenceBridge {
    private var handle: Long = 0

    fun isNativeRuntimeAvailable(): Boolean = runCatching { System.loadLibrary("aura_llama") }.isSuccess

    fun open(modelPath: String, threads: Int, contextLength: Int): Boolean {
        require(threads in 1..8)
        require(contextLength in 256..131072)
        check(isNativeRuntimeAvailable()) { "Falta la biblioteca nativa llama.cpp (libaura_llama.so)" }
        handle = nativeCreate(modelPath, threads, contextLength)
        return handle != 0L
    }

    fun generate(prompt: String, maxTokens: Int = 256): String {
        check(handle != 0L) { "Primero debes abrir un modelo GGUF" }
        require(maxTokens in 1..2048)
        return nativeGenerate(handle, prompt, maxTokens)
    }

    fun close() {
        if (handle != 0L) nativeDestroy(handle)
        handle = 0
    }

    private external fun nativeCreate(path: String, threads: Int, contextLength: Int): Long
    private external fun nativeGenerate(handle: Long, prompt: String, maxTokens: Int): String
    private external fun nativeDestroy(handle: Long)
}
