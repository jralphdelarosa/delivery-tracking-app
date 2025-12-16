package com.example.deliverytrackingapp.di

import DeliveryTrackingApp.app.BuildConfig
import com.example.deliverytrackingapp.data.remote.OrderApi
import com.example.deliverytrackingapp.data.remote.OrderApiImpl
import com.example.deliverytrackingapp.data.repository.OrderRepositoryImpl
import com.example.deliverytrackingapp.domain.repository.OrderRepository
import com.example.deliverytrackingapp.domain.usecase.GetOrderDetailsUseCase
import com.example.deliverytrackingapp.domain.usecase.GetOrdersUseCase
import com.example.deliverytrackingapp.ui.orderdetail.OrderDetailViewModel
import com.example.deliverytrackingapp.ui.orderlist.OrderListViewModel
import com.example.deliverytrackingapp.util.AndroidLogger
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */
val appModule = module {

    // Logger
    single<com.example.deliverytrackingapp.util.Logger> { AndroidLogger() }

    // Network
    single {
        HttpClient {
            install(ContentNegotiation) {
                json()
            }

            install(Logging) {
                logger = Logger.DEFAULT
                level = LogLevel.INFO
            }

            install(HttpRequestRetry) {
                retryOnServerErrors(maxRetries = 3)
                exponentialDelay()
            }

            install(HttpTimeout) {
                requestTimeoutMillis = 15_000
                connectTimeoutMillis = 15_000
                socketTimeoutMillis = 15_000
            }

            defaultRequest {
                url(BuildConfig.BASE_URL)
            }
        }
    }

    single<OrderApi> {
        OrderApiImpl(get())
    }

    // Repository
    single<OrderRepository> {
        OrderRepositoryImpl(get(),get())
    }


    // UseCases
    factory { GetOrdersUseCase(get()) }
    factory { GetOrderDetailsUseCase(get()) }

    // ViewModels
    viewModel {
        OrderListViewModel(
            getOrdersUseCase = get()
        )
    }

    viewModel {
        OrderDetailViewModel(
            getOrderDetailsUseCase = get()
        )
    }
}