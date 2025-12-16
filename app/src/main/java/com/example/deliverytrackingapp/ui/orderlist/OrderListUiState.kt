package com.example.deliverytrackingapp.ui.orderlist

import com.example.deliverytrackingapp.domain.model.Order
import com.example.deliverytrackingapp.domain.model.OrderStatus

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */
data class OrderListUiState(
    val isLoading: Boolean = false,
    val orders: List<Order> = emptyList(),
    val filteredOrders: List<Order> = emptyList(),
    val selectedStatus: OrderStatus? = null,
    val searchQuery: String = "",
    val error: String? = null
)
