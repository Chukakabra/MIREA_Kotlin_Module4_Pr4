package com.example.module4_4

import kotlinx.serialization.Serializable

@Serializable
data class Post(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String,
    val avatarUrl: String
)

@Serializable
data class Comment(
    val postId: Int,
    val id: Int,
    val name: String,
    val body: String
)

// Состояние загрузки для каждого поста
data class PostWithDetails(
    val post: Post,
    val avatarState: LoadState<String> = LoadState.Loading,
    val commentsState: LoadState<List<Comment>> = LoadState.Loading
)

sealed class LoadState<out T> {
    object Loading : LoadState<Nothing>()
    data class Success<T>(val data: T) : LoadState<T>()
    data class Error(val message: String) : LoadState<Nothing>()
}