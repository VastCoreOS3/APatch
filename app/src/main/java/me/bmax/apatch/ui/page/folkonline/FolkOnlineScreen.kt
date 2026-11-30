package me.bmax.apatch.ui.page.folkonline

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import me.bmax.apatch.ui.LocalUiMode
import me.bmax.apatch.ui.UiMode

@Composable
fun FolkOnlineScreen(
    kpmOnly: Boolean,
    onBack: () -> Unit,
    viewModel: FolkOnlineViewModel = viewModel()
) {
    when (LocalUiMode.current) {
        UiMode.Miuix -> FolkOnlineScreenMiuix(kpmOnly, onBack, viewModel)
        UiMode.Material -> FolkOnlineScreenMaterial(kpmOnly, onBack, viewModel)
    }
}
