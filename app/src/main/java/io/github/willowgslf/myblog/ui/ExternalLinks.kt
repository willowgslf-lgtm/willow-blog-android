package io.github.willowgslf.myblog.ui

import android.content.Context
import android.content.Intent
import android.net.Uri

object ExternalLinks {
    private val supportedSchemes = setOf("http", "https")

    fun open(context: Context, rawUrl: String): Boolean {
        val url = rawUrl.trim()
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme !in supportedSchemes) return false

        val intent = Intent(Intent.ACTION_VIEW, uri)
            .addCategory(Intent.CATEGORY_BROWSABLE)

        return runCatching {
            context.startActivity(intent)
        }.isSuccess
    }
}
