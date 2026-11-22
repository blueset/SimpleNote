package com.studio1a23.simplenote.ui

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import androidx.wear.compose.material3.AppScaffold
import com.studio1a23.simplenote.R
import com.studio1a23.simplenote.presentation.theme.SimpleNoteTheme
import com.studio1a23.simplenote.viewModel.MainViewModel
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class EditLayoutTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun selectedNoteTypeFitsAtLargeFontOnSmallWatch() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as Application
        val viewModel = MainViewModel(app).apply { noteType.value = "NumberPassword" }
        val label = app.getString(R.string.note_type_format, app.getString(R.string.note_type_number_password))

        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 1.3f)) {
                SimpleNoteTheme {
                    Box(Modifier.width(192.dp)) {
                        AppScaffold { Edit(viewModel, onSave = {}, onChangeNoteType = {}) }
                    }
                }
            }
        }

        val layouts = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText(label, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        assertFalse("The selected type must wrap without clipping or ellipsis", layouts.single().hasVisualOverflow)
    }
}
