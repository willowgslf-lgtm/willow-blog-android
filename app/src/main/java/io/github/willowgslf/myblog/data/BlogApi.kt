package io.github.willowgslf.myblog.data

import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

object BlogApi {
    const val BASE_URL: String = "https://willowgslf-lgtm.github.io/my-blog/"
    const val WEB_URL: String = "https://willowgslf-lgtm.github.io/my-blog/"
    const val GITHUB_URL: String = "https://github.com/willowgslf-lgtm/my-blog"
    const val MOLAN_ARCHIVE_URL: String = "https://willowgslf-lgtm.github.io/molan-arg-archive/"
    const val ANDROID_RELEASES_URL: String =
        "https://github.com/willowgslf-lgtm/willow-blog-android/releases"
    const val ANDROID_LATEST_APK_URL: String =
        "https://github.com/willowgslf-lgtm/willow-blog-android/releases/download/latest/willow-blog-latest.apk"
    const val UPDATE_JSON_URL: String =
        "https://github.com/willowgslf-lgtm/willow-blog-android/releases/latest/download/version.json"
    const val FEEDBACK_EMAIL: String = "willogslf@gmail.com"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun listUrl(): String = "${BASE_URL}api/posts.json"

    fun detailUrl(id: String): String {
        val encoded = URLEncoder.encode(id, "UTF-8")
            .replace("+", "%20")
        return "${BASE_URL}api/posts/$encoded.json"
    }

    fun postWebUrl(path: String): String {
        if (path.isBlank()) return WEB_URL
        if (path.startsWith("http://") || path.startsWith("https://")) return path
        return WEB_URL + path.trimStart('/')
    }

    fun fetchPosts(): PostsResponse {
        return json.decodeFromString(PostsResponse.serializer(), getString(listUrl()))
    }

    fun fetchPost(id: String): PostDetail {
        return json.decodeFromString(PostDetail.serializer(), getString(detailUrl(id)))
    }

    fun fetchUpdateInfo(): UpdateInfo {
        return json.decodeFromString(UpdateInfo.serializer(), getString(UPDATE_JSON_URL))
    }

    private fun getString(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("Cache-Control", "no-cache")
            .build()

        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException("接口请求失败：HTTP ${response.code}")
            }
            return body
        }
    }
}
