package com.dailybox.management.ui.route.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class BottomNavItem(
    val tab: MainTab,
    @DrawableRes val iconResId: Int,
    @StringRes val labelResId: Int,
    @StringRes val contentDescriptionResId: Int? = null

)
