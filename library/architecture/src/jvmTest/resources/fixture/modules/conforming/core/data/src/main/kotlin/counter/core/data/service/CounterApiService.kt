package counter.core.data.service

import io.ktor.client.HttpClient

class CounterApiService(
    private val client: HttpClient,
)
