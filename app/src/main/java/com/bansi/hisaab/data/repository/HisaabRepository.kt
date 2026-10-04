package com.bansi.hisaab.data.repository

import com.bansi.hisaab.data.local.HisaabDao
import com.bansi.hisaab.data.local.entity.AdvanceEntity
import com.bansi.hisaab.data.local.entity.CustomerEntity
import com.bansi.hisaab.data.local.entity.HistoryEntity
import com.bansi.hisaab.data.local.entity.OrderEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HisaabRepository @Inject constructor(
    private val hisaabDao: HisaabDao
) {
    val allCustomers: Flow<List<CustomerEntity>> = hisaabDao.getAllCustomers()
    val allOrders: Flow<List<OrderEntity>> = hisaabDao.getAllOrders()
    val allAdvances: Flow<List<AdvanceEntity>> = hisaabDao.getAllAdvances()
    val allHistory: Flow<List<HistoryEntity>> = hisaabDao.getAllHistory()

    suspend fun getCustomerById(customerId: Long): CustomerEntity? =
        hisaabDao.getCustomerById(customerId)

    suspend fun getCustomerByPhone(phone: String): CustomerEntity? =
        hisaabDao.getCustomerByPhone(phone)

    fun getCustomerFlow(customerId: Long): Flow<CustomerEntity?> =
        hisaabDao.getCustomerFlow(customerId)

    suspend fun insertCustomer(customer: CustomerEntity): Long =
        hisaabDao.insertCustomer(customer)

    suspend fun updateCustomer(customer: CustomerEntity) =
        hisaabDao.updateCustomer(customer)

    suspend fun deleteCustomer(customer: CustomerEntity) =
        hisaabDao.deleteCustomer(customer)

    fun getOrdersForCustomer(customerId: Long): Flow<List<OrderEntity>> =
        hisaabDao.getOrdersForCustomer(customerId)

    suspend fun insertOrder(order: OrderEntity): Long =
        hisaabDao.insertOrder(order)

    suspend fun deleteOrder(order: OrderEntity) =
        hisaabDao.deleteOrder(order)

    suspend fun deleteOrdersForCustomer(customerId: Long) =
        hisaabDao.deleteOrdersForCustomer(customerId)

    fun getAdvancesForCustomer(customerId: Long): Flow<List<AdvanceEntity>> =
        hisaabDao.getAdvancesForCustomer(customerId)

    suspend fun insertAdvance(advance: AdvanceEntity): Long =
        hisaabDao.insertAdvance(advance)

    suspend fun deleteAdvance(advance: AdvanceEntity) =
        hisaabDao.deleteAdvance(advance)

    suspend fun deleteAdvancesForCustomer(customerId: Long) =
        hisaabDao.deleteAdvancesForCustomer(customerId)

    fun getHistoryForCustomer(customerId: Long): Flow<List<HistoryEntity>> =
        hisaabDao.getHistoryForCustomer(customerId)

    suspend fun insertHistory(history: HistoryEntity): Long =
        hisaabDao.insertHistory(history)

    suspend fun clearBillAndSaveHistory(
        customerId: Long,
        totalOrderAmount: Double,
        totalProfit: Double,
        orderSummary: String,
        remainingBalance: Double
    ) {
        hisaabDao.clearBillAndSaveHistory(
            customerId,
            totalOrderAmount,
            totalProfit,
            orderSummary,
            remainingBalance
        )
    }
}
