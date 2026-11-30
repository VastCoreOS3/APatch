package me.bmax.apatch.ui.page.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SettingScreen(
    bottomPadding: Dp,
    modifier: Modifier = Modifier,
    isCurrentPage: Boolean = true,
    viewModel: SettingsViewModel = viewModel()
) {
    SettingScreenMiuix(bottomPadding, modifier, isCurrentPage, viewModel)
}
