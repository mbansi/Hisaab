package com.bansi.hisaab.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bansi.hisaab.data.local.UserPreferences
import com.bansi.hisaab.data.local.entity.AdvanceEntity
import com.bansi.hisaab.data.local.entity.CustomerEntity
import com.bansi.hisaab.data.local.entity.OrderEntity
import com.bansi.hisaab.data.repository.HisaabRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CustomerSummary(
    val customer: CustomerEntity,
    val orders: List<OrderEntity> = emptyList(),
    val totalOrderAmount: Double,
    val totalProfit: Double,
    val totalAdvance: Double,
    val balance: Double // Positive = credit/advance left, negative = due/payable
)

data class HomeUiState(
    val customers: List<CustomerSummary> = emptyList(),
    val searchQuery: String = "",
    val totalBusinessProfit: Double = 0.0,
    val totalActiveAdvance: Double = 0.0,
    val userName: String = "Sunita Verma",
    val userImageUri: String = ""
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: HisaabRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>()
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    private val customersFlow = repository.allCustomers
    private val ordersFlow = repository.allOrders
    private val advancesFlow = repository.allAdvances
    private val historyFlow = repository.allHistory

    val uiState: StateFlow<HomeUiState> = combine(
        customersFlow,
        ordersFlow,
        advancesFlow,
        historyFlow,
        _searchQuery
    ) { customers, orders, advances, history, query ->
        val ordersByCustomer = orders.groupBy { it.customerId }
        val advancesByCustomer = advances.groupBy { it.customerId }

        var overallProfit = history.sumOf { it.totalProfit }
        var overallAdvanceBalance = 0.0

        val summaries = customers.map { customer ->
            val custOrders = ordersByCustomer[customer.id] ?: emptyList()
            val custAdvances = advancesByCustomer[customer.id] ?: emptyList()

            val totalOrderAmount = custOrders.sumOf { it.sellingPrice * it.quantity }
            val totalProfit = custOrders.sumOf { (it.sellingPrice - it.buyingPrice) * it.quantity }
            val totalAdvance = custAdvances.sumOf { it.amount }
            val balance = totalAdvance - totalOrderAmount

            overallProfit += totalProfit
            overallAdvanceBalance += balance

            CustomerSummary(
                customer = customer,
                orders = custOrders,
                totalOrderAmount = totalOrderAmount,
                totalProfit = totalProfit,
                totalAdvance = totalAdvance,
                balance = balance
            )
        }

        val filtered = if (query.isBlank()) {
            summaries
        } else {
            summaries.filter {
                it.customer.name.contains(query, ignoreCase = true) ||
                        it.customer.phone.contains(query) ||
                        it.customer.notes.contains(query, ignoreCase = true)
            }
        }

        HomeUiState(
            customers = filtered,
            searchQuery = query,
            totalBusinessProfit = overallProfit,
            totalActiveAdvance = overallAdvanceBalance,
            userName = userPreferences.userName,
            userImageUri = userPreferences.userImageUri
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(userName = userPreferences.userName, userImageUri = userPreferences.userImageUri)
    )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun addCustomer(
        name: String,
        phone: String,
        notes: String,
        initialAdvance: Double? = null,
        imageUri: String? = null,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val trimmedPhone = phone.trim()
            if (trimmedPhone.isNotBlank() && repository.getCustomerByPhone(trimmedPhone) != null) {
                _snackbarMessage.emit("Contact Already Added")
                onComplete(true)
                return@launch
            }
            val customerId = repository.insertCustomer(
                CustomerEntity(
                    name = name.trim(),
                    phone = trimmedPhone,
                    notes = notes.trim(),
                    imageUri = imageUri
                )
            )
            if (initialAdvance != null && initialAdvance > 0.0) {
                repository.insertAdvance(
                    AdvanceEntity(
                        customerId = customerId,
                        amount = initialAdvance,
                        notes = "Initial Advance Deposited"
                    )
                )
            }
            onComplete(true)
        }
    }
}
