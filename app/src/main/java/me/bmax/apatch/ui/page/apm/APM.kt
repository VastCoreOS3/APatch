package me.bmax.apatch.ui.page.apm

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun APModuleScreen(
    bottomPadding: Dp,
    modifier: Modifier = Modifier,
    isCurrentPage: Boolean = true,
    viewModel: APModuleViewModel = viewModel()
) {
    APModuleScreenMiuix(bottomPadding, modifier, isCurrentPage, viewModel)
}
