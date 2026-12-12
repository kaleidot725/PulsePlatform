package shop.repository

import kotlinx.coroutines.flow.Flow

interface CatalogRepository {
    val names: Flow<List<String>>
}
