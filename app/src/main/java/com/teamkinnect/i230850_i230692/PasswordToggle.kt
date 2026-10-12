package com.teamkinnect.i230850_i230692

import android.text.InputType
import android.widget.EditText
import android.widget.ImageView

/**
 * Wires an eye icon to show / hide the text of a password field.
 * Used by both Log in and Sign up.
 */
fun bindPasswordToggle(field: EditText, toggle: ImageView) {
    val hidden = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
    val visible = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD

    toggle.setOnClickListener {
        val show = field.inputType == hidden
        // Changing inputType resets the typeface, so keep the one from the layout
        val typeface = field.typeface
        field.inputType = if (show) visible else hidden
        field.typeface = typeface
        field.setSelection(field.text.length)

        toggle.setImageResource(if (show) R.drawable.ic_eye_off else R.drawable.ic_eye)
        toggle.contentDescription = toggle.context.getString(
            if (show) R.string.cd_hide_password else R.string.cd_show_password
        )
    }
}
