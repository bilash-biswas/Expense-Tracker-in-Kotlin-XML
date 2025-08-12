package com.example.expensetracker.domain.usecases

import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.repositories.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetExpenseByDateUseCase @Inject constructor(private val repository: ExpenseRepository) {
    operator fun invoke(date: Long): Flow<List<Expense>> = repository.getExpenseByDate(date)
}