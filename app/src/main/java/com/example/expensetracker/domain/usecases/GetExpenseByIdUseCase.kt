package com.example.expensetracker.domain.usecases

import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.repositories.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetExpenseByIdUseCase @Inject constructor(private val repository: ExpenseRepository) {
    operator fun invoke(id: Long): Flow<Expense?> = repository.getExpenseById(id)
}