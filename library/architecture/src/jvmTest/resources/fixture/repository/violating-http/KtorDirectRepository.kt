package shop.repository

import io.ktor.client.HttpClient

class KtorDirectRepository(
    private val client: HttpClient,
)
