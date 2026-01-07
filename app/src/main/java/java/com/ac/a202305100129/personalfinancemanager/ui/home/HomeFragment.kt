package com.ac.a202305100129.personalfinancemanager.ui.home

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.ac.a202305100129.personalfinancemanager.R
import com.ac.a202305100129.personalfinancemanager.databinding.FragmentHomeBinding
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.*

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var homeViewModel: HomeViewModel
    private lateinit var transactionAdapter: TransactionListAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        homeViewModel = ViewModelProvider(this).get(HomeViewModel::class.java)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupPieChart()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        transactionAdapter = TransactionListAdapter { transaction ->
            val action = HomeFragmentDirections.actionHomeToAddTransaction(transaction.id)
            findNavController().navigate(action)
        }
        binding.recyclerViewTransactions.adapter = transactionAdapter
        binding.recyclerViewTransactions.layoutManager = LinearLayoutManager(context)
    }

    private fun setupPieChart() {
        // ========================================================
        //  核心修正：使用 binding.pieChart 引用视图
        // ========================================================
        binding.pieChart.description.isEnabled = false
        binding.pieChart.isDrawHoleEnabled = true
        binding.pieChart.setHoleColor(Color.TRANSPARENT)
        binding.pieChart.setEntryLabelColor(Color.BLACK)
    }

    private fun observeViewModel() {
        // 饼图的 LiveData 观察逻辑
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val startDate = calendar.time.time
        calendar.add(Calendar.MONTH, 1)
        calendar.add(Calendar.DAY_OF_MONTH, -1)
        val endDate = calendar.time.time

        homeViewModel.getPieChartData(startDate, endDate).observe(viewLifecycleOwner) { categoryTotals ->
            // ========================================================
            //  核心修正：使用 binding.pieChart 更新视图
            // ========================================================
            if (categoryTotals.isNullOrEmpty()) {
                binding.pieChart.centerText = "暂无支出"
                binding.pieChart.clear()
                binding.pieChart.invalidate()
                return@observe
            }

            binding.pieChart.centerText = ""
            val entries = ArrayList<PieEntry>()
            categoryTotals.forEach { entries.add(PieEntry(it.total.toFloat(), it.category)) }

            val dataSet = PieDataSet(entries, "月度支出")
            dataSet.colors = ColorTemplate.MATERIAL_COLORS.toList()
            dataSet.valueTextColor = Color.BLACK
            dataSet.valueTextSize = 12f

            val pieData = PieData(dataSet)
            binding.pieChart.data = pieData
            binding.pieChart.animateY(1000)
            binding.pieChart.invalidate()
        }

        // 列表的 StateFlow 收集逻辑
        viewLifecycleOwner.lifecycleScope.launch {
            homeViewModel.allTransactions.collectLatest { transactions ->
                transactionAdapter.submitList(transactions)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
