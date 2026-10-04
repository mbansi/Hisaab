package com.bansi.hisaab.ui.customerdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.bansi.hisaab.data.local.entity.AdvanceEntity
import com.bansi.hisaab.data.local.entity.CustomerEntity
import com.bansi.hisaab.data.local.entity.HistoryEntity
import com.bansi.hisaab.data.local.entity.OrderEntity
import com.bansi.hisaab.data.repository.HisaabRepository
import com.bansi.hisaab.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class CustomerDetailUiState(
    val customer: CustomerEntity? = null,
    val orders: List<OrderEntity> = emptyList(),
    val advances: List<AdvanceEntity> = emptyList(),
    val history: List<HistoryEntity> = emptyList(),
    val totalOrderAmount: Double = 0.0,
    val totalProfit: Double = 0.0,
    val totalAdvance: Double = 0.0,
    val balance: Double = 0.0, // Positive = advance remaining, Negative = due
    val isLoading: Boolean = true
)

@HiltViewModel
class CustomerDetailViewModel @Inject constructor(
    private val repository: HisaabRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Screen.CustomerDetail>()
    private val customerId: Long = route.customerId

    private val _snackbarMessage = MutableSharedFlow<String>()
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    val uiState: StateFlow<CustomerDetailUiState> = combine(
        repository.getCustomerFlow(customerId),
        repository.getOrdersForCustomer(customerId),
        repository.getAdvancesForCustomer(customerId),
        repository.getHistoryForCustomer(customerId)
    ) { customer, orders, advances, history ->
        val totalOrderAmount = orders.sumOf { it.sellingPrice * it.quantity }
        val totalProfit = orders.sumOf { (it.sellingPrice - it.buyingPrice) * it.quantity }
        val totalAdvance = advances.sumOf { it.amount }
        val balance = totalAdvance - totalOrderAmount

        CustomerDetailUiState(
            customer = customer,
            orders = orders,
            advances = advances,
            history = history,
            totalOrderAmount = totalOrderAmount,
            totalProfit = totalProfit,
            totalAdvance = totalAdvance,
            balance = balance,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CustomerDetailUiState()
    )

    fun deleteOrder(order: OrderEntity) {
        viewModelScope.launch {
            repository.deleteOrder(order)
        }
    }

    fun deleteAdvance(advance: AdvanceEntity) {
        viewModelScope.launch {
            repository.deleteAdvance(advance)
        }
    }

    fun addAdvance(amountStr: String, notes: String, onSuccess: () -> Unit) {
        val amt = amountStr.toDoubleOrNull()
        if (amt == null || amt <= 0) {
            viewModelScope.launch {
                _snackbarMessage.emit("Valid advance amount is required")
            }
            return
        }
        viewModelScope.launch {
            repository.insertAdvance(
                AdvanceEntity(
                    customerId = customerId,
                    amount = amt,
                    notes = notes.trim()
                )
            )
            _snackbarMessage.emit("Advance added successfully")
            onSuccess()
        }
    }

    fun clearBillAndSaveHistory() {
        viewModelScope.launch {
            val state = uiState.value
            val orders = state.orders
            if (orders.isEmpty()) return@launch

            if (state.balance < 0.0) {
                _snackbarMessage.emit("Balance is due")
                return@launch
            }

            val totalOrderAmount = state.totalOrderAmount
            val totalProfit = state.totalProfit
            val balance = state.balance

            val orderSummary = orders.joinToString("\n") { 
                "${it.itemName} - ₹${it.sellingPrice * it.quantity}"
            }

            repository.insertHistory(
                HistoryEntity(
                    customerId = customerId,
                    totalOrderAmount = totalOrderAmount,
                    totalProfit = totalProfit,
                    orderSummary = orderSummary
                )
            )

            repository.deleteOrdersForCustomer(customerId)
            repository.deleteAdvancesForCustomer(customerId)

            if (balance > 0.0) {
                repository.insertAdvance(
                    AdvanceEntity(
                        customerId = customerId,
                        amount = balance,
                        notes = "Carried Forward Credit"
                    )
                )
            }

            _snackbarMessage.emit("All dues cleared.")
        }
    }
}
