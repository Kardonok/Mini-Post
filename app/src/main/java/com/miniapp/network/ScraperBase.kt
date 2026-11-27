package com.miniapp.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.HttpTimeoutConfig
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

abstract class ScraperBase {
    protected val client = HttpClient(CIO) {
        expectSuccess = true

        install(ContentNegotiation) {
            json(
                json = Json {
                    ignoreUnknownKeys = true
                })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = HttpTimeoutConfig.INFINITE_TIMEOUT_MS
        }
    }

    fun closeClient() {
        client.close()
    }
}
