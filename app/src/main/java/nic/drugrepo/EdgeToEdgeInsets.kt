package nic.drugrepo

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding

/**
 * Pure presentation helper for edge-to-edge system bar & IME insets.
 * Draws the dark teal header behind the status bar with light status icons,
 * and pads the root container away from navigation/gesture bars and keyboard so
 * scrolling text never bleeds behind 3-button navigation bars.
 */
object EdgeToEdgeInsets {

    fun applyStandard(
        activity: Activity,
        appBar: View,
        contentContainer: View,
    ) {
        val window = activity.window
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = true

        val barTop = appBar.paddingTop
        val barLeft = appBar.paddingLeft
        val barRight = appBar.paddingRight
        val bottomHost = (appBar.parent as? View) ?: contentContainer
        val hostBottom = bottomHost.paddingBottom
        val contentLeft = contentContainer.paddingLeft
        val contentRight = contentContainer.paddingRight

        ViewCompat.setOnApplyWindowInsetsListener(window.decorView) { _, insets ->
            val sysBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            appBar.updatePadding(
                top = barTop + sysBars.top,
                left = barLeft + sysBars.left,
                right = barRight + sysBars.right,
            )
            bottomHost.updatePadding(
                bottom = hostBottom + maxOf(sysBars.bottom, ime.bottom),
            )
            contentContainer.updatePadding(
                left = contentLeft + sysBars.left,
                right = contentRight + sysBars.right,
            )
            insets
        }
        ViewCompat.requestApplyInsets(window.decorView)
    }

    fun applyCamera(
        activity: Activity,
        topStatus: View,
        bottomControls: View,
    ) {
        val window = activity.window
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false

        val statusTop = topStatus.paddingTop
        val statusLeft = topStatus.paddingLeft
        val statusRight = topStatus.paddingRight
        val bottomMargin = (bottomControls.layoutParams as? ViewGroup.MarginLayoutParams)?.bottomMargin ?: 0
        val leftMargin = (bottomControls.layoutParams as? ViewGroup.MarginLayoutParams)?.leftMargin ?: 0
        val rightMargin = (bottomControls.layoutParams as? ViewGroup.MarginLayoutParams)?.rightMargin ?: 0

        ViewCompat.setOnApplyWindowInsetsListener(window.decorView) { _, insets ->
            val sysBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            topStatus.updatePadding(
                top = statusTop + sysBars.top,
                left = statusLeft + sysBars.left,
                right = statusRight + sysBars.right,
            )
            bottomControls.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                this.bottomMargin = bottomMargin + sysBars.bottom
                this.leftMargin = leftMargin + sysBars.left
                this.rightMargin = rightMargin + sysBars.right
            }
            insets
        }
        ViewCompat.requestApplyInsets(window.decorView)
    }
}
