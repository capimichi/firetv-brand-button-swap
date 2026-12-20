package dev.capimichi.firetvbuttonswap.domain

/** An installed app the user can pick as replacement. */
data class AppInfo(
    val label: String,
    val packageName: String,
)
