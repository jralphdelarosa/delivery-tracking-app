package com.example.deliverytrackingapp.ui.orderlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.deliverytrackingapp.domain.model.AppError
import com.example.deliverytrackingapp.domain.model.Order
import com.example.deliverytrackingapp.domain.model.OrderStatus
import com.example.deliverytrackingapp.domain.usecase.GetOrdersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */
class OrderListViewModel(
    private val getOrdersUseCase: GetOrdersUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderListUiState())
    val uiState: StateFlow<OrderListUiState> = _uiState.asStateFlow()

    fun loadOrders(customerId: String, status: OrderStatus? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            getOrdersUseCase(customerId, status)
                .catch { e ->
                    val error = (e as? AppError) ?: AppError.Unknown
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message
                        )
                    }
                }
                .collect { orders ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            orders = orders,
                            filteredOrders = filterOrders(orders, it.searchQuery),
                            selectedStatus = status,
                            error = null
                        )
                    }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update {
            it.copy(
                searchQuery = query,
                filteredOrders = filterOrders(it.orders, query)
            )
        }
    }

    fun clearSearch() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                filteredOrders = it.orders
            )
        }
    }

    private fun filterOrders(orders: List<Order>, query: String): List<Order> {
        if (query.isBlank()) return orders

        return orders.filter { order ->
            order.id.contains(query, ignoreCase = true)
        }
    }
}
