package com.example.deliverytrackingapp.data.repository

import com.example.deliverytrackingapp.data.model.response.toDomain
import com.example.deliverytrackingapp.data.remote.OrderApi
import com.example.deliverytrackingapp.domain.model.Order
import com.example.deliverytrackingapp.domain.model.OrderStatus
import com.example.deliverytrackingapp.domain.repository.OrderRepository
import com.example.deliverytrackingapp.util.Logger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */
class OrderRepositoryImpl(
    private val api: OrderApi,
    private val logger: Logger
) : OrderRepository {

    companion object {
        private const val TAG = "OrderRepository"
    }

    override fun getOrders(
        customerId: String,
        status: OrderStatus?
    ): Flow<List<Order>> = flow {
        logger.d(TAG, "getOrders() called - customerId: $customerId, status: $status")

        val response = api.getOrders(customerId)
        logger.d(TAG, "API response received - ${response.size} orders")

        val orders = response.map { dto ->
            logger.d(TAG, "Mapping DTO: ${dto.id}, status: ${dto.status}")
            dto.toDomain()
        }

        val filteredOrders = if (status != null) {
            logger.d(TAG, "Filtering orders by status: $status")
            orders.filter { it.status == status }.also {
                logger.d(TAG, "Filtered result: ${it.size} orders")
            }
        } else {
            logger.d(TAG, "No status filter applied")
            orders
        }

        logger.d(TAG, "Emitting ${filteredOrders.size} orders")
        val sortedOrders = filteredOrders.sortedByDescending { it.updatedAt }
        emit(sortedOrders)
    }.onStart {
        logger.d(TAG, "Flow started for getOrders")
    }.catch { e ->
        logger.e(TAG, "Error in getOrders: ${e.message}")
        throw e
    }

    override fun getOrderDetails(orderId: String): Flow<Order> = flow {
        logger.d(TAG, "getOrderDetails() called - orderId: $orderId")

        val response = api.getOrderDetails(orderId)
        logger.d(TAG, "Order details received - id: ${response.id}, status: ${response.status}")

        val order = response.toDomain()
        logger.d(TAG, "Order mapped to domain - ${order.id}")

        emit(order)
    }.onStart {
        logger.d(TAG, "Flow started for getOrderDetails")
    }.catch { e ->
        logger.e(TAG, "Error in getOrderDetails: ${e.message}")
        throw e
    }
}
