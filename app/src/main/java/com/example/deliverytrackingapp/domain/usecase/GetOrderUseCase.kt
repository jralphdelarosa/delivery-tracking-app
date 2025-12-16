package com.example.deliverytrackingapp.domain.usecase

import com.example.deliverytrackingapp.domain.repository.OrderRepository
import com.example.deliverytrackingapp.domain.model.Order
import com.example.deliverytrackingapp.domain.model.OrderStatus
import kotlinx.coroutines.flow.Flow

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */
class GetOrdersUseCase(
    private val repository: OrderRepository
) {
    operator fun invoke(
        customerId: String,
        status: OrderStatus? = null
    ): Flow<List<Order>> =
        repository.getOrders(customerId, status)
}