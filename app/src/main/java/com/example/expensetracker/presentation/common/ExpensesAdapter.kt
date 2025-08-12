package com.example.expensetracker.presentation.common

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.expensetracker.databinding.ItemExpenseBinding
import com.example.expensetracker.domain.model.Expense
import java.text.SimpleDateFormat
import java.util.Collections
import java.util.Date
import java.util.Locale


class ExpensesAdapter(
    private val onItemClick: (Expense) -> Unit,
    private val onItemDelete: (Expense) -> Unit
) : ListAdapter<Expense, ExpensesAdapter.ExpenseViewHolder>(ExpenseDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val binding = ItemExpenseBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ExpenseViewHolder(binding, onItemClick)
    }

    fun removeItem(position: Int) {
        val newList = currentList.toMutableList().apply { removeAt(position) }
        submitList(newList)
    }

    fun restoreItem(item: Expense, position: Int) {
        val newList = currentList.toMutableList().apply { add(position, item) }
        submitList(newList)
    }

    fun moveItem(fromPos: Int, toPos: Int) {
        val newList = currentList.toMutableList()
        if (fromPos < toPos) {
            for (i in fromPos until toPos) {
                Collections.swap(newList, i, i + 1)
            }
        } else {
            for (i in fromPos downTo toPos + 1) {
                Collections.swap(newList, i, i - 1)
            }
        }
        submitList(newList)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ExpenseViewHolder(
        private val binding: ItemExpenseBinding,
        private val onItemClick: (Expense) -> Unit
    ) : RecyclerView.ViewHolder(binding.Root) {
        fun bind(expense: Expense) {
            binding.apply {
                tvTitle.text = expense.title
                tvAmount.text = "%.2f".format(expense.amount)
                tvCategory.text = expense.category
                tvDate.text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    .format(Date(expense.date))

                root.setOnClickListener { onItemClick(expense) }
            }
        }
    }

    class ExpenseDiffCallback : DiffUtil.ItemCallback<Expense>() {
        override fun areItemsTheSame(oldItem: Expense, newItem: Expense): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Expense, newItem: Expense): Boolean {
            return oldItem == newItem
        }
    }
    override fun submitList(list: List<Expense>?) {
        super.submitList(list)
    }
}