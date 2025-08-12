package com.example.expensetracker.domain.usecases

import com.example.expensetracker.domain.repositories.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTotalExpenseUseCase @Inject constructor(private val repository: ExpenseRepository) {
    operator fun invoke(): Flow<Double> = repository.getTotalExpense()
}