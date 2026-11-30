package me.bmax.apatch.ui.page.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import me.bmax.apatch.BuildConfig
import me.bmax.apatch.R
import me.bmax.apatch.ui.navigation.LocalNavigator
import me.bmax.apatch.ui.theme.blurEffect
import me.bmax.apatch.ui.theme.getAppBarColor
import me.bmax.apatch.ui.theme.rememberBlurBackdrop
import me.bmax.apatch.ui.theme.withBackdrop
import me.bmax.apatch.util.Version
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical

@OptIn(ExperimentalScrollBarApi::class)
@Composable
fun AboutScreen() {
    val navigator = LocalNavigator.current
    val uriHandler = LocalUriHandler.current

    val backdrop = rememberBlurBackdrop()
    val listState = rememberLazyListState()

    // Height of the animated header, used to turn the scroll offset into a 0..1 progress.
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val scrollProgress by remember {
        derivedStateOf {
            when {
                headerHeightPx <= 0 -> 0f
                listState.firstVisibleItemIndex > 0 -> 1f
                else -> (listState.firstVisibleItemScrollOffset.toFloat() / headerHeightPx)
                    .coerceIn(0f, 1f)
            }
        }
    }

    // The bar title only starts to appear once the large header has mostly scrolled away,
    // so the two never read as a duplicated title.
    val barTitleAlpha = ((scrollProgress - 0.55f) / 0.45f).coerceIn(0f, 1f)

    Scaffold(
        topBar = {
            SmallTopAppBar(
                modifier = Modifier.blurEffect(backdrop),
                title = stringResource(R.string.about),
                titleColor = MiuixTheme.colorScheme.onSurface.copy(alpha = barTitleAlpha),
                color = backdrop.getAppBarColor(),
                navigationIcon = {
                    IconButton(onClick = { navigator.popBackStack() }) {
                        Icon(
                            imageVector = MiuixIcons.Back,
                            contentDescription = null
                        )
                    }
                },
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .withBackdrop(backdrop)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .overScrollVertical(),
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding() + 24.dp
                )
            ) {
                item {
                    AboutHeader(
                        progress = { scrollProgress },
                        onHeightChanged = { headerHeightPx = it }
                    )
                }

                item {
                    SmallTitle(stringResource(R.string.about))
                    Card(modifier = Modifier.padding(horizontal = 16.dp)) {
                        LinkItem(
                            title = stringResource(R.string.about_github),
                            summary = stringResource(R.string.about_github_summary),
                            icon = painterResource(R.drawable.github)
                        ) {
                            uriHandler.openUri("https://github.com/bmax121/APatch")
                        }

                        LinkItem(
                            title = stringResource(R.string.about_telegram_channel),
                            summary = stringResource(R.string.about_telegram_channel_summary),
                            icon = painterResource(R.drawable.channel)
                        ) {
                            uriHandler.openUri("https://t.me/APatchChannel")
                        }

                        LinkItem(
                            title = stringResource(R.string.about_weblate),
                            summary = stringResource(R.string.about_weblate_summary),
                            icon = painterResource(R.drawable.weblate)
                        ) {
                            uriHandler.openUri("https://hosted.weblate.org/engage/APatch")
                        }

                        LinkItem(
                            title = stringResource(R.string.about_telegram_group),
                            summary = stringResource(R.string.about_telegram_group_summary),
                            icon = painterResource(R.drawable.telegram)
                        ) {
                            uriHandler.openUri("https://t.me/apatch_discuss")
                        }
                    }
                }

                item {
                    SmallTitle(stringResource(R.string.about_section_intro))
                    Card(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Text(
                                text = stringResource(id = R.string.about_app_desc),
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                }
            }

            VerticalScrollBar(
                adapter = rememberScrollBarAdapter(listState),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight(),
                trackPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding()
                )
            )
        }
    }
}

/**
 * Large header with the app icon, name and version details.
 *
 * Each element fades and shrinks on its own schedule while the list scrolls, so the
 * version line leaves first, then the name and the icon last — the same hand-over to the
 * app bar title that the reference About page uses.
 */
@Composable
private fun AboutHeader(
    progress: () -> Float,
    onHeightChanged: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { onHeightChanged(it.height) }
            .padding(top = 36.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .size(96.dp)
                .shrinkOnScroll(progress, start = 0.72f, end = 0.96f),
            color = colorResource(id = R.color.ic_launcher_background),
            shape = RoundedCornerShape(30.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                modifier = Modifier.scale(1.4f),
                contentDescription = "icon",
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = stringResource(id = R.string.app_name),
            style = MiuixTheme.textStyles.title2,
            fontWeight = FontWeight(550),
            textAlign = TextAlign.Center,
            modifier = Modifier.shrinkOnScroll(progress, start = 0.66f, end = 0.90f)
        )
        Text(
            text = stringResource(id = R.string.about_app_version, versionLabel()),
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = 6.dp)
                .shrinkOnScroll(progress, start = 0.60f, end = 0.85f)
        )
        Text(
            text = stringResource(
                id = R.string.about_powered_by,
                "KernelPatch (${Version.buildKPVString()})"
            ),
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = 4.dp)
                .shrinkOnScroll(progress, start = 0.55f, end = 0.80f)
        )
    }
}

/**
 * Fade out and slightly shrink an element between two points of the scroll progress.
 * The values are read inside the graphics layer so scrolling only redraws, never recomposes.
 */
private fun Modifier.shrinkOnScroll(
    progress: () -> Float,
    start: Float,
    end: Float
): Modifier = graphicsLayer {
    val p = ((progress() - start) / (end - start)).coerceIn(0f, 1f)
    alpha = 1f - p
    val scale = 1f - p * 0.05f
    scaleX = scale
    scaleY = scale
}

private fun versionLabel(): String {
    val code = BuildConfig.VERSION_CODE.toString()
    return if (BuildConfig.VERSION_NAME.contains(code)) code
    else "$code (${BuildConfig.VERSION_NAME})"
}

@Composable
fun LinkItem(
    title: String,
    summary: String,
    icon: Painter,
    onClick: () -> Unit
) {
    ArrowPreference(
        title = title,
        summary = summary,
        onClick = onClick,
        startAction = {
            Icon(
                painter = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        }
    )
}
