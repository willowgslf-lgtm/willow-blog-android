package io.github.willowgslf.myblog.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.willowgslf.myblog.data.BlogRepository
import io.github.willowgslf.myblog.data.PostDetail
import io.github.willowgslf.myblog.data.PostsResponse
import kotlinx.coroutines.launch

data class ListUiState(
    val loading: Boolean = true,
    val data: PostsResponse? = null,
    val error: String? = null,
)

data class DetailUiState(
    val loading: Boolean = true,
    val post: PostDetail? = null,
    val error: String? = null,
)

class BlogViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = BlogRepository(app.filesDir)

    var listState by mutableStateOf(ListUiState())
        private set

    var detailState by mutableStateOf<DetailUiState?>(null)
        private set

    var query by mutableStateOf("")
    var selectedCategory by mutableStateOf<String?>(null)

    init {
        refreshPosts()
    }

    fun refreshPosts() {
        listState = listState.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                listState = ListUiState(loading = false, data = repository.getPosts())
            } catch (error: Throwable) {
                listState = ListUiState(
                    loading = false,
                    error = error.message ?: "文章加载失败，请检查网络后重试。"
                )
            }
        }
    }

    fun openPost(id: String) {
        detailState = DetailUiState(loading = true)
        viewModelScope.launch {
            try {
                detailState = DetailUiState(loading = false, post = repository.getPost(id))
            } catch (error: Throwable) {
                detailState = DetailUiState(
                    loading = false,
                    error = error.message ?: "正文加载失败，请稍后重试。"
                )
            }
        }
    }

    fun closePost() {
        detailState = null
    }

    fun selectCategory(category: String?) {
        selectedCategory = category
    }
}
