package com.bansi.hisaab.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Transaction
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.bansi.hisaab.data.local.entity.AdvanceEntity
import com.bansi.hisaab.data.local.entity.CustomerEntity
import com.bansi.hisaab.data.local.entity.HistoryEntity
import com.bansi.hisaab.data.local.entity.OrderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HisaabDao {

    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun getAllCustomers(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE id = :customerId")
    suspend fun getCustomerById(customerId: Long): CustomerEntity?

    @Query("SELECT * FROM customers WHERE id = :customerId")
    fun getCustomerFlow(customerId: Long): Flow<CustomerEntity?>

    @Query("SELECT * FROM customers WHERE phone = :phone LIMIT 1")
    suspend fun getCustomerByPhone(phone: String): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity): Long

    @Update
    suspend fun updateCustomer(customer: CustomerEntity)

    @Delete
    suspend fun deleteCustomer(customer: CustomerEntity)

    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE customerId = :customerId ORDER BY timestamp DESC")
    fun getOrdersForCustomer(customerId: Long): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Delete
    suspend fun deleteOrder(order: OrderEntity)

    @Query("DELETE FROM orders WHERE customerId = :customerId")
    suspend fun deleteOrdersForCustomer(customerId: Long)

    @Query("SELECT * FROM advances ORDER BY timestamp DESC")
    fun getAllAdvances(): Flow<List<AdvanceEntity>>

    @Query("SELECT * FROM advances WHERE customerId = :customerId ORDER BY timestamp DESC")
    fun getAdvancesForCustomer(customerId: Long): Flow<List<AdvanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdvance(advance: AdvanceEntity): Long

    @Delete
    suspend fun deleteAdvance(advance: AdvanceEntity)

    @Query("DELETE FROM advances WHERE customerId = :customerId")
    suspend fun deleteAdvancesForCustomer(customerId: Long)

    @Query("SELECT * FROM history WHERE customerId = :customerId ORDER BY timestamp DESC")
    fun getHistoryForCustomer(customerId: Long): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: HistoryEntity): Long

    @Transaction
    suspend fun clearBillAndSaveHistory(
        customerId: Long,
        totalOrderAmount: Double,
        totalProfit: Double,
        orderSummary: String,
        remainingBalance: Double
    ) {
        insertHistory(
            HistoryEntity(
                customerId = customerId,
                totalOrderAmount = totalOrderAmount,
                totalProfit = totalProfit,
                orderSummary = orderSummary
            )
        )
        deleteOrdersForCustomer(customerId)
        deleteAdvancesForCustomer(customerId)
        if (remainingBalance > 0.0) {
            insertAdvance(
                AdvanceEntity(
                    customerId = customerId,
                    amount = remainingBalance,
                    notes = "Carried Forward Credit"
                )
            )
        }
    }
}
