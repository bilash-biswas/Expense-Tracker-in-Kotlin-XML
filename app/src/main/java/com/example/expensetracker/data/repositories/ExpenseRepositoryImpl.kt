package com.example.expensetracker.data.repositories

import com.example.expensetracker.data.local.dao.ExpenseDao
import com.example.expensetracker.data.local.entity.toExpense
import com.example.expensetracker.data.local.entity.toExpenseEntity
import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.model.ExpenseFilter
import com.example.expensetracker.domain.repositories.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ExpenseRepositoryImpl @Inject constructor(
    private val expenseDao: ExpenseDao
) : ExpenseRepository {
    override suspend fun addExpense(expense: Expense) {
        expenseDao.insertExpense(expense.toExpenseEntity())
    }

    override suspend fun updateExpense(expense: Expense) {
        expenseDao.updateExpense(expense.toExpenseEntity())
    }

    override suspend fun deleteExpense(expense: Expense) {
        expenseDao.deleteExpense(expense.toExpenseEntity())
    }

    override fun reorderExpenses(expenses: List<Expense>) {
        val updatedExpenses = expenses.mapIndexed { index, expense ->
            expense.toExpenseEntity().copy(order = index)
        }
        expenseDao.updateOrders(updatedExpenses)
    }

    override fun getAllExpense(): Flow<List<Expense>> {
        return expenseDao.getAllExpenses().map { expense ->
            expense.map { it.toExpense() }
        }
    }

    override fun getExpenseById(id: Long): Flow<Expense?> {
        return expenseDao.getExpenseById(id).map { it?.toExpense() }
    }

    override fun getExpenseByCategory(category: String): Flow<List<Expense>> {
        return expenseDao.getExpensesByCategory(category).map { expense ->
            expense.map { it.toExpense() }
        }
    }

    override fun getExpenseByDate(date: Long): Flow<List<Expense>> {
        return expenseDao.getExpensesByDate(date).map { expense ->
            expense.map { it.toExpense() }
        }
    }

    override fun getTotalExpense(): Flow<Double> {
        return expenseDao.getTotalExpense()
    }

    override fun getFilteredExpenses(filter: ExpenseFilter): Flow<List<Expense>> {

        return expenseDao.getFilteredExpenses(
            startDate = filter.startDate,
            endDate = filter.endDate,
            minAmount = filter.minAmount,
            maxAmount = filter.maxAmount
        ).map { expenses ->
            expenses.map {
                it
            }
        }
    }

    override fun getTotalFilteredExpenses(filter: ExpenseFilter): Flow<Double> {
        return expenseDao.getTotalFilteredAmount(
            startDate = filter.startDate,
            endDate = filter.endDate,
            minAmount = filter.minAmount,
            maxAmount = filter.maxAmount
        )
    }

    override fun sortByDateDesc(): Flow<List<Expense>> {
        return expenseDao.sortByDateDesc().map { expense ->
            expense.map { it.toExpense() }
        }
    }

    override fun sortByDateAsc(): Flow<List<Expense>> {
        return expenseDao.sortByDateAsc().map { expense ->
            expense.map { it.toExpense() }
        }
    }

    override fun sortByTitleAsc(): Flow<List<Expense>> {
        return expenseDao.sortByTitleAsc().map { expense ->
            expense.map { it.toExpense() }
        }
    }

    override fun sortByTitleDesc(): Flow<List<Expense>> {
        return expenseDao.sortByTitleDesc().map { expense ->
            expense.map { it.toExpense() }
        }
    }

    override fun sortByAmountDesc(): Flow<List<Expense>> {
        return expenseDao.sortByAmountDesc().map { expense ->
            expense.map { it.toExpense() }
        }
    }

    override fun sortByAmountAsc(): Flow<List<Expense>> {
        return expenseDao.sortByAmountAsc().map { expense ->
            expense.map { it.toExpense() }
        }
    }

    override fun sortByCategoryAsc(): Flow<List<Expense>> {
        return expenseDao.sortByCategoryAsc().map { expense ->
            expense.map { it.toExpense() }
        }
    }

    override fun sortByCategoryDesc(): Flow<List<Expense>> {
        return expenseDao.sortByCategoryDesc().map { expense ->
            expense.map { it.toExpense() }
        }
    }

}