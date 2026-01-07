package com.ac.a202305100129.personalfinancemanager.ui.settings

import android.app.Application
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ac.a202305100129.personalfinancemanager.data.db.AppDatabase
import com.ac.a202305100129.personalfinancemanager.data.repository.TransactionRepository
import com.ac.a202305100129.personalfinancemanager.network.ExchangeRateResponse
import com.ac.a202305100129.personalfinancemanager.network.RetrofitClient
import com.ac.a202305100129.personalfinancemanager.util.PrefManager
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TransactionRepository
    private val prefManager: PrefManager

    // LiveData for exchange rate feature
    private val _exchangeRateData = MutableLiveData<ExchangeRateResponse?>()
    val exchangeRateData: LiveData<ExchangeRateResponse?> = _exchangeRateData

    private val _errorState = MutableLiveData<String?>()
    val errorState: LiveData<String?> = _errorState

    init {
        val transactionDao = AppDatabase.getDatabase(application).transactionDao()
        repository = TransactionRepository(transactionDao)
        prefManager = PrefManager(application)
    }

    fun clearAllData() = viewModelScope.launch {
        repository.deleteAll()
    }

    fun setThemeMode(mode: Int) {
        AppCompatDelegate.setDefaultNightMode(mode)
        prefManager.saveThemeMode(mode)
    }

    /**
     * Fetches the latest exchange rates from the API.
     * @param baseCurrency The base currency to fetch rates for (e.g., "USD").
     */
    fun fetchLatestRates(baseCurrency: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getLatestRates(baseCurrency)
                if (response.isSuccessful && response.body() != null) {
                    _exchangeRateData.postValue(response.body())
                    _errorState.postValue(null) // Clear previous errors
                } else {
                    _errorState.postValue("API 请求失败: ${response.code()}")
                    _exchangeRateData.postValue(null)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _errorState.postValue("网络错误: ${e.message}")
                _exchangeRateData.postValue(null)
            }
        }
    }

    /**
     * Resets the error state.
     */
    fun clearError() {
        _errorState.value = null
    }
}
