package io.github.willowgslf.myblog.ui

import android.app.Application
import android.app.DownloadManager
import android.content.Context
import android.os.Build
import android.os.Environment
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.willowgslf.myblog.data.BlogApi
import io.github.willowgslf.myblog.data.UpdateInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class UpdateUiState(
    val checking: Boolean = false,
    val info: UpdateInfo? = null,
    val downloading: Boolean = false,
    val progress: Int = 0,
    val downloadedFile: File? = null,
    val message: String? = null,
    val manualMessage: String? = null,
)

class UpdateViewModel(app: Application) : AndroidViewModel(app) {
    var state by mutableStateOf(UpdateUiState())
        private set

    private val downloadManager =
        app.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    fun checkUpdate(manual: Boolean) {
        if (state.checking || state.downloading) return

        state = state.copy(
            checking = true,
            message = null,
            manualMessage = null,
            downloadedFile = null,
        )

        viewModelScope.launch {
            try {
                val info = withContext(Dispatchers.IO) { BlogApi.fetchUpdateInfo() }
                val currentCode = currentVersionCode()
                state = if (info.versionCode > currentCode) {
                    state.copy(checking = false, info = info)
                } else {
                    state.copy(
                        checking = false,
                        info = null,
                        manualMessage = if (manual) "当前已是最新版（$currentCode）" else null,
                    )
                }
            } catch (error: Throwable) {
                state = state.copy(
                    checking = false,
                    info = null,
                    message = if (manual) {
                        error.message ?: "更新检查失败，请稍后重试。"
                    } else {
                        null
                    },
                )
            }
        }
    }

    fun startDownload() {
        val info = state.info ?: return
        if (state.downloading) return

        viewModelScope.launch {
            try {
                val file = targetFile(info.version)
                withContext(Dispatchers.IO) {
                    file.parentFile?.mkdirs()
                    if (file.exists()) file.delete()
                }

                val request = DownloadManager.Request(android.net.Uri.parse(info.apkUrl)).apply {
                    setTitle("willowLX博客 ${info.version}")
                    setDescription("正在下载更新安装包")
                    setMimeType("application/vnd.android.package-archive")
                    setDestinationInExternalFilesDir(
                        getApplication(),
                        Environment.DIRECTORY_DOWNLOADS,
                        file.name,
                    )
                    setAllowedNetworkTypes(
                        DownloadManager.Request.NETWORK_WIFI or
                            DownloadManager.Request.NETWORK_MOBILE,
                    )
                    setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
                }

                val id = downloadManager.enqueue(request)
                state = state.copy(
                    downloading = true,
                    progress = 0,
                    downloadedFile = null,
                    message = null,
                )

                pollDownload(id, file)
            } catch (error: Throwable) {
                state = state.copy(
                    downloading = false,
                    message = error.message ?: "下载启动失败，请稍后重试。",
                )
            }
        }
    }

    private suspend fun pollDownload(id: Long, file: File) {
        while (viewModelScope.isActive) {
            val snapshot = queryDownload(id)
            when (snapshot.status) {
                DownloadManager.STATUS_SUCCESSFUL -> {
                    val validFile = withContext(Dispatchers.IO) {
                        file.takeIf { it.exists() && it.length() > 0L }
                    }
                    state = if (validFile != null) {
                        state.copy(
                            downloading = false,
                            progress = 100,
                            downloadedFile = validFile,
                        )
                    } else {
                        state.copy(
                            downloading = false,
                            message = "安装包下载不完整，请重新下载。",
                        )
                    }
                    return
                }

                DownloadManager.STATUS_FAILED -> {
                    state = state.copy(
                        downloading = false,
                        message = "下载失败：${downloadErrorText(snapshot.reason)}",
                    )
                    return
                }

                else -> {
                    val progress = if (snapshot.totalBytes > 0L) {
                        ((snapshot.downloadedBytes * 100L) / snapshot.totalBytes)
                            .toInt()
                            .coerceIn(0, 99)
                    } else {
                        0
                    }
                    state = state.copy(progress = progress)
                }
            }

            delay(800L)
        }
    }

    private fun queryDownload(id: Long): DownloadSnapshot {
        return runCatching {
            downloadManager.query(DownloadManager.Query().setFilterById(id)).use { cursor ->
                if (!cursor.moveToFirst()) {
                    return DownloadSnapshot(DownloadManager.STATUS_PENDING, 0L, 0L, 0)
                }

                fun longColumn(name: String): Long {
                    val index = cursor.getColumnIndex(name)
                    return if (index >= 0) cursor.getLong(index) else 0L
                }

                fun intColumn(name: String): Int {
                    val index = cursor.getColumnIndex(name)
                    return if (index >= 0) cursor.getInt(index) else 0
                }

                DownloadSnapshot(
                    status = intColumn(DownloadManager.COLUMN_STATUS),
                    downloadedBytes = longColumn(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR),
                    totalBytes = longColumn(DownloadManager.COLUMN_TOTAL_SIZE_BYTES),
                    reason = intColumn(DownloadManager.COLUMN_REASON),
                )
            }
        }.getOrDefault(DownloadSnapshot(DownloadManager.STATUS_PAUSED, 0L, 0L, 0))
    }

    fun targetFile(version: String): File {
        val safeVersion = version.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val dir = getApplication<Application>()
            .getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        return File(dir, "willow-blog-$safeVersion.apk")
    }

    fun clearMessage() {
        state = state.copy(message = null, manualMessage = null)
    }

    fun dismissUpdate() {
        if (state.downloading) return
        state = state.copy(info = null, downloadedFile = null, progress = 0)
    }

    private fun currentVersionCode(): Int {
        val packageInfo = getApplication<Application>().packageManager
            .getPackageInfo(getApplication<Application>().packageName, 0)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode.toInt()
        } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode
        }
    }

    private fun downloadErrorText(reason: Int): String = when (reason) {
        DownloadManager.ERROR_FILE_ERROR -> "存储写入失败"
        DownloadManager.ERROR_UNHANDLED_HTTP_CODE -> "下载地址响应异常"
        DownloadManager.ERROR_HTTP_DATA_ERROR -> "网络传输中断"
        DownloadManager.ERROR_TOO_MANY_REDIRECTS -> "下载重定向过多"
        DownloadManager.ERROR_INSUFFICIENT_SPACE -> "手机存储空间不足"
        DownloadManager.ERROR_DEVICE_NOT_FOUND -> "存储设备不可用"
        DownloadManager.ERROR_CANNOT_RESUME -> "下载任务无法续传"
        DownloadManager.ERROR_FILE_ALREADY_EXISTS -> "本地已有同名文件，请重试"
        else -> "系统下载器错误码 $reason"
    }

    private data class DownloadSnapshot(
        val status: Int,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val reason: Int,
    )
}
