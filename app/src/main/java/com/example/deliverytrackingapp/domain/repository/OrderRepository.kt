package com.example.deliverytrackingapp.domain.repository

import com.example.deliverytrackingapp.domain.model.Order
import com.example.deliverytrackingapp.domain.model.OrderStatus
import kotlinx.coroutines.flow.Flow

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */
interface OrderRepository {

    fun getOrders(
        customerId: String,
        status: OrderStatus? = null
    ): Flow<List<Order>>

    fun getOrderDetails(orderId: String): Flow<Order>
}