package io.github.willowgslf.myblog.ui

import android.text.method.LinkMovementMethod
import android.widget.Toast
import android.widget.TextView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import io.github.willowgslf.myblog.data.BlogApi
import io.noties.markwon.AbstractMarkwonPlugin
import io.noties.markwon.Markwon
import io.noties.markwon.MarkwonConfiguration
import io.noties.markwon.ext.strikethrough.StrikethroughPlugin
import io.noties.markwon.ext.tables.TablePlugin
import io.noties.markwon.ext.tasklist.TaskListPlugin
import io.noties.markwon.image.ImagesPlugin

@Composable
fun PostDetailScreen(
    state: DetailUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        state.loading -> {
            Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        state.error != null && state.post == null -> {
            ErrorState(
                message = state.error,
                onRetry = onRetry,
                modifier = modifier.fillMaxSize(),
            )
        }

        state.post != null -> {
            val post = state.post
            val context = LocalContext.current
            val markwon = remember(context) {
                Markwon.builder(context)
                    .usePlugin(TablePlugin.create(context))
                    .usePlugin(StrikethroughPlugin.create())
                    .usePlugin(TaskListPlugin.create(context))
                    .usePlugin(ImagesPlugin.create())
                    .usePlugin(object : AbstractMarkwonPlugin() {
                        override fun configureConfiguration(builder: MarkwonConfiguration.Builder) {
                            builder.linkResolver { view, link ->
                                val opened = ExternalLinks.open(view.context, link)
                                if (!opened) {
                                    Toast.makeText(
                                        view.context,
                                        "没有找到可打开此链接的浏览器",
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                }
                            }
                        }
                    })
                    .build()
            }

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        formatBlogDate(post.pubDate),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Text(
                        "· ${post.category} · 约 ${post.readingMinutes} 分钟",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }

                if (post.tags.isNotEmpty()) {
                    Text(
                        post.tags.joinToString("  ") { "#$it" },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                HorizontalDivider()

                AndroidView(
                    modifier = Modifier.fillMaxWidth(),
                    factory = { ctx ->
                        TextView(ctx).apply {
                            // setTextIsSelectable 会替换 MovementMethod，必须在其后恢复链接点击。
                            setTextIsSelectable(true)
                            movementMethod = LinkMovementMethod.getInstance()
                            textSize = 16f
                            setLineSpacing(0f, 1.75f)
                        }
                    },
                    update = { textView ->
                        markwon.setMarkdown(textView, absolutizeBlogUrls(post.markdown))
                    },
                )

                OutlinedButton(
                    onClick = {
                        val url = BlogApi.postWebUrl(post.url)
                        if (!ExternalLinks.open(context, url)) {
                            Toast.makeText(context, "没有找到可打开原文的浏览器", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("在浏览器中打开原文")
                }
            }
        }
    }
}

private fun absolutizeBlogUrls(markdown: String): String {
    val origin = "https://willowgslf-lgtm.github.io"
    val projectBase = "/my-blog"
    val markdownLink = Regex("(!?\\[[^\\]]*\\]\\()([^)\\s]+)([^)]*\\))")

    return markdownLink.replace(markdown) { match ->
        val rawUrl = match.groupValues[2]
        val resolved = when {
            rawUrl.startsWith("http://") ||
                rawUrl.startsWith("https://") ||
                rawUrl.startsWith("data:") ||
                rawUrl.startsWith("mailto:") -> rawUrl

            rawUrl.startsWith("/my-blog/") -> "$origin$rawUrl"
            rawUrl.startsWith("/") -> "$origin$projectBase$rawUrl"
            else -> "${BlogApi.BASE_URL}$rawUrl"
        }

        match.groupValues[1] + resolved + match.groupValues[3]
    }
}
