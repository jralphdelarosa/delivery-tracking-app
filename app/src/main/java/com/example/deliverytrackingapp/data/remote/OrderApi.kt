package com.example.deliverytrackingapp.data.remote

import com.example.deliverytrackingapp.data.model.response.OrderResponse

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */
interface OrderApi {
    suspend fun getOrders(customerId: String): List<OrderResponse>
    suspend fun getOrderDetails(orderId: String): OrderResponse
}