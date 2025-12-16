package com.example.deliverytrackingapp.domain.usecase

import com.example.deliverytrackingapp.domain.repository.OrderRepository
import com.example.deliverytrackingapp.domain.model.Order
import kotlinx.coroutines.flow.Flow

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */
class GetOrderDetailsUseCase(
    private val repository: OrderRepository
) {
    operator fun invoke(orderId: String): Flow<Order> =
        repository.getOrderDetails(orderId)
}