package me.bmax.apatch.ui.page.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import android.widget.Toast
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import me.bmax.apatch.APApplication
import me.bmax.apatch.R
import me.bmax.apatch.util.RebootMode
import me.bmax.apatch.apApp
import me.bmax.apatch.ui.component.WarningCard
import me.bmax.apatch.ui.component.dialog.rememberConfirmDialog
import me.bmax.apatch.ui.component.dialog.rememberRebootAction
import me.bmax.apatch.ui.navigation.LocalNavigator
import me.bmax.apatch.ui.navigation.Navigator
import me.bmax.apatch.ui.theme.blurEffect
import me.bmax.apatch.ui.theme.getAppBarColor
import me.bmax.apatch.ui.theme.rememberBlurBackdrop
import me.bmax.apatch.ui.theme.withBackdrop
import me.bmax.apatch.util.Version.getManagerVersion
import me.bmax.apatch.util.installJailbreak
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Link
import top.yukonga.miuix.kmp.menu.OverlayIconDropdownMenu
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.overScrollVertical

@Composable
fun HomeScreenMiuix(
    bottomPadding: Dp,
    modifier: Modifier = Modifier,
    isCurrentPage: Boolean = true,
    viewModel: HomeViewModel = viewModel(),
) {
    val navigator = LocalNavigator.current

    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = if (isCurrentPage) rememberBlurBackdrop() else null

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val checkUpdate = rememberCheckUpdate()

    LaunchedEffect(isCurrentPage, checkUpdate) {
        if (isCurrentPage && checkUpdate) {
            viewModel.checkUpdate()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopBar(
                backdrop = backdrop,
                navigator = navigator,
                kpState = uiState.kpState,
                isJailbreak = uiState.isJailbreak,
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .withBackdrop(backdrop)
                .overScrollVertical()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 12.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
                start = 16.dp,
                end = 16.dp
            )
        ) {
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    BackupWarningCard()
                    val isPermissive = uiState.selinux.equals("Permissive", ignoreCase = true)
                    val scope = rememberCoroutineScope()
                    val context = LocalContext.current
                    val jailbreakTriggeredMsg = stringResource(R.string.jailbreak_triggered)
                    val jailbreakFailedMsg = stringResource(R.string.settings_jailbreak_failed)
                    KStatusCard(
                        kpState = uiState.kpState,
                        apState = uiState.apState,
                        isPermissive = isPermissive,
                        isJailbreak = uiState.isJailbreak,
                        onJailbreakClick = {
                            scope.launch {
                                val success = installJailbreak()
                                val msg = if (success) {
                                    jailbreakTriggeredMsg
                                } else {
                                    jailbreakFailedMsg
                                }
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                    if (!uiState.isJailbreak && uiState.kpState != APApplication.State.UNKNOWN_STATE && uiState.apState != APApplication.State.ANDROIDPATCH_INSTALLED) {
                        AStatusCard(uiState.apState)
                    }
                    if (checkUpdate) {
                        UpdateCard(uiState)
                    }
                    InfoCard(uiState)
                    LearnMoreCard()
                }
                Spacer(Modifier.height(bottomPadding))
            }
        }
    }
}

@Composable
private fun TopBar(
    backdrop: LayerBackdrop?,
    navigator: Navigator,
    kpState: APApplication.State,
    isJailbreak: Boolean,
    scrollBehavior: ScrollBehavior
) {
    val onReboot = rememberRebootAction()
    TopAppBar(
        modifier = Modifier.blurEffect(backdrop),
        color = backdrop.getAppBarColor(),
        title = stringResource(R.string.app_name),
        actions = {
            if (!isJailbreak) {
                IconButton(onClick = dropUnlessResumed {
                    navigator.navigateToModeSelect()
                }) {
                    Icon(
                        imageVector = Icons.Filled.InstallMobile,
                        contentDescription = stringResource(id = R.string.mode_select_page_title)
                    )
                }
            }

            if (kpState != APApplication.State.UNKNOWN_STATE) {
                val rebootEntry = DropdownEntry(
                    items = RebootMode.entries.map { mode ->
                        DropdownItem(text = stringResource(mode.labelRes), onClick = {
                            onReboot(mode)
                        })
                    }
                )
                OverlayIconDropdownMenu(entry = rebootEntry) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(id = R.string.reboot)
                    )
                }
            }
        }, scrollBehavior = scrollBehavior
    )
}


