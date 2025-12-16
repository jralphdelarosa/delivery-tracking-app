package com.example.deliverytrackingapp.data.model.response

import com.example.deliverytrackingapp.domain.model.Order
import com.example.deliverytrackingapp.domain.model.OrderStatus
import kotlinx.serialization.Serializable

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */
@Serializable
data class OrderResponse(
    val id: String,
    val customerId: String,
    val status: String,
    val updatedAt: String
)

fun OrderResponse.toDomain(): Order {
    return Order(
        id = id,
        customerId = customerId,
        status = OrderStatus.valueOf(status),
        updatedAt = updatedAt
    )
}