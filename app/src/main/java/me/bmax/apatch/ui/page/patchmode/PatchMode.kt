package me.bmax.apatch.ui.page.patchmode

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import me.bmax.apatch.R

sealed class InstallMethod {
    data class SelectFile(@param:StringRes override val label: Int = R.string.mode_select_page_select_file) :
        InstallMethod()

    data object DirectInstall : InstallMethod() {
        override val label = R.string.mode_select_page_patch_and_install
    }

    data object DirectInstallToInactiveSlot : InstallMethod() {
        override val label = R.string.mode_select_page_install_inactive_slot
    }

    abstract val label: Int
}

@Composable
fun PatchMode(viewModel: PatchModeViewModel = viewModel()) {
    PatchModeMiuix(viewModel)
}
