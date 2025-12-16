package com.example.deliverytrackingapp.ui.orderlist

import app.cash.turbine.test
import com.example.deliverytrackingapp.domain.model.AppError
import com.example.deliverytrackingapp.domain.model.Order
import com.example.deliverytrackingapp.domain.model.OrderStatus
import com.example.deliverytrackingapp.domain.usecase.GetOrdersUseCase
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class OrderListViewModelTest {

    private val getOrdersUseCase: GetOrdersUseCase = mockk()
    private lateinit var viewModel: OrderListViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = OrderListViewModel(getOrdersUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadOrders updates uiState on success`() = runTest {
        val orders = listOf(
            Order(
                id = "1",
                customerId = "customer1",
                status = OrderStatus.PENDING,
                updatedAt = "2024-01-01"
            ),
            Order(
                id = "2",
                customerId = "customer1",
                status = OrderStatus.DELIVERED,
                updatedAt = "2024-01-02"
            )
        )

        coEvery {
            getOrdersUseCase("customer1", null)
        } returns flowOf(orders)

        viewModel.loadOrders("customer1")

        viewModel.uiState.test {
            val state = awaitItem()

            assertThat(state.isLoading).isFalse()
            assertThat(state.orders).hasSize(2)
            assertThat(state.filteredOrders).hasSize(2)
            assertThat(state.error).isNull()
        }
    }

    @Test
    fun `onSearchQueryChange filters orders`() = runTest {
        val orders = listOf(
            Order("ABC123", "customer1", OrderStatus.PENDING, "2024-01-01"),
            Order("XYZ999", "customer1", OrderStatus.DELIVERED, "2024-01-02")
        )

        coEvery {
            getOrdersUseCase("customer1", null)
        } returns flowOf(orders)

        viewModel.loadOrders("customer1")
        viewModel.onSearchQueryChange("ABC")

        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.filteredOrders).hasSize(1)
            assertThat(state.filteredOrders.first().id).isEqualTo("ABC123")
        }
    }

    @Test
    fun `loadOrders sets error on failure`() = runTest {
        coEvery {
            getOrdersUseCase("customer1", null)
        } returns flow {
            throw AppError.Network
        }

        viewModel.loadOrders("customer1")

        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.isLoading).isFalse()
            assertThat(state.error).isEqualTo(AppError.Network.message)
        }
    }
}