package com.example.deliverytrackingapp.domain.model

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */
data class Order(
    val id: String,
    val customerId: String,
    val status: OrderStatus,
    val updatedAt: String
)
