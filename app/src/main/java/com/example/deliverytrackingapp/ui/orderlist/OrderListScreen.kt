package com.example.deliverytrackingapp.ui.orderlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.deliverytrackingapp.domain.model.Order
import com.example.deliverytrackingapp.domain.model.OrderStatus

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */
internal data class StatusColors(
    val containerColor: Color,
    val selectedContainerColor: Color,
    val labelColor: Color,
    val selectedLabelColor: Color
)

@Composable
fun OrderListScreen(
    viewModel: OrderListViewModel,
    onOrderClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadOrders("cust_a7f3d2e1")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        Text(
            text = "My Orders",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp)
        )

        SearchBar(
            query = state.searchQuery,
            onQueryChange = viewModel::onSearchQueryChange,
            onClearClick = viewModel::clearSearch,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        StatusFilterRow(
            selectedStatus = state.selectedStatus,
            onStatusSelected = { status ->
                viewModel.loadOrders("cust_a7f3d2e1", status)
            },
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (state.searchQuery.isNotEmpty()) {
            Text(
                text = "${state.filteredOrders.size} result${if (state.filteredOrders.size != 1) "s" else ""} found",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                state.error != null -> {
                    ErrorState(
                        message = state.error ?: "Unknown error",
                        onRetry = { viewModel.loadOrders("cust_a7f3d2e1", state.selectedStatus) },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                state.filteredOrders.isEmpty() -> {
                    EmptyState(
                        isSearching = state.searchQuery.isNotEmpty(),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    OrderList(
                        orders = state.filteredOrders,
                        searchQuery = state.searchQuery,
                        onOrderClick = onOrderClick
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text("Search by order ID...") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = Color.Gray
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClearClick) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = Color.Gray
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = Color.White,
            focusedContainerColor = Color.White,
            unfocusedBorderColor = Color(0xFFE0E0E0),
            focusedBorderColor = Color(0xFF1976D2)
        )
    )
}

@Composable
private fun OrderList(
    orders: List<Order>,
    searchQuery: String,
    onOrderClick: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(orders.size, key = { orders[it].id }) { index ->
            OrderCard(
                order = orders[index],
                searchQuery = searchQuery,
                onClick = { onOrderClick(orders[index].id) }
            )
        }
    }
}

@Composable
private fun OrderCard(
    order: Order,
    searchQuery: String = "",
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = "Order #${order.id.take(8)}",
                    highlight = searchQuery,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatDate(order.updatedAt),
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            StatusBadge(status = order.status)
        }
    }
}

@Composable
private fun HighlightedText(
    text: String,
    highlight: String,
    fontSize: TextUnit = 16.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    modifier: Modifier = Modifier
) {
    if (highlight.isBlank()) {
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = fontWeight,
            modifier = modifier
        )
    } else {
        val annotatedString = buildAnnotatedString {
            val startIndex = text.indexOf(highlight, ignoreCase = true)
            if (startIndex != -1) {
                append(text.substring(0, startIndex))
                withStyle(
                    style = SpanStyle(
                        background = Color(0xFFFFEB3B),
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(text.substring(startIndex, startIndex + highlight.length))
                }
                append(text.substring(startIndex + highlight.length))
            } else {
                append(text)
            }
        }

        Text(
            text = annotatedString,
            fontSize = fontSize,
            fontWeight = fontWeight,
            modifier = modifier
        )
    }
}

@Composable
private fun EmptyState(
    isSearching: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (isSearching) "🔍" else "📦",
            fontSize = 64.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (isSearching) "No results found" else "No orders found",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = if (isSearching) "Try a different search term" else "Try selecting a different filter",
            fontSize = 14.sp,
            color = Color.Gray
        )
    }
}


@Composable
private fun StatusFilterRow(
    selectedStatus: OrderStatus?,
    onStatusSelected: (OrderStatus?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selectedStatus == null,
                onClick = { onStatusSelected(null) },
                label = { Text("All") },
                enabled = true,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFF212121),
                    selectedLabelColor = Color.White,
                    containerColor = Color.White,
                    labelColor = Color(0xFF757575)
                ),
                border = FilterChipDefaults.filterChipBorder(
                    borderColor = if (selectedStatus == null) Color.Transparent else Color(0xFFE0E0E0),
                    selectedBorderColor = Color.Transparent,
                    borderWidth = 1.dp,
                    enabled = true,
                    selected = selectedStatus == null
                )
            )
        }

        items(OrderStatus.entries.size) { index ->
            val status = OrderStatus.entries[index]
            val isSelected = selectedStatus == status

            val (containerColor, selectedContainerColor, labelColor, selectedLabelColor) = when (status) {
                OrderStatus.PENDING -> StatusColors(
                    containerColor = Color(0xFFFFF3E0),
                    selectedContainerColor = Color(0xFFFF6F00),
                    labelColor = Color(0xFFFF6F00),
                    selectedLabelColor = Color.White
                )
                OrderStatus.IN_TRANSIT -> StatusColors(
                    containerColor = Color(0xFFE3F2FD),
                    selectedContainerColor = Color(0xFF1976D2),
                    labelColor = Color(0xFF1976D2),
                    selectedLabelColor = Color.White
                )
                OrderStatus.DELIVERED -> StatusColors(
                    containerColor = Color(0xFFE8F5E9),
                    selectedContainerColor = Color(0xFF388E3C),
                    labelColor = Color(0xFF388E3C),
                    selectedLabelColor = Color.White
                )
            }

            FilterChip(
                selected = isSelected,
                onClick = { onStatusSelected(status) },
                label = {
                    Text(
                        text = status.name.replace("_", " "),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                enabled = true,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = containerColor,
                    selectedContainerColor = selectedContainerColor,
                    labelColor = labelColor,
                    selectedLabelColor = selectedLabelColor
                ),
                border = FilterChipDefaults.filterChipBorder(
                    borderColor = Color.Transparent,
                    selectedBorderColor = Color.Transparent,
                    enabled = true,
                    selected = isSelected
                )
            )
        }
    }
}

@Composable
private fun StatusBadge(status: OrderStatus) {
    val (backgroundColor, textColor) = when (status) {
        OrderStatus.PENDING -> Color(0xFFFFF3E0) to Color(0xFFFF6F00)
        OrderStatus.IN_TRANSIT -> Color(0xFFE3F2FD) to Color(0xFF1976D2)
        OrderStatus.DELIVERED -> Color(0xFFE8F5E9) to Color(0xFF388E3C)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor
    ) {
        Text(
            text = status.name.replace("_", " "),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = textColor
        )
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "⚠️",
            fontSize = 64.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Something went wrong",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = message,
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

private fun formatDate(dateString: String): String {
    return try {
        val parts = dateString.split("T")
        parts[0] + " " + parts[1].take(5)
    } catch (e: Exception) {
        dateString
    }
}
