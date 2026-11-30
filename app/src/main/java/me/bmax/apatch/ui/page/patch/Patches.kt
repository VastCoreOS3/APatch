package me.bmax.apatch.ui.page.patch

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun PatchesScreen(
    mode: PatchMode,
    bootImageUri: Uri? = null,
    viewModel: PatchesViewModel = viewModel()
) {
    PatchesScreenMiuix(mode, bootImageUri, viewModel)
}
