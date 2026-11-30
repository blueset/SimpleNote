package com.studio1a23.simplenote.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import kotlin.math.ceil

/**
 * Kind of item at the top or bottom edge of a list, used to pick the minimum vertical content
 * padding that keeps it inside a round screen when the list is scrolled to that edge.
 *
 * Fractions of the screen width mirror Wear Compose Material3 1.6
 * `*Defaults.minimumVerticalListContentPadding`, which is not available in the 1.5 release this
 * app is built against.
 */
enum class ListEdgeItem(internal val screenWidthFraction: Float) {
    /** A [androidx.wear.compose.material3.ListHeader] or plain text. */
    Header(0.13f),

    /** A full-width button, card or radio button with large rounded corners. */
    Surface(0.23f),
}

/**
 * Raises the scaffold's top and bottom content padding so the first and last list items are not
 * cut off by the edges of a round screen, even when list transformations are disabled.
 */
@Composable
fun PaddingValues.withListEdgePadding(top: ListEdgeItem, bottom: ListEdgeItem): PaddingValues {
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val layoutDirection = LocalLayoutDirection.current
    fun minimum(item: ListEdgeItem) = ceil(screenWidthDp * item.screenWidthFraction).dp
    return PaddingValues(
        start = calculateStartPadding(layoutDirection),
        top = max(calculateTopPadding(), minimum(top)),
        end = calculateEndPadding(layoutDirection),
        bottom = max(calculateBottomPadding(), minimum(bottom)),
    )
}
