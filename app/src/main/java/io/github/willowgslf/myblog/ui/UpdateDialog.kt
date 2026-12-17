package io.github.willowgslf.myblog.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.willowgslf.myblog.update.ApkInstaller
import java.io.File

@Composable
fun UpdateHost(
    state: UpdateUiState,
    onStartDownload: () -> Unit,
    onDismiss: () -> Unit,
    onClearMessage: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var canInstall by remember {
        mutableStateOf(ApkInstaller.canRequestInstallPackages(context))
    }

    LaunchedEffect(state.manualMessage) {
        state.manualMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            onClearMessage()
        }
    }

    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canInstall = ApkInstaller.canRequestInstallPackages(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val info = state.info
    val downloadedFile = state.downloadedFile
    val errorMessage = state.message

    if (info == null && downloadedFile == null && errorMessage == null) return

    val title = when {
        downloadedFile != null -> "安装包已下载"
        state.downloading -> "正在下载更新"
        errorMessage != null && info == null -> "更新检查失败"
        errorMessage != null -> "更新下载失败"
        else -> "发现新版本 ${info?.version.orEmpty()}"
    }

    AlertDialog(
        onDismissRequest = {
            if (!state.downloading) onDismiss()
        },
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (downloadedFile != null) {
                    Text("安装包已经下载完成。点击“立即安装”后，系统会弹出覆盖安装确认。")
                    Text(fileSizeText(downloadedFile.length()))
                } else if (state.downloading) {
                    LinearProgressIndicator(
                        progress = { state.progress / 100f },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text("${state.progress}%，下载期间可以留在本页面，也可以查看系统通知栏进度。")
                    UpdateChangelog(info?.changelog.orEmpty())
                } else if (errorMessage != null) {
                    Text(errorMessage)
                    UpdateChangelog(info?.changelog.orEmpty())
                } else if (info != null) {
                    if (info.releasedAt.isNotBlank()) {
                        Text("发布时间：${info.releasedAt}")
                    }
                    if (info.size > 0L) {
                        Text("安装包大小：${fileSizeText(info.size)}")
                    }
                    UpdateChangelog(info.changelog)
                }
            }
        },
        confirmButton = {
            when {
                downloadedFile != null -> TextButton(onClick = {
                    if (!ApkInstaller.canRequestInstallPackages(context)) {
                        ApkInstaller.openInstallPermissionSettings(context)
                        Toast.makeText(
                            context,
                            "请先允许安装未知应用，返回后再次点击安装。",
                            Toast.LENGTH_LONG,
                        ).show()
                    } else if (!ApkInstaller.install(context, downloadedFile)) {
                        Toast.makeText(context, "无法调起系统安装器，请重试。", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text("立即安装")
                }

                state.downloading -> TextButton(onClick = {}, enabled = false) {
                    Text("下载中 ${state.progress}%")
                }

                errorMessage != null && info != null -> TextButton(onClick = onStartDownload) {
                    Text("重新下载")
                }

                info != null -> TextButton(onClick = onStartDownload) {
                    Text("下载并安装")
                }

                else -> TextButton(onClick = onClearMessage) {
                    Text("知道了")
                }
            }
        },
        dismissButton = {
            if (!state.downloading && info?.force != true) {
                TextButton(onClick = {
                    if (errorMessage != null && info == null) {
                        onClearMessage()
                    } else {
                        onDismiss()
                    }
                }) {
                    Text("稍后")
                }
            }
        },
    )
}

@Composable
private fun UpdateChangelog(items: List<String>) {
    if (items.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("更新日志", fontWeight = FontWeight.SemiBold)
        items.forEach { item ->
            Text("· $item")
        }
    }
}

private fun fileSizeText(bytes: Long): String {
    if (bytes <= 0L) return "大小未知"
    val mb = bytes / 1024.0 / 1024.0
    return if (mb >= 1024.0) {
        String.format("%.2f GB", mb / 1024.0)
    } else {
        String.format("%.1f MB", mb)
    }
}
