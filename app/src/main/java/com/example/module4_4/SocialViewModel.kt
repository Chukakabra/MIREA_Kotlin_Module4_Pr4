package com.example.module4_4

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SocialViewModel(
    private val repository: SocialRepository
) : ViewModel() {

    private val _posts = MutableStateFlow<List<PostWithDetails>>(emptyList())
    val posts: StateFlow<List<PostWithDetails>> = _posts.asStateFlow()

    var isLoading by mutableStateOf(false)
        private set

    private var refreshJob: Job? = null

    init {
        loadFeed()
    }

    fun loadFeed() {
        refreshJob?.cancel()

        refreshJob = viewModelScope.launch {
            isLoading = true
            _posts.value = emptyList()

            try {
                val posts = repository.loadPosts()

                val initialPosts = posts.map { post ->
                    PostWithDetails(
                        post = post,
                        avatarState = LoadState.Loading,
                        commentsState = LoadState.Loading
                    )
                }
                _posts.value = initialPosts

                coroutineScope {
                    posts.forEachIndexed { index, post ->
                        launch {
                            loadPostDetails(index, post)
                        }
                    }
                }
            } catch (e: CancellationException) {
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    private suspend fun loadPostDetails(index: Int, post: Post) {
        supervisorScope {
            val avatarDeferred = async {
                try {
                    val avatar = repository.loadAvatar(post.avatarUrl)
                    LoadState.Success(avatar)
                } catch (e: Exception) {
                    LoadState.Error("Ошибка аватара: ${e.message}")
                }
            }

            val commentsDeferred = async {
                try {
                    val comments = repository.loadCommentsForPost(post.id)
                    LoadState.Success(comments)
                } catch (e: Exception) {
                    LoadState.Error("Ошибка комментариев: ${e.message}")
                }
            }

            val results = awaitAll(avatarDeferred, commentsDeferred)

            val currentList = _posts.value.toMutableList()
            currentList[index] = currentList[index].copy(
                avatarState = results[0] as LoadState<String>,
                commentsState = results[1] as LoadState<List<Comment>>
            )
            _posts.value = currentList
        }
    }

    fun refreshFeed() {
        loadFeed()
    }

    override fun onCleared() {
        refreshJob?.cancel()
        super.onCleared()
    }
}