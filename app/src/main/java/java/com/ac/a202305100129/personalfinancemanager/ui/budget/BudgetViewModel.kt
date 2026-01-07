package com.ac.a202305100129.personalfinancemanager.ui.budget

import android.app.Application
import androidx.lifecycle.*
import com.ac.a202305100129.personalfinancemanager.data.db.AppDatabase
import com.ac.a202305100129.personalfinancemanager.data.repository.TransactionRepository
import com.ac.a202305100129.personalfinancemanager.util.PrefManager
import java.util.Calendar
import java.util.Date

class BudgetViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TransactionRepository
    private val prefManager: PrefManager

    val monthlyExpenses: LiveData<Double?>

    private val _budget = MutableLiveData<Float>()
    val budget: LiveData<Float> get() = _budget

    init {
        val transactionDao = AppDatabase.getDatabase(application).transactionDao()
        repository = TransactionRepository(transactionDao)
        prefManager = PrefManager(application)

        // 加载已保存的预算
        _budget.value = prefManager.getBudget()

        // 计算本月的起止时间
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val startDate = calendar.time.time
        calendar.add(Calendar.MONTH, 1)
        calendar.add(Calendar.DAY_OF_MONTH, -1)
        val endDate = calendar.time.time

        monthlyExpenses = repository.getTotalExpensesForPeriod(startDate, endDate)
    }

    fun saveBudget(newBudget: Float) {
        prefManager.saveBudget(newBudget)
        _budget.value = newBudget
    }
}
