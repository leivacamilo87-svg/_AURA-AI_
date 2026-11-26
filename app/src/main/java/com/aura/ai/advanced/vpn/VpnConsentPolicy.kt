package com.aura.ai.advanced.vpn

import android.content.Intent
import android.net.VpnService
import android.content.Context

/** Android consent gate only. A real WireGuard backend and server configuration are still required. */
object VpnConsentPolicy {
    fun permissionRequest(context: Context): Intent? = VpnService.prepare(context)
    fun isPermissionGranted(context: Context): Boolean = VpnService.prepare(context) == null
}
