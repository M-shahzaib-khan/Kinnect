package com.teamkinnect.i230850_i230692

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/** The six post reactions: label, emoji and the colour the Like button takes when chosen. */
enum class Reaction(
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
    @param:ColorRes val color: Int
) {
    LIKE(R.string.reaction_like, R.drawable.ic_react_like, R.color.primary_teal),
    LOVE(R.string.reaction_love, R.drawable.ic_react_love, R.color.react_love),
    HAHA(R.string.reaction_haha, R.drawable.ic_react_haha, R.color.react_amber),
    WOW(R.string.reaction_wow, R.drawable.ic_react_wow, R.color.react_amber),
    SAD(R.string.reaction_sad, R.drawable.ic_react_sad, R.color.react_amber),
    ANGRY(R.string.reaction_angry, R.drawable.ic_react_angry, R.color.accent_rust)
}
