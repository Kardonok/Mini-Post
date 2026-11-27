package com.miniapp.network

import com.miniapp.network.response_structure.Comment
import com.miniapp.network.response_structure.Post
import com.miniapp.network.response_structure.User
import io.ktor.client.call.body
import io.ktor.client.request.get
import jakarta.inject.Inject
import jakarta.inject.Singleton

@Singleton
class Scraper @Inject constructor() : ScraperBase() {

    suspend fun getAllPosts(): List<Post> {
        val url = "$BASE_URL/posts"
        return client.get(url).body()
    }

    suspend fun getPost(postId: Int): Post {
        val url = "$BASE_URL/posts/$postId"
        return client.get(url).body()
    }

    suspend fun getAllComments(postId: Int): List<Comment> {
        val url = "$BASE_URL/posts/$postId/comments"
        return client.get(url).body()
    }

    suspend fun getAllUsers(): List<User> {
        val url = "$BASE_URL/users"
        return client.get(url).body()
    }

    suspend fun getUser(userId: Int): User {
        val url = "$BASE_URL/users/$userId"
        return client.get(url).body()
    }

    companion object {
        private const val BASE_URL = "https://jsonplaceholder.typicode.com"
    }
}
