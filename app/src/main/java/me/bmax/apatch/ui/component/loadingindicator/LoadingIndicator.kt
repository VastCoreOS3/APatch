package me.bmax.apatch.ui.component.loadingindicator

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import me.bmax.apatch.R

@Composable
fun LoadingIndicator(
    modifier: Modifier = Modifier,
    text: String? = stringResource(R.string.loading)
) {
    LoadingIndicatorMiuix(modifier, text)
}
