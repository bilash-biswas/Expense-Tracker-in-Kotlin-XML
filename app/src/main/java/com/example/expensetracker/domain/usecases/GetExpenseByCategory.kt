package com.example.expensetracker.domain.usecases

import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.repositories.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetExpenseByCategory @Inject constructor(private val repository: ExpenseRepository) {
    operator fun invoke(category: String): Flow<List<Expense>> = repository.getExpenseByCategory(category)
}