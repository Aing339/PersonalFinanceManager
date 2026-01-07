package com.ac.a202305100129.personalfinancemanager.ui.home

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ac.a202305100129.personalfinancemanager.R
import com.ac.a202305100129.personalfinancemanager.data.db.entity.Transaction
import java.text.SimpleDateFormat
import java.util.*

class TransactionListAdapter(
    // 新增：一个函数类型的参数，用于处理点击事件
    private val onItemClicked: (Transaction) -> Unit
) : ListAdapter<Transaction, TransactionListAdapter.TransactionViewHolder>(TransactionsComparator()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val current = getItem(position)
        // 新增：为列表项设置点击监听
        holder.itemView.setOnClickListener {
            onItemClicked(current)
        }
        holder.bind(current)
    }

    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val categoryTextView: TextView = itemView.findViewById(R.id.text_view_category)
        private val descriptionTextView: TextView = itemView.findViewById(R.id.text_view_description)
        private val amountTextView: TextView = itemView.findViewById(R.id.text_view_amount)
        private val dateTextView: TextView = itemView.findViewById(R.id.text_view_date)
        private val dateFormat = SimpleDateFormat("MM-dd", Locale.getDefault())

        fun bind(transaction: Transaction) {
            categoryTextView.text = transaction.category
            descriptionTextView.text = transaction.description ?: ""

            if (transaction.type == "expense") {
                amountTextView.text = String.format("-¥%.2f", transaction.amount)
                amountTextView.setTextColor(Color.RED)
            } else {
                amountTextView.text = String.format("+¥%.2f", transaction.amount)
                amountTextView.setTextColor(Color.parseColor("#008000"))
            }

            dateTextView.text = dateFormat.format(transaction.date)
        }
    }

    class TransactionsComparator : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem.id == newItem.id
        }
        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem == newItem
        }
    }
}
