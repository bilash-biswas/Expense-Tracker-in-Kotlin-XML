package com.example.expensetracker.domain.repositories

import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.model.ExpenseFilter
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    suspend fun addExpense(expense: Expense)
    suspend fun updateExpense(expense: Expense)
    suspend fun deleteExpense(expense: Expense)

    fun reorderExpenses(expenses: List<Expense>)
    fun getAllExpense(): Flow<List<Expense>>
    fun getExpenseById(id: Long): Flow<Expense?>
    fun getExpenseByCategory(category: String): Flow<List<Expense>>
    fun getExpenseByDate(date: Long): Flow<List<Expense>>
    fun getTotalExpense(): Flow<Double>
    fun getFilteredExpenses(filter: ExpenseFilter): Flow<List<Expense>>
    fun getTotalFilteredExpenses(filter: ExpenseFilter): Flow<Double>

    fun sortByDateDesc(): Flow<List<Expense>>

    fun sortByDateAsc(): Flow<List<Expense>>

    fun sortByTitleAsc(): Flow<List<Expense>>

    fun sortByTitleDesc(): Flow<List<Expense>>

    fun sortByAmountDesc(): Flow<List<Expense>>

    fun sortByAmountAsc(): Flow<List<Expense>>

    fun sortByCategoryAsc(): Flow<List<Expense>>

    fun sortByCategoryDesc(): Flow<List<Expense>>
}