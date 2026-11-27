package com.miniapp.network

import com.miniapp.network.response_structure.Comment
import com.miniapp.network.response_structure.Post
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import timber.log.Timber
import kotlin.coroutines.cancellation.CancellationException

data class PostWithAuthor(
    val post: Post,
    val username: String,
)

@Singleton
class Repository @Inject constructor(
    private val scraper: Scraper
) {
    suspend fun getAllPosts(): Result<List<PostWithAuthor>> {
        return safeNetCall {
            coroutineScope {
                val postsDeferred = async { scraper.getAllPosts() }
                val usersDeferred = async { scraper.getAllUsers() }

                val posts = postsDeferred.await()
                val users = usersDeferred.await().associateBy { it.id }

                posts.map { post ->
                    PostWithAuthor(
                        post = post, username = users[post.userId]?.username ?: "Unknown"
                    )
                }
            }
        }
    }

    suspend fun getAllComments(postId: Int): Result<List<Comment>> {
        return safeNetCall {
            scraper.getAllComments(postId)
        }
    }

    suspend fun getPost(postId: Int): Result<Post> {
        return safeNetCall {
            scraper.getPost(postId)
        }
    }

    private suspend fun <T> safeNetCall(
        block: suspend () -> T
    ): Result<T> {
        return try {
            Timber.d("Start network request")
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e, "Network error")
            Result.failure(e)
        }
    }
}
