package com.ac.a202305100129.personalfinancemanager.data.repository

import androidx.lifecycle.LiveData
import com.ac.a202305100129.personalfinancemanager.data.db.dao.TransactionDao
import com.ac.a202305100129.personalfinancemanager.data.db.dao.CategoryTotal
import com.ac.a202305100129.personalfinancemanager.data.db.entity.Transaction
import kotlinx.coroutines.flow.Flow // 导入 Flow
class TransactionRepository(private val transactionDao: TransactionDao) {

    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()

    suspend fun insert(transaction: Transaction) {
        transactionDao.insert(transaction)
    }

    // 新增：更新账单
    suspend fun update(transaction: Transaction) {
        transactionDao.update(transaction)
    }

    // 新增：删除账单
    suspend fun delete(transaction: Transaction) {
        transactionDao.delete(transaction)
    }

    fun getExpensesForPieChart(startDate: Long, endDate: Long): LiveData<List<CategoryTotal>> {
        return transactionDao.getExpensesByCategoryForPeriod(startDate, endDate)
    }

    suspend fun getAllTransactionsList(): List<Transaction> {
        return transactionDao.getAllTransactionsList()
    }

    fun getTotalExpensesForPeriod(startDate: Long, endDate: Long): LiveData<Double?> {
        return transactionDao.getTotalExpensesForPeriod(startDate, endDate)
    }

    suspend fun deleteAll() {
        transactionDao.deleteAll()
    }

    // 新增：根据 ID 获取账单
    fun getTransactionById(id: Int): LiveData<Transaction> {
        return transactionDao.getTransactionById(id)
    }
}
