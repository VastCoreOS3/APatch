package me.bmax.apatch.ui.component.labeltext

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun LabelText(
    label: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MiuixTheme.colorScheme.primary,
    contentColor: Color = MiuixTheme.colorScheme.onPrimary,
    fontSize: TextUnit? = null
) {
    LabelTextMiuix(
        label = label,
        modifier = modifier,
        containerColor = containerColor,
        contentColor = contentColor,
        fontSize = fontSize
    )
}
