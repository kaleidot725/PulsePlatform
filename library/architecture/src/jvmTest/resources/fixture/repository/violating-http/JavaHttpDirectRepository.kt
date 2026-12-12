package shop.repository

import java.net.http.HttpClient

class JavaHttpDirectRepository(
    private val client: HttpClient,
)
