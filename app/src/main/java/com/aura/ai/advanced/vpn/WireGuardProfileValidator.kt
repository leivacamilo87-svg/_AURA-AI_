package com.aura.ai.advanced.vpn

/** Validates basic user-supplied WireGuard profile structure; it does NOT create a VPN tunnel. */
object WireGuardProfileValidator {
    private val required = listOf("[Interface]", "[Peer]", "PrivateKey", "PublicKey", "AllowedIPs", "Endpoint")
    fun validate(config: String): List<String> {
        val errors = mutableListOf<String>()
        required.forEach { token -> if (!config.contains(token, ignoreCase = true)) errors += "Falta $token" }
        if (config.length > 64 * 1024) errors += "El perfil supera 64 KiB"
        if (config.contains("<") || config.contains(">")) errors += "El perfil contiene marcadores sin completar"
        return errors
    }
}
