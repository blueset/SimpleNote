package com.studio1a23.simplenote.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.AppScaffold
import com.studio1a23.simplenote.presentation.Greeting
import com.studio1a23.simplenote.presentation.theme.SimpleNoteTheme
import org.junit.Rule
import org.junit.Test

class ListTimeTextTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun homeShowsClockOnlyAtTopOfList() {
        var note by mutableStateOf("")
        compose.setContent {
            SimpleNoteTheme {
                Box(Modifier.size(192.dp).testTag(SCREEN)) {
                    AppScaffold { Greeting(noteContent = note) }
                }
            }
        }
        // Loading the saved note re-measures the list while it rests at the top.
        note = "Hi guys how is your day"
        compose.waitForIdle()
        compose.onNodeWithTag(TIME_TEXT_TAG).assertExists()

        compose.onNodeWithTag(SCREEN).performTouchInput { swipeUp() }
        compose.waitForIdle()
        compose.onNodeWithTag(TIME_TEXT_TAG).assertDoesNotExist()

        compose.onNodeWithTag(SCREEN).performTouchInput { repeat(3) { swipeDown() } }
        compose.waitForIdle()
        compose.onNodeWithTag(TIME_TEXT_TAG).assertExists()
    }

    private companion object {
        const val SCREEN = "screen"
    }
}
