package com.example.expensetracker.presentation.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.util.query
import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.model.ExpenseFilter
import com.example.expensetracker.domain.usecases.AddExpenseUseCase
import com.example.expensetracker.domain.usecases.DeleteExpenseUseCase
import com.example.expensetracker.domain.usecases.GetAllExpenseUseCase
import com.example.expensetracker.domain.usecases.GetFilteredExpensesUseCase
import com.example.expensetracker.domain.usecases.GetTotalExpenseUseCase
import com.example.expensetracker.domain.usecases.GetTotalFilteredExpensesUseCase
import com.example.expensetracker.domain.usecases.ReOrderExpenseUseCase
import com.example.expensetracker.domain.usecases.SortExpensesUseCase
import com.example.expensetracker.domain.usecases.SortOption
import com.example.expensetracker.domain.usecases.UpdateExpenseUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val addExpenseUseCase: AddExpenseUseCase,
    private val updateExpenseUseCase: UpdateExpenseUseCase,
    private val deleteExpenseUseCase: DeleteExpenseUseCase,
    private val getAllExpenseUseCase: GetAllExpenseUseCase,
    private val getTotalExpenseUseCase: GetTotalExpenseUseCase,
    private val getFilteredExpensesUseCase: GetFilteredExpensesUseCase,
    private val getTotalFilteredExpensesUseCase: GetTotalFilteredExpensesUseCase,
    private val sortExpensesUseCase: SortExpensesUseCase,
    private val reOrderExpenseUseCase: ReOrderExpenseUseCase
) : ViewModel() {

    sealed class ExpenseError {
        data class Message(val text: String) : ExpenseError()
        data class Exception(val error: Throwable) : ExpenseError()
        object None : ExpenseError()
    }

    data class ExpenseState(
        val allExpenses: List<Expense> = emptyList(),
        val filteredExpenses: List<Expense> = emptyList(),
        val sortedExpenses: List<Expense> = emptyList(),
        val totalExpense: Double = 0.0,
        val totalFilteredExpense: Double = 0.0,
        val filter: ExpenseFilter = ExpenseFilter(),
        val isLoading: Boolean = true,
        val isFiltering: Boolean = false,
        val isSorting: Boolean = false,
        val error: ExpenseError = ExpenseError.None,
        val currentSortOption: SortOption = SortOption.DateDesc,
        val searchQuery: String = "",
        val isSearching: Boolean = false
    )

    private val _state = MutableStateFlow(ExpenseState())
    val state: StateFlow<ExpenseState> = _state

    private val _filter = MutableStateFlow(ExpenseFilter())
    private val _sortOption = MutableStateFlow<SortOption>(SortOption.DateDesc)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            combine(
                getAllExpenseUseCase(),
                getTotalExpenseUseCase(),
                _filter
                    .debounce(300)
                    .flatMapLatest { filter ->
                        combine(
                            getFilteredExpensesUseCase(filter),
                            getTotalFilteredExpensesUseCase(filter)
                        ) { filtered, totalFiltered ->
                            filter to (filtered to totalFiltered)
                        }
                    },
                _sortOption.flatMapLatest { option ->
                    sortExpensesUseCase(option).map { sorted ->
                        Triple(option, sorted, true)
                    }
                },
                _searchQuery.debounce(300)
            ) { allExpenses, totalExpense, filterResult, sortResult, searchQuery  ->
                val (currentSortOption, sortedExpenses, isSorting) = sortResult
                val filter = filterResult.first
                val filteredExpenses = filterResult.second.first
                val totalFilteredExpense = filterResult.second.second

                val filtered = if (filter == ExpenseFilter()) {
                    allExpenses
                } else {
                    getFilteredExpensesUseCase(filter).first()
                }

                val searched = if (searchQuery.isEmpty()) {
                    filtered
                } else {
                    filtered.filter { expense ->
                        expense.title.contains(searchQuery, true) ||
                                expense.description?.contains(searchQuery, true) ?: false ||
                                expense.category.contains(searchQuery, true)
                    }
                }

                ExpenseState(
                    allExpenses = allExpenses,
                    filteredExpenses = filteredExpenses,
                    sortedExpenses = sortedExpenses,
                    totalExpense = totalExpense,
                    totalFilteredExpense = totalFilteredExpense,
                    filter = filter,
                    isLoading = false,
                    isFiltering = filter != ExpenseFilter(),
                    isSorting = isSorting,
                    currentSortOption = currentSortOption,
                    error = ExpenseError.None,
                    searchQuery = searchQuery,
                    isSearching = searchQuery.isNotEmpty()
                )
            }.catch { e ->
                _state.update { it.copy(error = ExpenseError.Exception(e), isLoading = false) }
            }.collect { newState ->
                _state.value = newState
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // In your ExpenseViewModel
    fun reorderExpenses(newOrder: List<Expense>) {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true) }

                // Update with new order indices
                val updatedExpenses = newOrder.mapIndexed { index, expense ->
                    expense.copy(order = index)
                }

                reOrderExpenseUseCase(updatedExpenses)

                // Update UI state
                _state.update { currentState ->
                    val filtered = if (currentState.filter == ExpenseFilter()) {
                        updatedExpenses
                    } else {
                        updatedExpenses
                    }

                    currentState.copy(
                        allExpenses = updatedExpenses,
                        filteredExpenses = filtered,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = ExpenseError.Exception(e),
                        isLoading = false
                    )
                }
                Log.e("Reorder", "Failed to reorder expenses", e)
            }
        }
    }
    fun setSortOption(newOption: SortOption) {
        _sortOption.value = newOption
        _state.update { it.copy(currentSortOption = newOption) }
    }

    fun toggleSortOrder(currentColumn: ExpenseSortOption) {
        _sortOption.value = when (currentColumn) {
            ExpenseSortOption.DATE -> {
                if (_sortOption.value is SortOption.DateAsc) {
                    SortOption.DateDesc
                } else {
                    SortOption.DateAsc
                }
            }
            ExpenseSortOption.TITLE -> {
                if (_sortOption.value is SortOption.TitleAsc) {
                    SortOption.TitleDesc
                } else {
                    SortOption.TitleAsc
                }
            }
            ExpenseSortOption.AMOUNT -> {
                if (_sortOption.value is SortOption.AmountAsc) {
                    SortOption.AmountDesc
                } else {
                    SortOption.AmountAsc
                }
            }
            ExpenseSortOption.CATEGORY -> {
                if (_sortOption.value is SortOption.CategoryAsc) {
                    SortOption.CategoryDesc
                } else {
                    SortOption.CategoryAsc
                }
            }
        }
    }

    fun addExpense(expense: Expense) {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true) }
                withContext(Dispatchers.IO) {
                    addExpenseUseCase(expense)
                }
            } catch (e: Exception) {
                handleError(e)
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true) }
                withContext(Dispatchers.IO) {
                    updateExpenseUseCase(expense)
                }
            } catch (e: Exception) {
                handleError(e)
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true) }
                withContext(Dispatchers.IO) {
                    deleteExpenseUseCase(expense)
                }
            } catch (e: Exception) {
                handleError(e)
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    fun refreshData() {
        observeData()
    }

    private fun handleError(exception: Throwable) {
        _state.update {
            it.copy(
                error = ExpenseError.Exception(exception),
                isLoading = false,
                isFiltering = false,
                isSorting = false
            )
        }
    }

    fun clearError() {
        _state.update { it.copy(error = ExpenseError.None) }
    }

    fun updateFilter(newFilter: ExpenseFilter) {
        _filter.value = newFilter
    }

    fun clearFilters() {
        _filter.value = ExpenseFilter()
    }
}

enum class ExpenseSortOption {
    DATE, TITLE, AMOUNT, CATEGORY
}

enum class SortOrder {
    ASC, DESC
}