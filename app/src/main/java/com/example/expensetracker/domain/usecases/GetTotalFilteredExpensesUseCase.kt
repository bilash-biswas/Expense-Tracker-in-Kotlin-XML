package com.example.expensetracker.domain.usecases

import com.example.expensetracker.domain.model.ExpenseFilter
import com.example.expensetracker.domain.repositories.ExpenseRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetTotalFilteredExpensesUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    operator fun invoke(filter: ExpenseFilter): Flow<Double> {
        return repository.getTotalFilteredExpenses(filter)
    }
}