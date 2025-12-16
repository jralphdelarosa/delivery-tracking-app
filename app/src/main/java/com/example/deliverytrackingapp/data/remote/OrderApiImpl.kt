package com.example.deliverytrackingapp.data.remote

import android.util.Log
import com.example.deliverytrackingapp.data.model.response.OrderResponse
import com.example.deliverytrackingapp.domain.model.toAppError
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */

class OrderApiImpl(
    private val client: HttpClient
) : OrderApi {

    companion object {
        private const val TAG = "OrderApi"

        // Json instance for manual parsing
        private val json = Json {
            ignoreUnknownKeys = true
            isLenient = true
            prettyPrint = true
        }
    }

    override suspend fun getOrders(customerId: String): List<OrderResponse> {
        return try {
            val endPoint = "/orders"
            Log.d(TAG, "GET request to: $endPoint")

            val response: HttpResponse = client.get(endPoint) {
                parameter("customerId", customerId)
            }

            Log.d(TAG, "Response status: ${response.status}")
            Log.d(TAG, "Response content type: ${response.contentType()}")

            if (!response.status.isSuccess()) {
                val bodyText = response.bodyAsText()
                Log.e(TAG, "API returned error status: ${response.status}")
                Log.e(TAG, "Error body: $bodyText")
                throw Exception("API error: ${response.status}")
            }

            // Log the raw response body for debugging
            val bodyText = response.bodyAsText()
            Log.d(TAG, "Raw response body (full): $bodyText")
            Log.d(TAG, "Response length: ${bodyText.length} characters")

            // Parse the response using our json instance
            val orders = json.decodeFromString<List<OrderResponse>>(bodyText)
            Log.d(TAG, "Successfully parsed ${orders.size} orders")
            orders.forEach { order ->
                Log.d(TAG, "Order: id=${order.id}, customerId=${order.customerId}, status=${order.status}")
            }

            orders
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching orders: ${e.message}", e)
            throw e.toAppError()
        }
    }

    override suspend fun getOrderDetails(orderId: String): OrderResponse {
        return try {
            val endPoint = "/orders/$orderId"
            Log.d(TAG, "GET request to: $endPoint")

            val response: HttpResponse = client.get(endPoint)

            Log.d(TAG, "Response status: ${response.status}")
            Log.d(TAG, "Response content type: ${response.contentType()}")

            if (!response.status.isSuccess()) {
                val bodyText = response.bodyAsText()
                Log.e(TAG, "API returned error status: ${response.status}")
                Log.e(TAG, "Error body: $bodyText")
                throw Exception("API error: ${response.status}")
            }

            val order: OrderResponse = response.body()
            Log.d(TAG, "Successfully fetched order: ${order.id}")

            order
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching order details: ${e.message}", e)
            throw e.toAppError()
        }
    }
}

