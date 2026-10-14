package com.teamkinnect.i230850_i230692

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout

/** FrameLayout that is always as tall as it is wide (gallery tiles in the Photo picker, friend tiles on the Profile). */
class SquareFrameLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, widthMeasureSpec)
    }
}
