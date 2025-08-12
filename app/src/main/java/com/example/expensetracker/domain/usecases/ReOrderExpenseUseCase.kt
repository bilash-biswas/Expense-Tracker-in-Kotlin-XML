package com.example.expensetracker.domain.usecases

import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.repositories.ExpenseRepository
import jakarta.inject.Inject

class ReOrderExpenseUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository
){
    operator fun invoke(newOrder: List<Expense>) {
        expenseRepository.reorderExpenses(newOrder)
    }
}