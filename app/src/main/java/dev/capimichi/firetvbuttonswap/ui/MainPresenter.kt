package dev.capimichi.firetvbuttonswap.ui

import dev.capimichi.firetvbuttonswap.domain.BrandButton
import dev.capimichi.firetvbuttonswap.domain.InstalledAppProvider
import dev.capimichi.firetvbuttonswap.domain.MappingRepository

/** Presentation logic for the configuration screen. */
class MainPresenter(
    private val repository: MappingRepository,
    private val installedApps: InstalledAppProvider,
    private val view: MainView,
) {

    fun onStart() {
        view.showMappings(BrandButton.entries.map(repository::get))
    }

    fun onEnabledChanged(button: BrandButton, enabled: Boolean) {
        repository.setEnabled(button, enabled)
    }

    fun onChooseApp(button: BrandButton) {
        view.showAppPicker(button, installedApps.launchableApps())
    }

    fun onAppSelected(button: BrandButton, packageName: String?) {
        repository.setTarget(button, packageName)
        onStart()
    }
}
