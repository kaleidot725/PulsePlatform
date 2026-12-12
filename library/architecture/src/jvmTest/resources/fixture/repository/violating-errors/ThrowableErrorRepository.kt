package shop.repository

import com.github.michaelbull.result.Result

interface ThrowableErrorRepository {
    suspend fun load(): Result<String, Throwable>
}
