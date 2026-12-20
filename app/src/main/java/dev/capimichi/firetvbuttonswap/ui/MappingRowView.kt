package dev.capimichi.firetvbuttonswap.ui

import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import dev.capimichi.firetvbuttonswap.R
import dev.capimichi.firetvbuttonswap.domain.ButtonMapping

/** One configuration row: source button, enable flag and app picker. */
class MappingRowView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : LinearLayout(context, attrs) {

    private val label: TextView
    private val subtitle: TextView
    private val checkBox: CheckBox
    private val choose: Button

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setBackgroundResource(R.drawable.row_bg)
        val padding = dp(16)
        setPadding(padding, padding, padding, padding)

        LayoutInflater.from(context).inflate(R.layout.row_button, this, true)

        label = findViewById(R.id.row_label)
        subtitle = findViewById(R.id.row_sub)
        checkBox = findViewById(R.id.row_enabled)
        choose = findViewById(R.id.row_choose)
    }

    fun bind(
        mapping: ButtonMapping,
        targetLabel: String?,
        onEnabledChanged: (Boolean) -> Unit,
        onChooseApp: () -> Unit,
    ) {
        label.text = mapping.button.label
        subtitle.text = if (targetLabel == null) {
            context.getString(R.string.no_app_selected)
        } else {
            context.getString(R.string.opens, targetLabel)
        }

        checkBox.setOnCheckedChangeListener(null)
        checkBox.isChecked = mapping.enabled
        checkBox.setOnCheckedChangeListener { _, checked -> onEnabledChanged(checked) }

        choose.text = context.getString(
            if (targetLabel == null) R.string.choose_app else R.string.change_app
        )
        choose.setOnClickListener { onChooseApp() }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
