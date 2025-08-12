package com.example.expensetracker.presentation.ui.expenseslist

import com.example.expensetracker.presentation.viewmodels.ExpenseViewModel
import com.example.expensetracker.presentation.common.ExpensesAdapter
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.graphics.Canvas
import android.os.Bundle
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.expensetracker.R
import com.example.expensetracker.databinding.FragmentExpenseListBinding
import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.model.ExpenseFilter
import com.example.expensetracker.domain.usecases.SortOption
import com.example.expensetracker.presentation.ui.filter.ExpenseFilterBottomSheet
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.math.abs

@AndroidEntryPoint
class ExpensesListFragment : Fragment() {
    private var _binding: FragmentExpenseListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ExpenseViewModel by viewModels()
    private lateinit var expensesAdapter: ExpensesAdapter
    private var filterBottomSheet: ExpenseFilterBottomSheet? = null

    private var recentlyDeletedItem: Expense? = null
    private var recentlyDeletedPosition: Int = -1

    private var searchView: SearchView? = null
    private var searchMenuItem: MenuItem? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExpenseListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        observeState()

    }

    @Deprecated("Deprecated in Java")
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.expenses_list_menu, menu)
        searchMenuItem = menu.findItem(R.id.action_search)
        searchView = searchMenuItem?.actionView as? SearchView

        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener{
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.updateSearchQuery(newText.orEmpty())
                if (newText.isNullOrEmpty()) {
                    binding.emptyState.root.visibility = View.GONE
                }
                return true
            }

        })

        if (viewModel.state.value.searchQuery.isNotEmpty()) {
            searchMenuItem?.expandActionView()
            searchView?.setQuery(viewModel.state.value.searchQuery, false)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_filter -> {
                showFilterDialog()
                true
            }
            R.id.action_sort -> {
                showSortDialog()
                true
            }
            R.id.action_sort_amount_asc -> {
                viewModel.setSortOption(SortOption.AmountAsc)
                true
            }
            R.id.action_sort_amount_desc -> {
                viewModel.setSortOption(SortOption.AmountDesc)
                true
            }
            R.id.action_sort_date_asc -> {
                viewModel.setSortOption(SortOption.DateAsc)
                true
            }
            R.id.action_sort_date_desc -> {
                viewModel.setSortOption(SortOption.DateDesc)
                true
            }
            R.id.action_sort_category -> {
                viewModel.setSortOption(SortOption.CategoryAsc)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showSortDialog() {
        val currentSort = viewModel.state.value.currentSortOption
        val items = arrayOf(
            SortItem(R.string.sort_amount_asc, SortOption.AmountAsc, currentSort),
            SortItem(R.string.sort_amount_desc, SortOption.AmountDesc, currentSort),
            SortItem(R.string.sort_date_asc, SortOption.DateAsc, currentSort),
            SortItem(R.string.sort_date_desc, SortOption.DateDesc, currentSort),
            SortItem(R.string.sort_category_asc, SortOption.CategoryAsc, currentSort),
            SortItem(R.string.sort_category_desc, SortOption.CategoryDesc, currentSort)
        )

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.sort_by))
            .setSingleChoiceItems(
                items.map { getString(it.titleRes) }.toTypedArray(),
                items.indexOfFirst { it.option == currentSort }
            ) { dialog, which ->
                viewModel.setSortOption(items[which].option)
                dialog.dismiss()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private data class SortItem(
        val titleRes: Int,
        val option: SortOption,
        val currentSort: SortOption
    )


    private fun setupUI() {
        setupRecyclerView()
        setupClickListeners()
    }


    private fun setupRecyclerView() {
        expensesAdapter = ExpensesAdapter(
            onItemClick = { expense ->
                navigateToAddEditFragment(expense)
            },
            onItemDelete = { expense ->
                viewModel.deleteExpense(expense)
                showUndoSnackbar(expense)
            }
        )

        binding.rvExpenses.apply {
            adapter = expensesAdapter
            layoutManager = LinearLayoutManager(requireContext())
            setHasFixedSize(true)
            addItemDecoration(
                DividerItemDecoration(
                    requireContext(),
                    DividerItemDecoration.VERTICAL
                )
            )
        }
        setupSwipeAndDrag()
    }

    private fun setupSwipeAndDrag() {
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun getMovementFlags(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ): Int {
                val dragFlags = ItemTouchHelper.UP or ItemTouchHelper.DOWN
                val swipeFlags = ItemTouchHelper.START or ItemTouchHelper.END
                return makeMovementFlags(dragFlags, swipeFlags)
            }
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) : Boolean {
                val fromPos = viewHolder.adapterPosition
                val toPos = target.adapterPosition
                expensesAdapter.moveItem(fromPos, toPos)
                return true
            }

            override fun onSwiped(
                viewHolder: RecyclerView.ViewHolder,
                direction: Int
            ) {
                val position = viewHolder.adapterPosition
                val expense = expensesAdapter.currentList[position]
                expensesAdapter.removeItem(position)
                viewModel.deleteExpense(expense)
                showUndoSnackbar(expense)
            }
            override fun onSelectedChanged(viewHolder: RecyclerView.ViewHolder?, actionState: Int) {
                super.onSelectedChanged(viewHolder, actionState)
                when (actionState) {
                    ItemTouchHelper.ACTION_STATE_DRAG -> {
                        viewHolder?.itemView?.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    }
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val itemView = viewHolder.itemView
                val background = itemView.findViewById<View>(R.id.viewBackground)

                if (dX > 0) {
                    background.setBackgroundResource(R.drawable.bg_swipe_delete)
                } else {
                    background.setBackgroundResource(R.drawable.bg_swipe_delete)
                }

                background.visibility = View.VISIBLE
                background.alpha = abs(dX) / itemView.width.toFloat()
                itemView.translationX = dX
                super.onChildDraw(
                    c,
                    recyclerView,
                    viewHolder,
                    dX,
                    dY,
                    actionState,
                    isCurrentlyActive
                )
            }

            override fun clearView(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ) {
                val foreground = viewHolder.itemView.findViewById<View>(R.id.root)
                val background = viewHolder.itemView.findViewById<View>(R.id.viewBackground)
                foreground.translationX = 0f
                background.visibility = View.INVISIBLE
                background.alpha = 0f
                super.clearView(recyclerView, viewHolder)
                viewHolder.itemView.alpha = 1.0f
            }

        })

        itemTouchHelper.attachToRecyclerView(binding.rvExpenses)
    }

    private fun setupClickListeners() {
        binding.fabAddExpense.setOnClickListener {
            navigateToAddEditFragment(null)
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect { state ->
                        updateUi(state)
                    }
                }
            }
        }
    }

    @SuppressLint("StringFormatInvalid")
    private fun updateUi(state: ExpenseViewModel.ExpenseState) {
        val currentList = when {
            state.isSearching || state.filter != ExpenseFilter() -> state.filteredExpenses
            else -> state.allExpenses
        }.toList()
        expensesAdapter.submitList(currentList)


        binding.totalExpenses.text= "Total Expenses: " + state.totalExpense.toString()

        binding.progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE

        when {
            state.allExpenses.isEmpty() && !state.isLoading -> showEmptyState(R.string.no_expenses)
            state.filteredExpenses.isEmpty() && state.filter != ExpenseFilter() ->
                showEmptyState(R.string.no_filtered_expenses)
            else -> showExpenseList()
        }

        state.error.let { error ->
            viewModel.clearError()
        }
    }

    private fun showEmptyState(messageRes: Int) {
        binding.rvExpenses.visibility = View.GONE
        binding.emptyState.root.visibility = View.VISIBLE
        binding.emptyState.textEmptyMessage.setText(messageRes)
    }

    private fun showExpenseList() {
        binding.rvExpenses.visibility = View.VISIBLE
        binding.emptyState.root.visibility = View.GONE
    }

    private fun showFilterDialog() {
        if (filterBottomSheet?.isAdded == true || isStateSaved) {
            return
        }

        filterBottomSheet?.dismiss()

        filterBottomSheet = ExpenseFilterBottomSheet.newInstance(
            initialFilter = viewModel.state.value.filter,
            onFilterApplied = { filter ->
                viewModel.updateFilter(filter)
            },
            onClearFilters = {
                viewModel.clearFilters()
            }
        )
        childFragmentManager.executePendingTransactions()
        if (!childFragmentManager.isStateSaved) {
            filterBottomSheet?.show(childFragmentManager, "ExpenseFilterBottomSheet")
        }
    }

    private fun navigateToAddEditFragment(expense: Expense?) {
        findNavController().navigate(
            ExpensesListFragmentDirections.actionExpensesListFragment2ToAddExpenseFragment(
                expenseToEdit = expense
            )
        )
    }

    private fun showDeleteConfirmation(expense: Expense) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.delete_expense))
            .setMessage(getString(R.string.delete_expense_confirmation))
            .setPositiveButton(getString(R.string.delete_expense)) { _, _ ->
                viewModel.deleteExpense(expense)
                showUndoSnackbar(expense)
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun showUndoSnackbar(expense: Expense) {
        recentlyDeletedItem = expense
        recentlyDeletedPosition = expensesAdapter.currentList.indexOfFirst { it.id == expense.id }

        Snackbar.make(binding.root, getString(R.string.expense_deleted), Snackbar.LENGTH_LONG)
            .setAction(getString(R.string.undo)) {
                recentlyDeletedItem?.let { item ->
                    viewModel.addExpense(item)
                    if (recentlyDeletedPosition != -1) {
                        expensesAdapter.restoreItem(item, recentlyDeletedPosition)
                    }
                }
            }
            .setAnchorView(binding.fabAddExpense)
            .show()
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setAction(getString(R.string.dismiss)) {
                viewModel.clearError()
            }
            .setAnchorView(binding.fabAddExpense)
            .show()
    }

    override fun onDestroyView() {
        filterBottomSheet?.dismiss()
        filterBottomSheet = null
        _binding = null
        super.onDestroyView()
    }
}