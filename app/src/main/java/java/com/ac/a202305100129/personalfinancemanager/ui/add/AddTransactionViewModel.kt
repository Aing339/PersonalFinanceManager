package com.ac.a202305100129.personalfinancemanager.ui.add

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.ac.a202305100129.personalfinancemanager.data.db.AppDatabase
import com.ac.a202305100129.personalfinancemanager.data.db.entity.Transaction
import com.ac.a202305100129.personalfinancemanager.data.repository.TransactionRepository
import kotlinx.coroutines.launch

class AddTransactionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TransactionRepository

    init {
        val transactionDao = AppDatabase.getDatabase(application).transactionDao()
        repository = TransactionRepository(transactionDao)
    }

    fun insert(transaction: Transaction) = viewModelScope.launch {
        repository.insert(transaction)
    }

    fun update(transaction: Transaction) = viewModelScope.launch {
        repository.update(transaction)
    }

    // ========================================================
    //  新增：将 delete 方法移到这里，这才是它应在的位置
    // ========================================================
    fun delete(transaction: Transaction) = viewModelScope.launch {
        repository.delete(transaction)
    }

    fun getTransactionById(id: Int): LiveData<Transaction> {
        return repository.getTransactionById(id)
    }
}
