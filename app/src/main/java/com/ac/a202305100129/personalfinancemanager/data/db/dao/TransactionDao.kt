package com.ac.a202305100129.personalfinancemanager.data.db.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.ac.a202305100129.personalfinancemanager.data.db.entity.Transaction
import kotlinx.coroutines.flow.Flow // 导入 Flow

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: Transaction)

    @Update
    suspend fun update(transaction: Transaction)

    @Delete
    suspend fun delete(transaction: Transaction)

    // ========================================================
    //  核心修正：将 LiveData 替换为 Flow
    //  Flow 是一个冷数据流，当被收集时，Room 会持续推送数据库的更新
    // ========================================================
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    suspend fun getAllTransactionsList(): List<Transaction>

    // LiveData 仍然适用于那些不需要频繁跨页面更新的场景
    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE type = 'expense' AND date BETWEEN :startDate AND :endDate GROUP BY category")
    fun getExpensesByCategoryForPeriod(startDate: Long, endDate: Long): LiveData<List<CategoryTotal>>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'expense' AND date BETWEEN :startDate AND :endDate")
    fun getTotalExpensesForPeriod(startDate: Long, endDate: Long): LiveData<Double?>

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()

    @Query("SELECT * FROM transactions WHERE id = :transactionId")
    fun getTransactionById(transactionId: Int): LiveData<Transaction>
}

data class CategoryTotal(val category: String, val total: Double)
