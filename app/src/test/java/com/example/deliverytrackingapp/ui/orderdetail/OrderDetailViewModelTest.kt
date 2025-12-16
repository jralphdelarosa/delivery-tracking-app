package com.example.deliverytrackingapp.ui.orderdetail

import app.cash.turbine.test
import com.example.deliverytrackingapp.domain.model.Order
import com.example.deliverytrackingapp.domain.model.OrderStatus
import com.example.deliverytrackingapp.domain.usecase.GetOrderDetailsUseCase
import com.example.deliverytrackingapp.domain.usecase.UpdateOrderStatusUseCase
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class OrderDetailViewModelTest {

    private val getOrderDetailsUseCase: GetOrderDetailsUseCase = mockk()
    private val updateOrderStatusUseCase: UpdateOrderStatusUseCase = mockk(relaxed = true)

    private lateinit var viewModel: OrderDetailViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = OrderDetailViewModel(
            getOrderDetailsUseCase,
            updateOrderStatusUseCase
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadOrder updates uiState on success`() = runTest {
        val order = Order(
            id = "1",
            customerId = "customer1",
            status = OrderStatus.IN_TRANSIT,
            updatedAt = "2024-01-01"
        )

        coEvery {
            getOrderDetailsUseCase("1")
        } returns flowOf(order)

        viewModel.loadOrder("1")

        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.isLoading).isFalse()
            assertThat(state.order).isEqualTo(order)
            assertThat(state.error).isNull()
        }
    }
}
