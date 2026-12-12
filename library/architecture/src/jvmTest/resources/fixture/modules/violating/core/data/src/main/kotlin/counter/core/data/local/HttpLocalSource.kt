package counter.core.data.local

import io.ktor.client.HttpClient

class HttpLocalSource(
    private val client: HttpClient,
)
