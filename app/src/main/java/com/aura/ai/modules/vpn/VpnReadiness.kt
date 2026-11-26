package com.aura.ai.modules.vpn
/** No VPN tunnel is claimed until a WireGuard engine and a server are configured. */
data class VpnReadiness(val engineIntegrated: Boolean, val serverConfigured: Boolean, val note: String) {
    val ready: Boolean get() = engineIntegrated && serverConfigured
    companion object { fun current() = VpnReadiness(false, false, "Pendiente: integrar motor WireGuard y configurar servidor y claves.") }
}
