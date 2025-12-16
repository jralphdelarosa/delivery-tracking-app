package com.example.deliverytrackingapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.deliverytrackingapp.ui.orderdetail.OrderDetailScreen
import com.example.deliverytrackingapp.ui.orderdetail.OrderDetailViewModel
import com.example.deliverytrackingapp.ui.orderlist.OrderListScreen
import com.example.deliverytrackingapp.ui.orderlist.OrderListViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */
sealed class Screen(val route: String) {
    object OrderList : Screen("order_list")
    object OrderDetail : Screen("order_detail/{orderId}") {
        fun createRoute(orderId: String) = "order_detail/$orderId"
    }
}

@Composable
fun DeliveryNavGraph(modifier: Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.OrderList.route
    ) {
        composable(Screen.OrderList.route) {
            val viewModel: OrderListViewModel = koinViewModel()
            OrderListScreen(
                viewModel = viewModel,
                onOrderClick = { orderId ->
                    navController.navigate(Screen.OrderDetail.createRoute(orderId))
                },
                modifier = modifier
            )
        }

        composable(
            Screen.OrderDetail.route,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: return@composable
            val viewModel: OrderDetailViewModel = koinViewModel()
            OrderDetailScreen(
                viewModel = viewModel,
                orderId = orderId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}