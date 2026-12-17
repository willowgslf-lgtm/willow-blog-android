package io.github.willowgslf.myblog.data

import kotlinx.serialization.Serializable

@Serializable
data class UpdateInfo(
    val version: String,
    val versionCode: Int,
    val apkUrl: String,
    val changelog: List<String> = emptyList(),
    val releasedAt: String = "",
    val size: Long = 0L,
    val force: Boolean = false,
)
