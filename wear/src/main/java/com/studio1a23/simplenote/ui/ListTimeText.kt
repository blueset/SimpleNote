package com.studio1a23.simplenote.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnState
import androidx.wear.compose.material3.TimeText

internal const val TIME_TEXT_TAG = "timeText"

@Composable
internal fun ListTimeText(state: TransformingLazyColumnState) {
    // TransformingLazyColumnState.canScrollBackward stays true at rest at the top once the list
    // has been re-measured, so check whether the first item sits at its starting position instead.
    val atTop by remember(state) {
        derivedStateOf {
            val layoutInfo = state.layoutInfo
            val first = layoutInfo.visibleItems.firstOrNull()
            first == null || (first.index == 0 && first.offset >= layoutInfo.beforeContentPadding)
        }
    }
    // At rest the scaffold shows the clock again. Only the start of the list has room for it.
    if (atTop) TimeText(modifier = Modifier.testTag(TIME_TEXT_TAG))
}
