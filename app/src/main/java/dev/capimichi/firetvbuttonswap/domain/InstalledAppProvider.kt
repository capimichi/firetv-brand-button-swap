package dev.capimichi.firetvbuttonswap.domain

/** Lists the apps that can be launched, sorted by display name. */
fun interface InstalledAppProvider {
    fun launchableApps(): List<AppInfo>
}
