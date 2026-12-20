package dev.capimichi.firetvbuttonswap.service

import android.content.Context
import android.content.Intent
import dev.capimichi.firetvbuttonswap.domain.AppLauncher

/** Starts the replacement app, preferring its TV (leanback) entry point. */
class AndroidAppLauncher(private val context: Context) : AppLauncher {

    override fun launch(packageName: String): Boolean {
        val pm = context.packageManager
        val intent = pm.getLeanbackLaunchIntentForPackage(packageName)
            ?: pm.getLaunchIntentForPackage(packageName)
            ?: return false

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)

        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
