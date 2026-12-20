package dev.capimichi.firetvbuttonswap.service

import android.app.ActivityManager
import android.content.Context
import android.os.Handler
import android.os.Looper
import dev.capimichi.firetvbuttonswap.domain.ProcessKiller

/**
 * Reclaims the source app's memory once the replacement is in front.
 *
 * The short delay gives the launcher time to background the source app;
 * `killBackgroundProcesses` deliberately does not touch foreground processes.
 */
class AndroidProcessKiller(context: Context) : ProcessKiller {

    private val appContext = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())

    override fun killBackground(packageName: String) {
        handler.postDelayed({
            runCatching {
                val am = appContext.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                am.killBackgroundProcesses(packageName)
            }
        }, KILL_DELAY_MS)
    }

    private companion object {
        const val KILL_DELAY_MS = 800L
    }
}
