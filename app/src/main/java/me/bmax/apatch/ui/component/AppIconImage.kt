package me.bmax.apatch.ui.component

import android.content.pm.PackageInfo
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun AppIconImage(
    packageInfo: PackageInfo,
    label: String,
    modifier: Modifier = Modifier,
) {
    val placeholderColor = MiuixTheme.colorScheme.secondaryContainer

    AsyncImage(
        model = packageInfo,
        contentDescription = label,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp)),
        placeholder = ColorPainter(placeholderColor),
        error = ColorPainter(placeholderColor),
        contentScale = ContentScale.Fit,
    )
}
