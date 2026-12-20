package dev.capimichi.firetvbuttonswap.domain

/** Storage boundary for button mappings. */
interface MappingRepository {
    fun get(button: BrandButton): ButtonMapping

    fun setEnabled(button: BrandButton, enabled: Boolean)

    fun setTarget(button: BrandButton, targetPackage: String?)
}
