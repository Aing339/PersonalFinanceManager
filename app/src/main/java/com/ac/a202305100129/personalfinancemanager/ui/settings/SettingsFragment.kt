package com.ac.a202305100129.personalfinancemanager.ui.settings

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.ac.a202305100129.personalfinancemanager.data.db.AppDatabase
import com.ac.a202305100129.personalfinancemanager.data.repository.TransactionRepository
import com.ac.a202305100129.personalfinancemanager.databinding.FragmentSettingsBinding
import com.ac.a202305100129.personalfinancemanager.network.ExchangeRateResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.*

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var settingsViewModel: SettingsViewModel
    private lateinit var repository: TransactionRepository

    private var latestRates: Map<String, Double>? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            exportData()
        } else {
            Toast.makeText(context, "存储权限被拒绝，无法导出文件", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        settingsViewModel = ViewModelProvider(this).get(SettingsViewModel::class.java)
        val transactionDao = AppDatabase.getDatabase(requireContext()).transactionDao()
        repository = TransactionRepository(transactionDao)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup existing features
        setupThemeButtons()
        setupClearDataButton()
        setupAppVersion()
        binding.buttonExportData.setOnClickListener { checkPermissionAndExport() }

        // Setup new Exchange Rate feature
        setupCurrencySpinners()
        setupConvertButton()
        observeViewModel()
    }

    private fun setupCurrencySpinners() {
        val currencies = listOf("CNY", "USD", "EUR", "JPY", "GBP", "AUD", "CAD")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, currencies).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.spinnerFromCurrency.adapter = adapter
        binding.spinnerToCurrency.adapter = adapter

        // Set default selections
        binding.spinnerFromCurrency.setSelection(currencies.indexOf("USD"))
        binding.spinnerToCurrency.setSelection(currencies.indexOf("CNY"))
    }

    private fun setupConvertButton() {
        binding.buttonConvertCurrency.setOnClickListener {
            val fromCurrency = binding.spinnerFromCurrency.selectedItem.toString()
            binding.buttonConvertCurrency.isEnabled = false
            binding.buttonConvertCurrency.text = "正在获取汇率..."
            settingsViewModel.fetchLatestRates(fromCurrency)
        }
    }

    private fun observeViewModel() {
        settingsViewModel.exchangeRateData.observe(viewLifecycleOwner) { response ->
            binding.buttonConvertCurrency.isEnabled = true
            binding.buttonConvertCurrency.text = "点击换算"

            if (response != null) {
                latestRates = response.rates
                convertCurrency()
            }
        }

        settingsViewModel.errorState.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                binding.buttonConvertCurrency.isEnabled = true
                binding.buttonConvertCurrency.text = "点击换算"
                settingsViewModel.clearError() // Reset error state
            }
        }
    }

    private fun convertCurrency() {
        val rates = latestRates ?: return
        val amountStr = binding.editTextAmountToConvert.text.toString()

        if (amountStr.isBlank()) {
            Toast.makeText(context, "请输入要换算的金额", Toast.LENGTH_SHORT).show()
            return
        }

        val amountToConvert = amountStr.toDoubleOrNull()
        if (amountToConvert == null) {
            Toast.makeText(context, "无效的金额", Toast.LENGTH_SHORT).show()
            return
        }

        val fromCurrency = binding.spinnerFromCurrency.selectedItem.toString()
        val toCurrency = binding.spinnerToCurrency.selectedItem.toString()

        // The API gives rates relative to the base currency.
        // We don't need to use the `fromCurrency` rate if the base is already correct.
        val targetRate = rates[toCurrency]

        if (targetRate == null) {
            Toast.makeText(context, "找不到目标货币 $toCurrency 的汇率", Toast.LENGTH_SHORT).show()
            return
        }

        val result = amountToConvert * targetRate
        binding.textViewConvertedResult.text = String.format("%.2f", result)
    }
private fun checkPermissionAndExport() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q && ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            exportData()
        }
    }

    private fun exportData() {
        Toast.makeText(context, "正在导出...", Toast.LENGTH_SHORT).show()
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val transactions = repository.getAllTransactionsList()
                if (transactions.isEmpty()) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "没有数据可以导出", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }

                val csvHeader = "ID,Amount,Category,Description,Date,Type\n"
                val csvData = StringBuilder().append(csvHeader)
                val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                transactions.forEach {
                    val dateStr = dateFormat.format(it.date)
                    val description = it.description?.replace(",", "") ?: ""
                    csvData.append("${it.id},${it.amount},${it.category},${description},${dateStr},${it.type}\n")
                }

                saveCsvFile(csvData.toString())

                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "导出成功！文件已保存到 '下载' 文件夹", Toast.LENGTH_LONG).show()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "导出失败: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun saveCsvFile(csvContent: String) {
        val fileName = "FinanceData_${System.currentTimeMillis()}.csv"
        var outputStream: OutputStream? = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = requireContext().contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/csv")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                outputStream = resolver.openOutputStream(uri)
            }
        } else {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs()
            }
            // **这行代码现在可以正常编译了**
            val file = File(downloadsDir, fileName)
            outputStream = file.outputStream()
        }

        outputStream?.use {
            it.write(csvContent.toByteArray())
        }
    }

    private fun setupThemeButtons() {
        binding.buttonThemeLight.setOnClickListener { settingsViewModel.setThemeMode(AppCompatDelegate.MODE_NIGHT_NO) }
        binding.buttonThemeDark.setOnClickListener { settingsViewModel.setThemeMode(AppCompatDelegate.MODE_NIGHT_YES) }
        binding.buttonThemeSystem.setOnClickListener { settingsViewModel.setThemeMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM) }
    }

    private fun setupClearDataButton() {
        binding.buttonClearData.setOnClickListener { showConfirmationDialog() }
    }

    private fun showConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("确认清除")
            .setMessage("您确定要删除所有的账单数据吗？此操作无法撤销。")
            .setPositiveButton("确定") { _, _ ->
                settingsViewModel.clearAllData()
                Toast.makeText(context, "所有数据已清除", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun setupAppVersion() {
        try {
            val context = requireContext()
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            binding.textViewAppVersion.text = "版本 ${packageInfo.versionName}"
        } catch (e: Exception) {
            e.printStackTrace()
            binding.textViewAppVersion.text = "版本信息获取失败"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
