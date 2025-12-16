package com.example.deliverytrackingapp.ui.orderdetail

import com.example.deliverytrackingapp.domain.model.Order

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */
data class OrderDetailUiState(
    val isLoading: Boolean = false,
    val order: Order? = null,
    val error: String? = null
)
