package com.aura.ai.modules.security
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
/** Requests Android's configured screen credential; host Activity must launch the returned Intent. */
class DeviceCredentialGate(context: Context) {
    private val manager = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
    fun isSecure(): Boolean = manager.isKeyguardSecure
    fun createConfirmationIntent(title: String = "Desbloquear AURA", description: String = "Confirma tu identidad para continuar"): Intent? = if (manager.isKeyguardSecure) manager.createConfirmDeviceCredentialIntent(title, description) else null
}
