package gd.app.musicplayer.core.designsystem.theme

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.annotation.AttrRes
import androidx.annotation.ColorRes
import com.coui.appcompat.R as CouiR
import gd.app.musicplayer.core.common.extension.isDarkTheme
import androidx.core.graphics.drawable.toDrawable

class DarkThemePalette : PictureThemePalette() {
    override fun getHeaderOverlayColor(): Int = 0

    override fun ensureResourcesLoaded(context: Context, themeBitmapLoader: ThemeBitmapLoader): Boolean = true

    override fun getActivityBackgroundDrawable(context: Context): Drawable =
        resolveDarkCouiColor(context, CouiR.attr.couiColorBackgroundWithCard,
            CouiR.color.coui_color_background_with_card_dark).toDrawable()

    override fun isActionAreaLight(): Boolean = false

    override fun isDarkMode(): Boolean = true

    override fun getHeaderBackgroundDrawable(context: Context): Drawable =
        getActivityBackgroundDrawable(context)

    override fun isNightTheme(): Boolean = true

    override fun getThemeType(): Int = ThemeManager.THEME_TYPE_DARK

    override fun getDialogSurfaceDrawable(context: Context): Drawable =
        resolveDarkCouiColor(context, CouiR.attr.couiColorSurface,
            CouiR.color.coui_color_surface_dark).toDrawable()

    override fun getBottomDialogSurfaceDrawable(context: Context): Drawable =
        getDialogSurfaceDrawable(context)

    override fun isHeaderSurfaceLight(): Boolean = false

    override fun isDialogSurfaceLight(): Boolean = false

    override fun isContentSurfaceLight(): Boolean = false

    override fun getBlurredBackgroundDrawable(context: Context): Drawable =
        getDialogSurfaceDrawable(context)
}

/** Use the live COUI theme where available, with the library's dark token for other contexts. */
internal fun resolveDarkCouiColor(
    context: Context,
    @AttrRes attribute: Int,
    @ColorRes darkColor: Int,
): Int {
    val fallback = context.getColor(darkColor)
    if (!context.isDarkTheme()) return fallback
    val colors = context.obtainStyledAttributes(intArrayOf(attribute))
    return try { colors.getColor(0, fallback) } finally { colors.recycle() }
}
