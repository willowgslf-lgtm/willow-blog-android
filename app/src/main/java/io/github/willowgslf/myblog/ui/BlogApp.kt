package io.github.willowgslf.myblog.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

private enum class MainTab(val label: String) {
    HOME("文章"),
    CATEGORIES("分类"),
    ABOUT("关于"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlogApp(
    viewModel: BlogViewModel = viewModel(),
    updateViewModel: UpdateViewModel = viewModel(),
) {
    var tabName by rememberSaveable { mutableStateOf(MainTab.HOME.name) }

    LaunchedEffect(Unit) {
        updateViewModel.checkUpdate(manual = false)
    }
    val tab = runCatching { MainTab.valueOf(tabName) }.getOrDefault(MainTab.HOME)
    val detail = viewModel.detailState

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = detail?.post?.title ?: "willowLX的博客",
                        maxLines = 1,
                    )
                },
                navigationIcon = {
                    if (detail != null) {
                        IconButton(onClick = viewModel::closePost) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (detail == null) {
                NavigationBar {
                    NavigationBarItem(
                        selected = tab == MainTab.HOME,
                        onClick = { tabName = MainTab.HOME.name },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text(MainTab.HOME.label) },
                    )
                    NavigationBarItem(
                        selected = tab == MainTab.CATEGORIES,
                        onClick = { tabName = MainTab.CATEGORIES.name },
                        icon = { Icon(Icons.Default.Category, contentDescription = null) },
                        label = { Text(MainTab.CATEGORIES.label) },
                    )
                    NavigationBarItem(
                        selected = tab == MainTab.ABOUT,
                        onClick = { tabName = MainTab.ABOUT.name },
                        icon = { Icon(Icons.Default.Info, contentDescription = null) },
                        label = { Text(MainTab.ABOUT.label) },
                    )
                }
            }
        },
    ) { padding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(padding)

        if (detail != null) {
            PostDetailScreen(
                state = detail,
                onRetry = {
                    val id = detail.post?.id
                    if (id != null) viewModel.openPost(id)
                },
                modifier = modifier,
            )
        } else {
            when (tab) {
                MainTab.HOME -> HomeScreen(
                    viewModel = viewModel,
                    onOpenPost = viewModel::openPost,
                    modifier = modifier,
                )

                MainTab.CATEGORIES -> CategoriesScreen(
                    viewModel = viewModel,
                    onPickCategory = {
                        viewModel.selectCategory(it)
                        tabName = MainTab.HOME.name
                    },
                    modifier = modifier,
                )

                MainTab.ABOUT -> AboutScreen(
                    onCheckUpdate = { updateViewModel.checkUpdate(manual = true) },
                    checkingUpdate = updateViewModel.state.checking,
                    modifier = modifier,
                )
            }
        }

        UpdateHost(
            state = updateViewModel.state,
            onStartDownload = updateViewModel::startDownload,
            onDismiss = updateViewModel::dismissUpdate,
            onClearMessage = updateViewModel::clearMessage,
        )
    }
}
