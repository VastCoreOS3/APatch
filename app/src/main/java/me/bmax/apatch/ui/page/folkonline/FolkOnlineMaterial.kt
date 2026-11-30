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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
import me.bmax.apatch.util.DownloadCancelHandle
import me.bmax.apatch.util.FolkOnlineModule
import me.bmax.apatch.util.downloadToCache
import me.bmax.apatch.util.reboot

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FolkOnlineScreenMaterial(
    kpmOnly: Boolean,
    onBack: () -> Unit,
    viewModel: FolkOnlineViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val confirmDialog = rememberConfirmDialog()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val pullRefreshState = rememberPullToRefreshState()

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
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        topBar = {
            Column {
                LargeFlexibleTopAppBar(
                    title = {
                        Text(
                            text = titleText,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior
                )
                AppSearchBar(
                    query = uiState.search,
                    onQueryChange = viewModel::onSearchChange,
                    placeholder = stringResource(R.string.search_modules)
                )
            }
        }
    ) { paddingValues ->
        PullToRefreshBox(
            state = pullRefreshState,
            isRefreshing = uiState.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.fillMaxSize(),
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    modifier = Modifier
                        .padding(top = paddingValues.calculateTopPadding())
                        .align(Alignment.TopCenter),
                    state = pullRefreshState,
                    isRefreshing = uiState.isRefreshing
                )
            }
        ) {
            FolkOnlineModuleList(
                state = uiState.listState,
                modules = uiState.modules,
                topPadding = paddingValues.calculateTopPadding(),
                bottomPadding = 16.dp,
                listState = listState,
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
    topPadding: Dp,
    bottomPadding: Dp,
    listState: LazyListState,
    onRetry: () -> Unit,
    onInstall: (FolkOnlineModule) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(
            top = topPadding + 16.dp,
            bottom = bottomPadding + 16.dp,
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
                        TextButton(onClick = onRetry) {
                            Text(stringResource(R.string.online_retry))
                        }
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
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceBright
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = module.name,
                    fontSize = MaterialTheme.typography.titleMedium.fontSize,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (module.version.isNotBlank()) {
                    Text(
                        text = "Version: ${module.version}",
                        fontSize = MaterialTheme.typography.bodySmall.fontSize,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        fontSize = MaterialTheme.typography.bodySmall.fontSize,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (module.description.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = module.description,
                        fontSize = MaterialTheme.typography.bodySmall.fontSize,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            IconButton(onClick = onInstall) {
                Icon(
                    imageVector = Icons.Filled.Download,
                    contentDescription = stringResource(R.string.online_install)
                )
            }
        }
    }
}
