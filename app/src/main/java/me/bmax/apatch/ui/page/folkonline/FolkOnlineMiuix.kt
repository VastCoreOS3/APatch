package me.bmax.apatch.ui.page.folkonline

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.bmax.apatch.R
import me.bmax.apatch.ui.component.ScrollToTopOnChange
import me.bmax.apatch.ui.component.dialog.ConfirmResult
import me.bmax.apatch.ui.component.dialog.ModuleDownloadProgressHost
import me.bmax.apatch.ui.component.dialog.rememberConfirmDialog
import me.bmax.apatch.ui.component.searchbar.AppSearchBar
import me.bmax.apatch.ui.navigation.LocalNavigator
import me.bmax.apatch.ui.navigation.MODULE_TYPE
import me.bmax.apatch.ui.theme.blurEffect
import me.bmax.apatch.ui.theme.getAppBarColor
import me.bmax.apatch.ui.theme.rememberBlurBackdrop
import me.bmax.apatch.ui.theme.withBackdrop
import me.bmax.apatch.util.DownloadCancelHandle
import me.bmax.apatch.util.FolkOnlineModule
import me.bmax.apatch.util.downloadToCache
import me.bmax.apatch.util.reboot
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.icon.extended.Download
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.overScrollVertical

@Composable
fun FolkOnlineScreenMiuix(
    kpmOnly: Boolean,
    onBack: () -> Unit,
    viewModel: FolkOnlineViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val confirmDialog = rememberConfirmDialog()
    val backdrop = rememberBlurBackdrop()

    val titleText = stringResource(
        if (kpmOnly) R.string.folk_online_kpm_title else R.string.folk_online_apm_title
    )
    val installText = stringResource(R.string.online_install)
    val cancelText = stringResource(android.R.string.cancel)
    val rebootText = stringResource(R.string.reboot)
    val downloadFailedText = stringResource(R.string.online_download_failed)
    val downloadCancelledText = stringResource(R.string.online_download_cancelled)
    val installFailedText = stringResource(R.string.online_install_failed)
    val installSuccessText = stringResource(R.string.kpm_install_toast_succ)
    val installConfirmText = stringResource(R.string.online_install_confirm)

    LaunchedEffect(Unit) { viewModel.onEnter(kpmOnly) }

    ScrollToTopOnChange(
        listState,
        uiState.search,
        isBusy = { uiState.isRefreshing },
        observedList = { uiState.modules }
    )

    val downloadTask = remember { mutableStateOf<Pair<String, Int>?>(null) }
    var downloadHandle by remember { mutableStateOf<DownloadCancelHandle?>(null) }

    suspend fun install(module: FolkOnlineModule) {
        val name = module.name
        val confirmed = confirmDialog.awaitConfirm(
            title = installText,
            content = installConfirmText.format(
                listOf(name, module.version)
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
            ),
            confirm = installText,
            dismiss = cancelText
        )
        if (confirmed != ConfirmResult.Confirmed) return

        val extension = if (module.kpm) "kpm" else "zip"
        val fileName = "${module.name}-${module.version}.$extension"
        val handle = DownloadCancelHandle()
        downloadHandle = handle
        downloadTask.value = name to 0
        val file = try {
            downloadToCache(module.url, fileName, handle) { percent ->
                downloadTask.value = name to percent
            }
        } finally {
            downloadTask.value = null
            downloadHandle = null
        }
        if (handle.isCancelled) {
            Toast.makeText(context, downloadCancelledText, Toast.LENGTH_SHORT).show()
            return
        }
        if (file == null) {
            Toast.makeText(context, downloadFailedText, Toast.LENGTH_SHORT).show()
            return
        }

        if (module.kpm) {
            val rc = viewModel.installKpm(Uri.fromFile(file))
            file.delete()
            if (rc == 0) {
                viewModel.refresh()
                val rebootConfirmed = confirmDialog.awaitConfirm(
                    title = rebootText,
                    content = installSuccessText,
                    confirm = rebootText,
                    dismiss = cancelText
                )
                if (rebootConfirmed == ConfirmResult.Confirmed) {
                    withContext(Dispatchers.IO) { reboot() }
                }
            } else {
                Toast.makeText(context, installFailedText.format(rc), Toast.LENGTH_SHORT).show()
            }
        } else {
            navigator.navigateToInstall(Uri.fromFile(file), MODULE_TYPE.APM)
            viewModel.refresh()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                modifier = Modifier.blurEffect(backdrop),
                color = backdrop.getAppBarColor(),
                title = titleText,
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = MiuixIcons.Back,
                            contentDescription = null,
                            tint = colorScheme.onSurface
                        )
                    }
                }
            ) {
                AppSearchBar(
                    query = uiState.search,
                    onQueryChange = viewModel::onSearchChange,
                    placeholder = stringResource(R.string.search_modules)
                )
            }
        }
    ) { innerPadding ->
        PullToRefresh(
            modifier = Modifier.fillMaxSize(),
            isRefreshing = uiState.isRefreshing,
            refreshTexts = listOf(
                stringResource(R.string.refresh_pulling),
                stringResource(R.string.refresh_release),
                stringResource(R.string.refresh_refresh),
                stringResource(R.string.refresh_complete)
            ),
            onRefresh = viewModel::refresh,
            contentPadding = innerPadding
        ) {
            FolkOnlineModuleList(
                state = uiState.listState,
                modules = uiState.modules,
                contentPadding = innerPadding,
                backdrop = backdrop,
                listState = listState,
                scrollBehavior = scrollBehavior,
                onRetry = viewModel::refresh,
                onInstall = { module -> scope.launch { install(module) } }
            )
        }
    }

    ModuleDownloadProgressHost(downloadTask) { downloadHandle?.cancel() }
}

