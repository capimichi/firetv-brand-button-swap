package dev.capimichi.firetvbuttonswap.ui

import dev.capimichi.firetvbuttonswap.domain.AppInfo
import dev.capimichi.firetvbuttonswap.domain.BrandButton
import dev.capimichi.firetvbuttonswap.domain.ButtonMapping

/** Passive view contract: rendering only, no decisions. */
interface MainView {
    fun showMappings(mappings: List<ButtonMapping>)

    fun showAppPicker(button: BrandButton, apps: List<AppInfo>)
}
