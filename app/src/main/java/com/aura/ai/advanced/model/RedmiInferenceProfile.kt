package com.aura.ai.advanced.model

/** Conservative starting limits for a 6 GB Android phone; tune only after device benchmarks. */
data class InferenceProfile(
    val threads: Int,
    val contextTokens: Int,
    val maxOutputTokens: Int,
    val recommendedModelParameterBillions: Double,
    val note: String
)

object RedmiInferenceProfile {
    fun conservative(availableProcessors: Int = Runtime.getRuntime().availableProcessors()): InferenceProfile {
        val threads = availableProcessors.coerceIn(2, 4)
        return InferenceProfile(
            threads = threads,
            contextTokens = 1024,
            maxOutputTokens = 256,
            recommendedModelParameterBillions = 2.0,
            note = "Punto de partida conservador, no benchmark. Cierra otras apps y vigila temperatura/RAM."
        )
    }
}
