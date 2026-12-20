package dev.capimichi.firetvbuttonswap.data

import android.content.Context
import android.content.SharedPreferences
import dev.capimichi.firetvbuttonswap.domain.BrandButton
import dev.capimichi.firetvbuttonswap.domain.ButtonMapping
import dev.capimichi.firetvbuttonswap.domain.MappingRepository

/** [MappingRepository] backed by [SharedPreferences]. */
class PrefsMappingRepository(context: Context) : MappingRepository {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun get(button: BrandButton): ButtonMapping = ButtonMapping(
        button = button,
        enabled = prefs.getBoolean(enabledKey(button), false),
        targetPackage = prefs.getString(targetKey(button), null),
    )

    override fun setEnabled(button: BrandButton, enabled: Boolean) {
        prefs.edit().putBoolean(enabledKey(button), enabled).apply()
    }

    override fun setTarget(button: BrandButton, targetPackage: String?) {
        prefs.edit().apply {
            if (targetPackage == null) {
                remove(targetKey(button))
            } else {
                putString(targetKey(button), targetPackage)
            }
        }.apply()
    }

    private fun enabledKey(button: BrandButton) = "mapping.${button.key}.enabled"

    private fun targetKey(button: BrandButton) = "mapping.${button.key}.target"

    private companion object {
        const val PREFS_NAME = "brand_button_swap"
    }
}
