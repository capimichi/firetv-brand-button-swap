package dev.capimichi.firetvbuttonswap.domain

/** Launches an app by package name. */
fun interface AppLauncher {
    /** @return true when the app was started successfully. */
    fun launch(packageName: String): Boolean
}

/** Reclaims the memory of an app that is now in the background. */
fun interface ProcessKiller {
    fun killBackground(packageName: String)
}

/** Injectable time source, so debouncing can be tested deterministically. */
fun interface Clock {
    fun nowMillis(): Long
}

/**
 * Core use case: given the package that just came to the foreground, decide
 * whether it belongs to a branded button that must be replaced, then launch
 * the replacement and reclaim the source app.
 *
 * Android-free on purpose: it is unit-tested with fakes.
 */
class SwapEngine(
    private val repository: MappingRepository,
    private val launcher: AppLauncher,
    private val killer: ProcessKiller,
    private val clock: Clock = Clock { System.currentTimeMillis() },
    private val debounceMillis: Long = DEFAULT_DEBOUNCE_MS,
) {

    private val lastHandledAt = HashMap<String, Long>()

    fun onForegroundPackage(packageName: String) {
        val button = BrandButton.fromPackage(packageName) ?: return
        val mapping = repository.get(button)
        if (!mapping.isActive) return

        val target = mapping.targetPackage ?: return
        val now = clock.nowMillis()
        val last = lastHandledAt[packageName]
        if (last != null && now - last < debounceMillis) return
        lastHandledAt[packageName] = now

        if (launcher.launch(target)) {
            killer.killBackground(packageName)
        }
    }

    companion object {
        const val DEFAULT_DEBOUNCE_MS = 3_000L
    }
}
