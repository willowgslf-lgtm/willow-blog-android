package io.github.willowgslf.myblog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun CategoriesScreen(
    viewModel: BlogViewModel,
    onPickCategory: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val data = viewModel.listState.data

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(onClick = { onPickCategory(null) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("全部文章", fontWeight = FontWeight.Bold)
                    Text(
                        "按时间倒序浏览所有公开内容",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }

        item {
            Text(
                "分类",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        items(data?.categories.orEmpty(), key = { "category-${it.name}" }) { category ->
            Card(
                onClick = { onPickCategory(category.name) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    "${category.name} · ${category.count} 篇",
                    modifier = Modifier.padding(16.dp),
                )
            }
        }

        item {
            Text(
                "标签",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 12.dp),
            )
        }

        items(data?.tags.orEmpty(), key = { "tag-${it.name}" }) { tag ->
            Card(
                onClick = {
                    viewModel.query = tag.name
                    onPickCategory(null)
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    "#${tag.name} · ${tag.count}",
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}
