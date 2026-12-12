package shop.repository

import kotlinx.coroutines.flow.Flow

interface InventoryRepository {
    val stock: Flow<Int>
}
