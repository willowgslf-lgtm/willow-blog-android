package io.github.willowgslf.myblog.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.willowgslf.myblog.data.BlogApi

@Composable
fun AboutScreen(
    onCheckUpdate: () -> Unit,
    checkingUpdate: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    fun openUrl(url: String) {
        if (!ExternalLinks.open(context, url)) {
            Toast.makeText(context, "没有找到可打开此链接的浏览器", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendFeedback() {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:${BlogApi.FEEDBACK_EMAIL}")
            putExtra(Intent.EXTRA_SUBJECT, "willowLX 博客 App 反馈")
        }
        runCatching { context.startActivity(intent) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("willowLX博客", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "原生 Android 阅读端。文章来自博客公开接口，隐藏文章和草稿不会出现在 App 中。",
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Text("版本 1.0.2", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        item {
            Button(
                onClick = { openUrl(BlogApi.WEB_URL) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("在浏览器中打开博客")
            }
        }

        item {
            OutlinedButton(
                onClick = { openUrl(BlogApi.MOLAN_ARCHIVE_URL) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("末栏剧情档案站")
            }
        }

        item {
            Button(
                onClick = onCheckUpdate,
                enabled = !checkingUpdate,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (checkingUpdate) "正在检查更新…" else "检查应用更新")
            }
        }

        item {
            OutlinedButton(
                onClick = { openUrl(BlogApi.ANDROID_LATEST_APK_URL) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("浏览器下载最新 APK")
            }
        }

        item {
            OutlinedButton(
                onClick = { openUrl(BlogApi.ANDROID_RELEASES_URL) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("更新记录与所有版本")
            }
        }

        item {
            OutlinedButton(
                onClick = { openUrl(BlogApi.GITHUB_URL) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("博客源码仓库")
            }
        }

        item {
            OutlinedButton(
                onClick = ::sendFeedback,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("反馈邮箱：${BlogApi.FEEDBACK_EMAIL}")
            }
        }
    }
}
