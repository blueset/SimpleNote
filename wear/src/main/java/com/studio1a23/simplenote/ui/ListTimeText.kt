package com.studio1a23.simplenote.ui

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.TimeText

@Composable
internal fun ListTimeText(state: ScrollableState) {
    // At rest the scaffold shows the clock again. Only the start of the list has room for it.
    if (!state.canScrollBackward) TimeText()
}
