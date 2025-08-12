package com.example.expensetracker.presentation.ui.addexpense

import com.example.expensetracker.presentation.viewmodels.ExpenseViewModel
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.expensetracker.R
import com.example.expensetracker.databinding.FragmentAddExpenseBinding
import com.example.expensetracker.domain.model.Expense
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AddExpenseFragment : Fragment() {
    private var _binding: FragmentAddExpenseBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ExpenseViewModel by viewModels()
    private val args: AddExpenseFragmentArgs by navArgs()
    private var expenseToEdit: Expense? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        (activity as? AppCompatActivity)?.supportActionBar?.hide()
        expenseToEdit = args.expenseToEdit
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddExpenseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        setupClickListeners()
    }

    private fun setupUI() {
        setupCategoryDropdown()
        setupEditMode()
    }

    private fun setupEditMode() {
        if (expenseToEdit!=null) {
            binding.tvHeader.text = "Update Expense"
        }else {
            binding.tvHeader.text = "Add Expense"
        }
        expenseToEdit?.let { expense ->
            with(binding) {
                etTitle.setText(expense.title)
                etAmount.setText(expense.amount.toString())
                actvCategory.setText(expense.category, false)
                etDescription.setText(expense.description)
                btnSave.text = getString(R.string.update_expense)
                btnDelete.visibility = View.VISIBLE
            }
        } ?: run {
            binding.btnDelete.visibility = View.GONE
        }
    }

    private fun setupCategoryDropdown() {
        val categories = resources.getStringArray(R.array.expense_categories)
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            categories
        )
        binding.actvCategory.setAdapter(adapter)
    }

    private fun setupClickListeners() {
        binding.apply {
            btnSave.setOnClickListener { saveExpense() }
            btnDelete.setOnClickListener { showDeleteConfirmationDialog() }
            actvCategory.setOnClickListener { actvCategory.showDropDown() }
        }
    }

    private fun showDeleteConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.delete_expense))
            .setMessage(getString(R.string.delete_expense_confirmation))
            .setPositiveButton(getString(R.string.yes)) { _, _ -> deleteExpense() }
            .setNegativeButton(getString(R.string.no), null)
            .show()
    }

    private fun deleteExpense() {
        expenseToEdit?.let { expense ->
            viewModel.deleteExpense(expense)
            showToast(getString(R.string.expense_deleted))
            navigateBack()
        }
    }

    private fun saveExpense() {
        if (!validateInput()) return

        val expense = createOrUpdateExpense()

        try {
            if (expenseToEdit != null) {
                viewModel.updateExpense(expense)
                showToast(getString(R.string.expense_updated))
            } else {
                viewModel.addExpense(expense)
                showToast(getString(R.string.expense_added))
            }
        }catch (e: Exception) {
            showToast("Error: ${e.message}")
        }

        navigateBack()
    }

    private fun validateInput(): Boolean {
        return when {
            binding.etTitle.text!!.isBlank() -> {
                binding.etTitle.error = getString(R.string.title_required)
                false
            }
            binding.etAmount.text!!.isBlank() || binding.etAmount.text.toString().toDouble() <= 0 -> {
                binding.etAmount.error = getString(R.string.amount_invalid)
                false
            }
            binding.actvCategory.text.isBlank() -> {
                binding.actvCategory.error = getString(R.string.category_required)
                false
            }
            else -> true
        }
    }

    private fun createOrUpdateExpense(): Expense {
        return expenseToEdit?.copy(
            title = binding.etTitle.text.toString(),
            amount = binding.etAmount.text.toString().toDouble(),
            category = binding.actvCategory.text.toString(),
            description = binding.etDescription.text.toString()
        ) ?: Expense(
            title = binding.etTitle.text.toString(),
            amount = binding.etAmount.text.toString().toDouble(),
            category = binding.actvCategory.text.toString(),
            date = System.currentTimeMillis(),
            description = binding.etDescription.text.toString(),
            order = viewModel.state.value.allExpenses.size + 1
        )
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun navigateBack() {
        findNavController().popBackStack()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}