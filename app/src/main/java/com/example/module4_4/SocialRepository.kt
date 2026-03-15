package com.example.module4_4

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.InputStreamReader

class SocialRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    suspend fun loadPosts(): List<Post> = withContext(Dispatchers.IO) {
        delay(800)
        try {
            val inputStream = context.assets.open("social_posts.json")
            val reader = InputStreamReader(inputStream, "UTF-8")
            val jsonString = reader.readText()
            reader.close()
            return@withContext json.decodeFromString(jsonString)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun loadCommentsForPost(postId: Int): List<Comment> = withContext(Dispatchers.IO) {
        delay(1500)
        try {
            val inputStream = context.assets.open("comments.json")
            val reader = InputStreamReader(inputStream, "UTF-8")
            val jsonString = reader.readText()
            reader.close()
            val allComments = json.decodeFromString<List<Comment>>(jsonString)
            return@withContext allComments.filter { it.postId == postId }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun loadAvatar(url: String): String = withContext(Dispatchers.IO) {
        delay(1000)
        return@withContext url
    }
}