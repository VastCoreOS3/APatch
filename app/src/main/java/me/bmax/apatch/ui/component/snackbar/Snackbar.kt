package me.bmax.apatch.ui.component.snackbar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import top.yukonga.miuix.kmp.basic.SnackbarDuration
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.SnackbarResult

/**
 * Snackbar host state backed by the Miuix snackbar host.
 *
 * Returns true when the snackbar action was performed (e.g. reboot clicked).
 */
@Stable
class AppSnackbarHostState {
    val miuixState = SnackbarHostState()

    suspend fun showSnackbar(
        message: String,
        actionLabel: String? = null,
        duration: SnackbarDuration = SnackbarDuration.Short
    ): Boolean {
        return miuixState.showSnackbar(
            message = message,
            actionLabel = actionLabel,
            duration = duration
        ) == SnackbarResult.ActionPerformed
    }
}

@Composable
fun rememberAppSnackbarHostState(): AppSnackbarHostState {
    return remember { AppSnackbarHostState() }
}
