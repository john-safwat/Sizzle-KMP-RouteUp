package com.route.sizzle.core.network

import androidx.compose.ui.autofill.ContentType
import io.ktor.client.HttpClient
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogBodyFilter
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.util.logging.Logger
import kotlinx.serialization.json.Json
import kotlin.io.encoding.Base64

object ApiClientFactory {

    private val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"
    val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
            })
        }

        install(Logging) {
            level = LogLevel.ALL
        }

        install(DefaultRequest) {
            url(BASE_URL)
            contentType(io.ktor.http.ContentType.Application.Json)
        }
    }

}