@Composable
private fun FolkOnlineModuleList(
    state: FolkOnlineListState,
    modules: List<FolkOnlineModule>,
    contentPadding: PaddingValues,
    backdrop: LayerBackdrop?,
    listState: LazyListState,
    scrollBehavior: ScrollBehavior,
    onRetry: () -> Unit,
    onInstall: (FolkOnlineModule) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .withBackdrop(backdrop)
            .overScrollVertical()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        state = listState,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 16.dp,
            bottom = 32.dp,
            start = 16.dp,
            end = 16.dp
        )
    ) {
        when (state) {
            FolkOnlineListState.LOADING -> item {
                Box(modifier = Modifier.fillParentMaxSize())
            }

            FolkOnlineListState.ERROR -> item {
                Box(
                    modifier = Modifier.fillParentMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.online_load_failed),
                            textAlign = TextAlign.Center
                        )
                        TextButton(
                            text = stringResource(R.string.online_retry),
                            onClick = onRetry
                        )
                    }
                }
            }

            FolkOnlineListState.EMPTY -> item {
                Box(
                    modifier = Modifier.fillParentMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.online_empty),
                        textAlign = TextAlign.Center
                    )
                }
            }

            FolkOnlineListState.CONTENT -> items(
                modules,
                key = { "${it.kpm}:${it.id}" }
            ) { module ->
                FolkOnlineModuleItem(
                    module = module,
                    onInstall = { onInstall(module) }
                )
            }
        }
    }
}

@Composable
private fun FolkOnlineModuleItem(
    module: FolkOnlineModule,
    onInstall: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = module.name,
                        fontSize = 17.sp,
                        fontWeight = FontWeight(550),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (module.version.isNotBlank()) {
                        Text(
                            text = "Version: ${module.version}",
                            fontSize = 12.sp,
                            color = colorScheme.onSurfaceVariantSummary
                        )
                    }
                    if (module.kpm && module.parameter.isNotBlank()) {
                        val argsLabel = when (module.parameter) {
                            "1" -> stringResource(R.string.folk_args_control)
                            "0" -> stringResource(R.string.folk_args_nocontrol)
                            else -> module.parameter
                        }
                        Text(
                            text = stringResource(R.string.folk_module_args, argsLabel),
                            fontSize = 12.sp,
                            color = colorScheme.onSurfaceVariantSummary
                        )
                    }
                }

                IconButton(onClick = onInstall) {
                    Icon(
                        imageVector = MiuixIcons.Download,
                        contentDescription = stringResource(R.string.online_install),
                        tint = colorScheme.onSurface
                    )
                }
            }

            if (module.description.isNotBlank()) {
                Text(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 16.dp),
                    text = module.description,
                    fontSize = 14.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
