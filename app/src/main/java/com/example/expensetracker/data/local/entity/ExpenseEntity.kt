package com.example.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.expensetracker.domain.model.Expense

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val category: String,
    val date: Long,
    val description: String? = null,
    val order: Int = 0
)

fun ExpenseEntity.toExpense() = Expense(id, title, amount, category, date, description, order)
fun Expense.toExpenseEntity() = ExpenseEntity(id ?: 0, title, amount, category, date, description, order)