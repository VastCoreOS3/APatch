package me.bmax.apatch.ui.page.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import me.bmax.apatch.ui.navigation.LocalNavigator
import me.bmax.apatch.ui.page.settings.PageScaleDialogMiuix

@Composable
fun ThemeScreen(viewModel: ThemeViewModel = viewModel()) {
    val navigator = LocalNavigator.current

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val keyColorIndex = viewModel.colorValues.indexOf(uiState.keyColor).coerceAtLeast(0)

    val state = ThemeUiState(
        themeMode = uiState.themeMode,
        keyColorIndex = keyColorIndex,
        blurEnabled = uiState.blurEnabled,
    )

    val currentOnBack by rememberUpdatedState(dropUnlessResumed { navigator.popBackStack() })
    val actions = remember(viewModel) {
        ThemeScreenActions(
            onBack = { currentOnBack() },
            onSetThemeMode = viewModel::setThemeMode,
            onSetKeyColor = viewModel::setKeyColor,
            onSetPageScale = viewModel::setPageScale,
            onSetBlur = viewModel::setBlurEnabled,
        )
    }

    // Page Scale dialog
    if (uiState.showPageScaleDialog) {
        PageScaleDialogMiuix(viewModel)
    }

    ThemeScreenMiuix(state, actions, viewModel)
}

@Immutable
data class ThemeUiState(
    val themeMode: Int,
    val keyColorIndex: Int,
    val blurEnabled: Boolean,
)

@Immutable
class ThemeScreenActions(
    val onBack: () -> Unit,
    val onSetThemeMode: (Int) -> Unit,
    val onSetKeyColor: (Int) -> Unit,
    val onSetPageScale: (Float) -> Unit,
    val onSetBlur: (Boolean) -> Unit,
)
