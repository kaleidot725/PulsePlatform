package shop.repository

import com.github.michaelbull.result.Result

interface StringErrorRepository {
    suspend fun load(): Result<Pair<List<String>, Int>, String>
}
