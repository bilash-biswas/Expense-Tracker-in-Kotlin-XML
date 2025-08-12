package com.example.expensetracker.domain.usecases

import com.example.expensetracker.data.local.entity.ExpenseEntity
import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.repositories.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllExpenseUseCase @Inject constructor(private val repository: ExpenseRepository) {
    operator fun invoke(): Flow<List<Expense>> = repository.getAllExpense()
}