@Composable
fun BackupWarningCard() {
    val show = rememberSaveable { mutableStateOf(apApp.getBackupWarningState()) }

    if (show.value) {
        WarningCard(
            message = stringResource(id = R.string.patch_warnning),
            icon = {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            },
            onClose = {
                apApp.updateBackupWarningState(false)
                show.value = false
            }
        )
    }
}

@Composable
private fun InfoCard(state: HomeUiState) {
    val selinuxText = when (state.selinux) {
        "Enforcing" -> stringResource(R.string.home_selinux_status_enforcing)
        "Permissive" -> stringResource(R.string.home_selinux_status_permissive)
        "Disabled" -> stringResource(R.string.home_selinux_status_disabled)
        else -> stringResource(R.string.home_selinux_status_unknown)
    }

    val iconTint = colorScheme.secondaryContainer

    @Composable
    fun InfoRow(
        title: String,
        content: String,
        bottomPadding: Dp = 24.dp,
        icon: @Composable () -> Unit
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.width(40.dp),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontSize = MiuixTheme.textStyles.headline1.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface
                )
                Text(
                    text = content,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(top = 2.dp, bottom = bottomPadding)
                )
            }
        }
    }
    Card {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            if (state.kpState != APApplication.State.UNKNOWN_STATE) {
                InfoRow(
                    title = stringResource(R.string.home_su_path),
                    content = state.suPath,
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Tag,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )
            }
            InfoRow(
                title = stringResource(R.string.home_device_info),
                content = state.deviceInfo,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.PhoneAndroid,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            InfoRow(
                title = stringResource(R.string.home_kernel),
                content = state.kernelVersion,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Memory,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            InfoRow(
                title = stringResource(R.string.home_system_version),
                content = state.androidVersion,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Android,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            InfoRow(
                title = stringResource(R.string.home_fingerprint),
                content = state.fingerprint,
                icon = {
                    Image(
                        painter = painterResource(R.drawable.ic_fingerprint_24dp),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(iconTint),
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            InfoRow(
                title = stringResource(R.string.home_selinux_status),
                content = selinuxText,
                bottomPadding = 0.dp,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Security,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
        }
    }
}

@Composable
fun UpdateCard(state: HomeUiState) {
    val newVersion = state.newVersionInfo
    val uriHandler = LocalUriHandler.current
    val currentCode = remember { getManagerVersion().second }

    newVersion?.let { info ->
        AnimatedVisibility(
            visible = info.versionCode > currentCode,
            enter = fadeIn() + expandVertically(),
            exit = shrinkVertically() + fadeOut()
        ) {
            val updateDialog =
                rememberConfirmDialog(onConfirm = { uriHandler.openUri(info.downloadUrl) })
            val changelogTitle = stringResource(id = R.string.apm_changelog)
            val updateText = stringResource(id = R.string.apm_update)

            WarningCard(
                message = stringResource(id = R.string.home_new_apatch_found).format(info.versionCode),
                onClick = {
                    if (info.changelog.isEmpty()) {
                        uriHandler.openUri(info.downloadUrl)
                    } else {
                        updateDialog.showConfirm(
                            title = changelogTitle,
                            content = info.changelog,
                            markdown = true,
                            confirm = updateText
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun LearnMoreCard() {
    val uriHandler = LocalUriHandler.current
    val url = "https://apatch.dev"

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { uriHandler.openUri(url) }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.width(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = colorScheme.secondaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.home_learn_apatch),
                    fontSize = MiuixTheme.textStyles.headline1.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.home_click_to_learn_apatch),
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = colorScheme.onSurfaceVariantSummary
                )
            }
            Icon(
                imageVector = MiuixIcons.Link,
                tint = colorScheme.onSurface,
                contentDescription = null
            )
        }
    }
}
