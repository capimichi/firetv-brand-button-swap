package dev.capimichi.firetvbuttonswap.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import dev.capimichi.firetvbuttonswap.data.PrefsMappingRepository
import dev.capimichi.firetvbuttonswap.domain.SwapEngine

/**
 * Framework entry point. It only translates accessibility events into calls on
 * [SwapEngine]; all the decision logic lives in the domain layer.
 */
class SwapAccessibilityService : AccessibilityService() {

    private lateinit var engine: SwapEngine

    override fun onServiceConnected() {
        super.onServiceConnected()
        engine = SwapEngine(
            repository = PrefsMappingRepository(this),
            launcher = AndroidAppLauncher(this),
            killer = AndroidProcessKiller(this),
        )
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return
        engine.onForegroundPackage(packageName)
    }

    override fun onInterrupt() = Unit
}
