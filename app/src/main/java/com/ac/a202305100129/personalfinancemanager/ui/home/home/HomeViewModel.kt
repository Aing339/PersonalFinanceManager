package com.ac.a202305100129.personalfinancemanager.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.ac.a202305100129.personalfinancemanager.data.db.AppDatabase
import com.ac.a202305100129.personalfinancemanager.data.db.dao.CategoryTotal
import com.ac.a202305100129.personalfinancemanager.data.db.entity.Transaction
import com.ac.a202305100129.personalfinancemanager.data.repository.TransactionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import java.util.Date

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TransactionRepository

    // ========================================================
    //  核心修正：使用 StateFlow 替代 LiveData
    // ========================================================
    val allTransactions: StateFlow<List<Transaction>>

    init {
        val transactionDao = AppDatabase.getDatabase(application).transactionDao()
        repository = TransactionRepository(transactionDao)

        // 将 Repository 的“冷”Flow 转换为“热”的 StateFlow
        allTransactions = repository.allTransactions.stateIn(
            scope = viewModelScope, // 在 viewModelScope 内共享
            started = SharingStarted.WhileSubscribed(5000), // 观察者停止后，5秒后停止上游流
            initialValue = emptyList() // 初始值为空列表
        )
    }

    fun getPieChartData(startDate: Long, endDate: Long): LiveData<List<CategoryTotal>> {
        return repository.getExpensesForPieChart(startDate, endDate)
    }
}
