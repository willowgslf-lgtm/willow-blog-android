package io.github.willowgslf.myblog.data

import kotlinx.serialization.Serializable

@Serializable
data class NameCount(
    val name: String,
    val count: Int = 0,
)

@Serializable
data class SiteInfo(
    val title: String = "",
    val description: String = "",
    val author: String = "",
    val basePath: String = "/",
    val webUrl: String = "",
)

@Serializable
data class PostSummary(
    val id: String,
    val title: String,
    val description: String = "",
    val pubDate: String,
    val updatedDate: String? = null,
    val category: String = "未分类",
    val tags: List<String> = emptyList(),
    val readingMinutes: Int = 1,
    val url: String = "",
)

@Serializable
data class PostsResponse(
    val version: Int = 1,
    val generatedAt: String = "",
    val site: SiteInfo = SiteInfo(),
    val categories: List<NameCount> = emptyList(),
    val tags: List<NameCount> = emptyList(),
    val posts: List<PostSummary> = emptyList(),
)

@Serializable
data class PostDetail(
    val version: Int = 1,
    val id: String,
    val title: String,
    val description: String = "",
    val pubDate: String,
    val updatedDate: String? = null,
    val category: String = "未分类",
    val tags: List<String> = emptyList(),
    val readingMinutes: Int = 1,
    val url: String = "",
    val markdown: String = "",
)
