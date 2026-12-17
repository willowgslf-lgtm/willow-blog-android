package io.github.willowgslf.myblog.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

class BlogRepository(private val cacheDir: File) {
    private val listCache = File(cacheDir, "posts-v1.json")

    suspend fun getPosts(): PostsResponse = withContext(Dispatchers.IO) {
        try {
            val remote = BlogApi.fetchPosts()
            listCache.writeText(BlogApi.json.encodeToString(PostsResponse.serializer(), remote))
            remote
        } catch (onlineError: Throwable) {
            if (listCache.exists()) {
                runCatching {
                    return@withContext BlogApi.json.decodeFromString(
                        PostsResponse.serializer(),
                        listCache.readText()
                    )
                }
            }
            throw onlineError
        }
    }

    suspend fun getPost(id: String): PostDetail = withContext(Dispatchers.IO) {
        val cache = detailCacheFile(id)
        try {
            val remote = BlogApi.fetchPost(id)
            cache.writeText(BlogApi.json.encodeToString(PostDetail.serializer(), remote))
            remote
        } catch (onlineError: Throwable) {
            if (cache.exists()) {
                runCatching {
                    return@withContext BlogApi.json.decodeFromString(
                        PostDetail.serializer(),
                        cache.readText()
                    )
                }
            }
            throw onlineError
        }
    }

    private fun detailCacheFile(id: String): File {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(id.toByteArray())
            .joinToString("") { "%02x".format(it) }
        return File(cacheDir, "post-$digest-v1.json")
    }
}
