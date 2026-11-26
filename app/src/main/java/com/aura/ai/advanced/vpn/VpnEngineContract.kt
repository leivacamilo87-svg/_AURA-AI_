package com.aura.ai.advanced.vpn

/** Adapter boundary for the official WireGuard Android tunnel backend. No tunnel is created here. */
interface VpnEngine {
    fun isBackendInstalled(): Boolean
    suspend fun connect(validatedConfig: String): Result<Unit>
    suspend fun disconnect(): Result<Unit>
    fun currentState(): VpnConnectionState
}

enum class VpnConnectionState { UNAVAILABLE, DISCONNECTED, CONNECTING, CONNECTED, DISCONNECTING, ERROR }
