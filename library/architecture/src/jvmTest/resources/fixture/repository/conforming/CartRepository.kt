package shop.repository

import com.github.michaelbull.result.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

sealed interface CartError {
    data object NotFound : CartError
}

interface CartRepository {
    val items: StateFlow<List<String>>

    fun total(): Flow<Int>

    suspend fun find(id: String): Result<String, CartError>

    suspend fun add(id: String)

    suspend fun clearAll(): Unit
}
