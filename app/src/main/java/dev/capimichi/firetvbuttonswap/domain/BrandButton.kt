package dev.capimichi.firetvbuttonswap.domain

/**
 * The four branded buttons found on current Fire TV remotes.
 *
 * The launcher cannot be intercepted, so we identify a button by the stock app
 * it launches: when [sourcePackage] comes to the foreground, the corresponding
 * button was pressed.
 */
enum class BrandButton(
    val key: String,
    val label: String,
    val sourcePackage: String,
) {
    NETFLIX("netflix", "Netflix", "com.netflix.ninja"),
    PRIME_VIDEO("prime", "Prime Video", "com.amazon.firebat"),
    DISNEY_PLUS("disney", "Disney+", "com.disney.disneyplus"),
    AMAZON_MUSIC("music", "Amazon Music", "com.amazon.bueller.music");

    companion object {
        val SOURCE_PACKAGES: Set<String> = entries.map { it.sourcePackage }.toSet()

        fun fromPackage(packageName: String): BrandButton? =
            entries.firstOrNull { it.sourcePackage == packageName }
    }
}
