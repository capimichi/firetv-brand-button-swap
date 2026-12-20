package dev.capimichi.firetvbuttonswap.data

import android.content.Context
import android.content.Intent
import dev.capimichi.firetvbuttonswap.domain.AppInfo
import dev.capimichi.firetvbuttonswap.domain.InstalledAppProvider

/** Lists launchable apps on the device, TV launcher entries first. */
class PackageManagerAppProvider(context: Context) : InstalledAppProvider {

    private val appContext = context.applicationContext

    override fun launchableApps(): List<AppInfo> {
        val pm = appContext.packageManager
        val seen = LinkedHashMap<String, String>()

        listOf(
            Intent.CATEGORY_LEANBACK_LAUNCHER,
            Intent.CATEGORY_LAUNCHER,
        ).forEach { category ->
            val intent = Intent(Intent.ACTION_MAIN).addCategory(category)
            pm.queryIntentActivities(intent, 0).forEach { info ->
                val packageName = info.activityInfo.packageName
                if (packageName == appContext.packageName) return@forEach
                seen.putIfAbsent(packageName, info.loadLabel(pm).toString())
            }
        }

        return seen.entries
            .map { AppInfo(label = it.value, packageName = it.key) }
            .sortedBy { it.label.lowercase() }
    }
}
