package com.ac.a202305100129.personalfinancemanager.ui.budget

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.ac.a202305100129.personalfinancemanager.databinding.FragmentBudgetBinding
import java.text.NumberFormat
import java.util.Locale

class BudgetFragment : Fragment() {

    private var _binding: FragmentBudgetBinding? = null
    private val binding get() = _binding!!

    private lateinit var budgetViewModel: BudgetViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBudgetBinding.inflate(inflater, container, false)
        budgetViewModel = ViewModelProvider(this).get(BudgetViewModel::class.java)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonSaveBudget.setOnClickListener {
            saveNewBudget()
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        budgetViewModel.budget.observe(viewLifecycleOwner) { budget ->
            updateUI(budget, budgetViewModel.monthlyExpenses.value)
        }

        budgetViewModel.monthlyExpenses.observe(viewLifecycleOwner) { expenses ->
            updateUI(budgetViewModel.budget.value, expenses)
        }
    }

    private fun updateUI(budget: Float?, expenses: Double?) {
        val currentBudget = budget ?: 0f
        val currentExpenses = expenses ?: 0.0

        val remaining = currentBudget - currentExpenses
        val currencyFormat = NumberFormat.getCurrencyInstance(Locale.CHINA)

        binding.textViewRemainingBudget.text = currencyFormat.format(remaining)
        binding.textViewBudgetSummary.text = "已支出 ${currencyFormat.format(currentExpenses)} / 总预算 ${currencyFormat.format(currentBudget)}"

        if (currentBudget > 0) {
            val progress = ((currentExpenses / currentBudget) * 100).toInt()
            binding.progressBarBudget.progress = progress
        } else {
            binding.progressBarBudget.progress = 0
        }
    }

    private fun saveNewBudget() {
        val budgetStr = binding.editTextBudget.text.toString()
        if (budgetStr.isBlank()) {
            Toast.makeText(context, "请输入预算金额", Toast.LENGTH_SHORT).show()
            return
        }

        val newBudget = budgetStr.toFloatOrNull()
        if (newBudget == null || newBudget < 0) {
            Toast.makeText(context, "请输入有效的金额", Toast.LENGTH_SHORT).show()
            return
        }

        budgetViewModel.saveBudget(newBudget)
        Toast.makeText(context, "预算已保存", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
