package counter.core.data.service

import io.ktor.client.HttpClient

class MisnamedClient(
    private val client: HttpClient,
)
