package dev.capimichi.firetvbuttonswap.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SwapEngineTest {

    private val button = BrandButton.NETFLIX
    private val target = "com.example.target"

    private class FakeRepository(private var mapping: ButtonMapping) : MappingRepository {
        override fun get(button: BrandButton) = mapping
        override fun setEnabled(button: BrandButton, enabled: Boolean) {
            mapping = mapping.copy(enabled = enabled)
        }

        override fun setTarget(button: BrandButton, targetPackage: String?) {
            mapping = mapping.copy(targetPackage = targetPackage)
        }
    }

    private class RecordingLauncher(private val succeed: Boolean = true) : AppLauncher {
        val launched = mutableListOf<String>()
        override fun launch(packageName: String): Boolean {
            launched += packageName
            return succeed
        }
    }

    private class RecordingKiller : ProcessKiller {
        val killed = mutableListOf<String>()
        override fun killBackground(packageName: String) {
            killed += packageName
        }
    }

    private fun engine(
        mapping: ButtonMapping = ButtonMapping(button, enabled = true, targetPackage = target),
        launcher: AppLauncher = RecordingLauncher(),
        killer: ProcessKiller = RecordingKiller(),
        clock: Clock = Clock { 0L },
        debounceMillis: Long = SwapEngine.DEFAULT_DEBOUNCE_MS,
    ) = SwapEngine(FakeRepository(mapping), launcher, killer, clock, debounceMillis)

    @Test
    fun `launches target and kills source when mapping is active`() {
        val launcher = RecordingLauncher()
        val killer = RecordingKiller()

        engine(launcher = launcher, killer = killer).onForegroundPackage(button.sourcePackage)

        assertEquals(listOf(target), launcher.launched)
        assertEquals(listOf(button.sourcePackage), killer.killed)
    }

    @Test
    fun `does nothing when mapping is disabled`() {
        val launcher = RecordingLauncher()

        engine(
            mapping = ButtonMapping(button, enabled = false, targetPackage = target),
            launcher = launcher,
        ).onForegroundPackage(button.sourcePackage)

        assertTrue(launcher.launched.isEmpty())
    }

    @Test
    fun `does nothing when target equals the source app`() {
        val launcher = RecordingLauncher()

        engine(
            mapping = ButtonMapping(button, enabled = true, targetPackage = button.sourcePackage),
            launcher = launcher,
        ).onForegroundPackage(button.sourcePackage)

        assertTrue(launcher.launched.isEmpty())
    }

    @Test
    fun `ignores packages that are not branded buttons`() {
        val launcher = RecordingLauncher()

        engine(launcher = launcher).onForegroundPackage("com.example.unrelated")

        assertTrue(launcher.launched.isEmpty())
    }

    @Test
    fun `debounces repeated events within the window`() {
        var now = 0L
        val launcher = RecordingLauncher()
        val swap = engine(launcher = launcher, clock = Clock { now }, debounceMillis = 1_000)

        swap.onForegroundPackage(button.sourcePackage)
        swap.onForegroundPackage(button.sourcePackage)
        now = 500
        swap.onForegroundPackage(button.sourcePackage)
        assertEquals(1, launcher.launched.size)

        now = 1_500
        swap.onForegroundPackage(button.sourcePackage)
        assertEquals(2, launcher.launched.size)
    }

    @Test
    fun `does not kill the source when the launch fails`() {
        val killer = RecordingKiller()

        engine(
            launcher = RecordingLauncher(succeed = false),
            killer = killer,
        ).onForegroundPackage(button.sourcePackage)

        assertTrue(killer.killed.isEmpty())
    }
}
