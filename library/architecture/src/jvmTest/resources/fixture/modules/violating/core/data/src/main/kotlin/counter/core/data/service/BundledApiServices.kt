package counter.core.data.service

import io.ktor.client.HttpClient

class FirstApiService(private val client: HttpClient)

class SecondApiService(private val client: HttpClient)
