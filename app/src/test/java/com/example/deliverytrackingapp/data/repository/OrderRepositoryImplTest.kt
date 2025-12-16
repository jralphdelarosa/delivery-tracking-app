package com.example.deliverytrackingapp.data.repository

import com.example.deliverytrackingapp.data.model.response.OrderResponse
import com.example.deliverytrackingapp.data.remote.OrderApi
import com.example.deliverytrackingapp.domain.model.OrderStatus
import com.example.deliverytrackingapp.util.Logger
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */

class OrderRepositoryImplTest {

    private val api: OrderApi = mockk()
    private lateinit var repository: OrderRepositoryImpl

    // Use a simple no-op logger for tests
    private val testLogger = object : Logger {
        override fun e(tag: String, msg: String) { /* no-op */ }
        override fun d(tag: String, msg: String) { /* no-op */ }
    }

    @Before
    fun setup() {
        repository = OrderRepositoryImpl(api, logger = testLogger)
    }

    @Test
    fun `getOrders filters by status and sorts by updatedAt descending`() = runTest {
        coEvery { api.getOrders("customer1") } returns listOf(
            OrderResponse(
                id = "1",
                customerId = "customer1",
                status = "DELIVERED",
                updatedAt = "2024-01-01T10:00:00"
            ),
            OrderResponse(
                id = "2",
                customerId = "customer1",
                status = "PENDING",
                updatedAt = "2024-01-02T10:00:00"
            ),
            OrderResponse(
                id = "3",
                customerId = "customer1",
                status = "DELIVERED",
                updatedAt = "2024-01-03T10:00:00"
            )
        )

        val result = repository
            .getOrders("customer1", OrderStatus.DELIVERED)
            .first()

        assertThat(result.map { it.id })
            .containsExactly("3", "1")
            .inOrder()
    }
}