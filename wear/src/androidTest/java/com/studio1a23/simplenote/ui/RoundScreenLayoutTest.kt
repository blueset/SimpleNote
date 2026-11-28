package com.studio1a23.simplenote.ui

import android.app.Application
import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import androidx.wear.compose.material3.AppScaffold
import com.studio1a23.simplenote.R
import com.studio1a23.simplenote.presentation.Greeting
import com.studio1a23.simplenote.presentation.theme.SimpleNoteTheme
import com.studio1a23.simplenote.viewModel.MainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

class RoundScreenLayoutTest {
    @get:Rule val compose = createComposeRule()

    private val app get() = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as Application

    @Test
    fun editorTextFieldFitsRoundScreenAtTop() {
        val viewModel = MainViewModel(app)
        forEachRoundScreen({ Edit(viewModel, onSave = {}, onChangeNoteType = {}) }) { size ->
            assertFitsRoundScreen(
                compose.onNode(hasClickAction() and hasAnyDescendant(hasSetTextAction()), useUnmergedTree = true),
                "editor text field at $size dp",
            )
        }
    }

    @Test
    fun homeEditButtonFitsRoundScreenAtEndOfList() {
        forEachRoundScreen({ Greeting(noteContent = "Hi guys how is your day") }) { size ->
            compose.onNodeWithTag(SCREEN).performTouchInput { repeat(3) { swipeUp() } }
            compose.waitForIdle()
            val range = compose.onNode(hasScrollAction()).fetchSemanticsNode()
                .config.getOrNull(SemanticsProperties.VerticalScrollAxisRange)!!
            assertEquals("home list should be scrolled to the end at $size dp", range.maxValue(), range.value(), 1f)
            assertFitsRoundScreen(compose.onNodeWithText(app.getString(R.string.button_edit)), "home Edit button at $size dp")
        }
    }

    private fun forEachRoundScreen(content: @Composable () -> Unit, check: (Int) -> Unit) {
        var screenSize by mutableIntStateOf(SCREEN_SIZES.first())
        compose.setContent {
            key(screenSize) {
                val config = Configuration(LocalConfiguration.current).apply {
                    screenWidthDp = screenSize
                    screenHeightDp = screenSize
                    smallestScreenWidthDp = screenSize
                    screenLayout = (screenLayout and Configuration.SCREENLAYOUT_ROUND_MASK.inv()) or
                        Configuration.SCREENLAYOUT_ROUND_YES
                }
                CompositionLocalProvider(LocalConfiguration provides config) {
                    SimpleNoteTheme {
                        Box(Modifier.size(screenSize.dp).testTag(SCREEN)) {
                            AppScaffold { content() }
                        }
                    }
                }
            }
        }
        for (size in SCREEN_SIZES) {
            screenSize = size
            compose.waitForIdle()
            check(size)
        }
    }

    private fun assertFitsRoundScreen(node: SemanticsNodeInteraction, description: String) {
        val screen = compose.onNodeWithTag(SCREEN).fetchSemanticsNode().boundsInRoot
        val bounds = node.fetchSemanticsNode().boundsInRoot
        val corner = min(compose.density.run { SURFACE_CORNER.toPx() }, min(bounds.width, bounds.height) / 2)
        // A rounded rectangle's farthest point from the screen centre lies on one of its corner arcs.
        val dx = max(abs(bounds.left + corner - screen.center.x), abs(bounds.right - corner - screen.center.x))
        val dy = max(abs(bounds.top + corner - screen.center.y), abs(bounds.bottom - corner - screen.center.y))
        val overflow = hypot(dx, dy) + corner - screen.width / 2
        assertTrue("$description is cut off by the round screen edge by ${overflow}px", overflow <= 0f)
    }

    private companion object {
        const val SCREEN = "screen"
        val SCREEN_SIZES = listOf(192, 228)
        val SURFACE_CORNER = 26.dp
    }
}
