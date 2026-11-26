package com.aura.ai.advanced.avatar

import java.io.File

/** Validated asset contract for a future glTF renderer; does not render a 3D avatar. */
data class AvatarAsset(val file: File, val format: String, val licenseReference: String) {
    fun validate(): Boolean = file.isFile && file.length() > 0 &&
        format.lowercase() in setOf("glb", "gltf") && licenseReference.isNotBlank()
}
