package dev.capimichi.firetvbuttonswap.domain

/** The user's configuration for a single branded button. */
data class ButtonMapping(
    val button: BrandButton,
    val enabled: Boolean = false,
    val targetPackage: String? = null,
) {
    /** True when this button should be redirected to another app. */
    val isActive: Boolean
        get() = enabled &&
            !targetPackage.isNullOrBlank() &&
            targetPackage != button.sourcePackage
}
