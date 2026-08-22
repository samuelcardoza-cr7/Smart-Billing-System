package com.example.smartbillingsystem1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbillingsystem1.data.repository.BillingRepository
import com.example.smartbillingsystem1.domain.model.Order
import com.example.smartbillingsystem1.domain.model.OrderWithItems
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SalesHistoryUiState(
    val orders: List<Order> = emptyList(),
    val searchQuery: String = "",
    val totalRevenue: Double = 0.0,
    val totalTaxCollected: Double = 0.0,
    val totalOrdersCount: Int = 0,
    val selectedOrder: OrderWithItems? = null,
    val isLoading: Boolean = false
)

class SalesHistoryViewModel(
    private val billingRepository: BillingRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedOrder = MutableStateFlow<OrderWithItems?>(null)
    private val _metrics = MutableStateFlow(Triple(0.0, 0.0, 0))

    init {
        refreshMetrics()
    }

    fun refreshMetrics() {
        viewModelScope.launch {
            val rev = billingRepository.getTotalRevenue()
            val tax = billingRepository.getTotalTaxCollected()
            val count = billingRepository.getTotalOrdersCount()
            _metrics.value = Triple(rev, tax, count)
        }
    }

    val uiState: StateFlow<SalesHistoryUiState> = combine(
        billingRepository.getAllOrders(),
        _searchQuery,
        _selectedOrder,
        _metrics
    ) { orders, query, selected, metrics ->
        val filtered = if (query.isBlank()) {
            orders
        } else {
            orders.filter { order ->
                order.invoiceNumber.contains(query, ignoreCase = true) ||
                        order.customerName.contains(query, ignoreCase = true) ||
                        order.paymentMethod.displayName.contains(query, ignoreCase = true)
            }
        }

        SalesHistoryUiState(
            orders = filtered,
            searchQuery = query,
            totalRevenue = metrics.first,
            totalTaxCollected = metrics.second,
            totalOrdersCount = metrics.third,
            selectedOrder = selected
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SalesHistoryUiState()
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun selectOrder(orderId: Long) {
        viewModelScope.launch {
            val orderWithItems = billingRepository.getOrderWithItemsByIdDirect(orderId)
            _selectedOrder.value = orderWithItems
        }
    }

    fun dismissOrderDetail() {
        _selectedOrder.value = null
    }
}
