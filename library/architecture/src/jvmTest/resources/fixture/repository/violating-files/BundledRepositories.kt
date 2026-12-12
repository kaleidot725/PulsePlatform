package shop.repository

import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    val orders: Flow<List<String>>
}

interface BillingRepository {
    val invoices: Flow<List<String>>
}
