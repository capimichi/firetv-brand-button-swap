package dev.capimichi.firetvbuttonswap.ui

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import dev.capimichi.firetvbuttonswap.R
import dev.capimichi.firetvbuttonswap.data.PackageManagerAppProvider
import dev.capimichi.firetvbuttonswap.data.PrefsMappingRepository
import dev.capimichi.firetvbuttonswap.domain.AppInfo
import dev.capimichi.firetvbuttonswap.domain.BrandButton
import dev.capimichi.firetvbuttonswap.domain.ButtonMapping

/**
 * Thin view: renders what the presenter says and forwards user input to it.
 * There is no business logic here.
 */
class MainActivity : Activity(), MainView {

    private lateinit var presenter: MainPresenter
    private lateinit var rows: LinearLayout
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rows = findViewById(R.id.rows)
        status = findViewById(R.id.accessibility_status)

        presenter = MainPresenter(
            repository = PrefsMappingRepository(this),
            installedApps = PackageManagerAppProvider(this),
            view = this,
        )

        findViewById<Button>(R.id.btn_refresh).setOnClickListener { refreshStatus() }
        findViewById<Button>(R.id.btn_help).setOnClickListener { showHelp() }

        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        presenter.onStart()
        refreshStatus()
    }

    override fun showMappings(mappings: List<ButtonMapping>) {
        rows.removeAllViews()
        mappings.forEach { mapping ->
            val row = MappingRowView(this)
            row.bind(
                mapping = mapping,
                targetLabel = mapping.targetPackage?.let(::appLabel),
                onEnabledChanged = { enabled -> presenter.onEnabledChanged(mapping.button, enabled) },
                onChooseApp = { presenter.onChooseApp(mapping.button) },
            )
            rows.addView(
                row,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ).apply { bottomMargin = dp(10) },
            )
        }
    }

    override fun showAppPicker(button: BrandButton, apps: List<AppInfo>) {
        AppPickerDialog.show(this, button.label, apps) { packageName ->
            presenter.onAppSelected(button, packageName)
        }
    }

    private fun appLabel(packageName: String): String = runCatching {
        val info = packageManager.getApplicationInfo(packageName, 0)
        packageManager.getApplicationLabel(info).toString()
    }.getOrDefault(packageName)

    private fun refreshStatus() {
        val services = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ).orEmpty()
        val active = services.split(':').any { it.startsWith("$packageName/") }

        status.text = getString(
            if (active) R.string.accessibility_on else R.string.accessibility_off
        )
        status.setTextColor(getColor(if (active) R.color.ok else R.color.warn))
    }

    private fun showHelp() {
        AlertDialog.Builder(this)
            .setTitle(R.string.help_title)
            .setMessage(R.string.help_message)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
