package counter.core.data.service

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO

class SelfConstructingApiService {
    private val client = HttpClient(CIO)
}
