package com.example.expensetracker.domain.usecases

import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.repositories.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import java.text.Normalizer
import javax.inject.Inject

class SortExpensesUseCase @Inject constructor(
    private val repository: ExpenseRepository
){
    operator fun invoke(sortOption: SortOption): Flow<List<Expense>> {
        return when(sortOption) {
            is SortOption.AmountAsc -> repository.sortByAmountAsc()
            is SortOption.AmountDesc -> repository.sortByAmountDesc()
            is SortOption.CategoryAsc -> repository.sortByCategoryAsc()
            is SortOption.CategoryDesc -> repository.sortByCategoryDesc()
            is SortOption.DateAsc -> repository.sortByDateAsc()
            is SortOption.DateDesc -> repository.sortByDateDesc()
            is SortOption.TitleAsc -> repository.sortByTitleAsc()
            is SortOption.TitleDesc -> repository.sortByTitleDesc()
        }
    }
}

sealed class SortOption {
    object DateDesc : SortOption()
    object DateAsc : SortOption()
    object TitleAsc : SortOption()
    object TitleDesc : SortOption()
    object AmountDesc : SortOption()
    object AmountAsc : SortOption()
    object CategoryAsc : SortOption()
    object CategoryDesc : SortOption()
}