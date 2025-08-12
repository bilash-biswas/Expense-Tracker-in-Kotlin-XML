package com.example.expensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.expensetracker.data.local.entity.ExpenseEntity
import com.example.expensetracker.domain.model.Expense
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Insert
    fun insertExpense(expense: ExpenseEntity): Long
    @Transaction
    fun updateOrders(expenses: List<ExpenseEntity>) {
        expenses.forEach { expense ->
            updateOrder(expense.id, expense.order)
        }
    }
    @Query("UPDATE expenses SET `order` = :order WHERE id = :id")
    fun updateOrder(id: Long?, order: Int)


    @Update
    fun updateExpense(expense: ExpenseEntity): Int

    @Delete
    fun deleteExpense(expense: ExpenseEntity): Int

    @Query("SELECT * FROM expenses")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE id = :id")
    fun getExpenseById(id: Long): Flow<ExpenseEntity?>

    @Query("SELECT * FROM expenses WHERE category = :category ORDER BY date DESC")
    fun getExpensesByCategory(category: String): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE date = :date")
    fun getExpensesByDate(date: Long): Flow<List<ExpenseEntity>>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM expenses")
    fun getTotalExpense(): Flow<Double>

    @Query(
        """
        SELECT * FROM expenses
        WHERE (:startDate IS NULL OR date >= :startDate)
        AND (:endDate IS NULL OR date <= :endDate)
        AND (:minAmount IS NULL OR amount >= :minAmount)
        AND (:maxAmount IS NULL OR amount <= :maxAmount)
        ORDER BY date DESC
    """
    )
    fun getFilteredExpenses(
        startDate: Long?,
        endDate: Long?,
        minAmount: Double?,
        maxAmount: Double?
    ): Flow<List<Expense>>

    // Apply the same WHERE clause to your other query too
    @Query(
        """
        SELECT COALESCE(SUM(amount), 0.0) FROM expenses
        WHERE (:startDate IS NULL OR date >= :startDate)
        AND (:endDate IS NULL OR date <= :endDate)
        AND (:minAmount IS NULL OR amount >= :minAmount)
        AND (:maxAmount IS NULL OR amount <= :maxAmount)
    """
    )
    fun getTotalFilteredAmount(
        startDate: Long?,
        endDate: Long?,
        minAmount: Double?,
        maxAmount: Double?
    ): Flow<Double>

    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun sortByDateDesc(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY date ASC")
    fun sortByDateAsc(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY title COLLATE NOCASE ASC")
    fun sortByTitleAsc(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY title COLLATE NOCASE DESC")
    fun sortByTitleDesc(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY amount DESC")
    fun sortByAmountDesc(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY amount ASC")
    fun sortByAmountAsc(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY category COLLATE NOCASE ASC")
    fun sortByCategoryAsc(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY category COLLATE NOCASE DESC")
    fun sortByCategoryDesc(): Flow<List<ExpenseEntity>>
}