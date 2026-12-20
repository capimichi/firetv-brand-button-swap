package dev.capimichi.firetvbuttonswap.ui

import android.app.Activity
import android.app.AlertDialog
import dev.capimichi.firetvbuttonswap.R
import dev.capimichi.firetvbuttonswap.domain.AppInfo

/** D-pad friendly app picker. */
object AppPickerDialog {

    fun show(
        activity: Activity,
        buttonLabel: String,
        apps: List<AppInfo>,
        onPick: (String?) -> Unit,
    ) {
        val labels = ArrayList<String>(apps.size + 1)
        val packages = ArrayList<String?>(apps.size + 1)

        labels.add(activity.getString(R.string.none_option))
        packages.add(null)
        apps.forEach {
            labels.add(it.label)
            packages.add(it.packageName)
        }

        AlertDialog.Builder(activity)
            .setTitle(activity.getString(R.string.choose_for, buttonLabel))
            .setItems(labels.toTypedArray()) { _, which -> onPick(packages[which]) }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}
