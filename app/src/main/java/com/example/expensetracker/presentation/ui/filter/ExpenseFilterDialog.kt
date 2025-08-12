package com.example.expensetracker.presentation.ui.filter

import android.app.DatePickerDialog
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import com.example.expensetracker.R
import com.example.expensetracker.databinding.DialogExpenseFilterBinding
import com.example.expensetracker.domain.model.ExpenseFilter
import com.example.expensetracker.presentation.viewmodels.ExpenseViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.chip.Chip
import com.google.android.material.textfield.TextInputEditText
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class ExpenseFilterBottomSheet : BottomSheetDialogFragment() {
    private var _binding: DialogExpenseFilterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ExpenseViewModel by activityViewModels()
    private val categories = listOf("Food", "Transport", "Entertainment", "Bills", "Shopping", "Other")

    private var startDate: Long? = null
    private var endDate: Long? = null

    private var onFilterApplied: ((ExpenseFilter) -> Unit)? = null
    private var onClearFilters: (() -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogExpenseFilterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        observeCurrentFilter()
    }

    private fun setupUI() {
        setupCategoryChips()
        setupDatePickers()
        setupButtons()
    }

    private fun observeCurrentFilter() {
        viewModel.state.value.filter.let { filter ->
            categories.forEach { category ->
                (0 until binding.chipGroupCategories.childCount)
                    .map { binding.chipGroupCategories.getChildAt(it) as? Chip }
                    .firstOrNull { it?.text == category }
                    ?.isChecked = true
            }

            filter.minAmount?.let { binding.etMinAmount.setText(it.toString()) }
            filter.maxAmount?.let { binding.etMaxAmount.setText(it.toString()) }

            startDate = filter.startDate
            endDate = filter.endDate

            startDate?.let { updateDateButton(binding.btnStartDate, it) }
            endDate?.let { updateDateButton(binding.btnEndDate, it) }
        }
    }

    private fun setupCategoryChips() {
        binding.chipGroupCategories.removeAllViews()
        categories.forEach { category ->
            Chip(requireContext()).apply {
                text = category
                isCheckable = true
                isCheckedIconVisible = false
                setEnsureMinTouchTargetSize(false)
                chipBackgroundColor = ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.black)
                )
                setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                binding.chipGroupCategories.addView(this)
            }
        }
    }

    private fun updateDateButton(button: TextInputEditText, timestamp: Long) {
        button.setText(
            SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(timestamp))
        )
    }

    private fun setupDatePickers() {
        binding.btnStartDate.setOnClickListener { showDatePicker(true) }
        binding.btnEndDate.setOnClickListener { showDatePicker(false) }
    }

    private fun showDatePicker(isStartDate: Boolean) {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = if (isStartDate) startDate ?: System.currentTimeMillis()
            else endDate ?: System.currentTimeMillis()
        }

        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                val selectedDate = Calendar.getInstance().apply {
                    set(year, month, day)
                }.timeInMillis

                if (isStartDate) {
                    handleStartDateSelection(selectedDate)
                } else {
                    handleEndDateSelection(selectedDate)
                }
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.maxDate = System.currentTimeMillis()
        }.show()
    }

    private fun handleStartDateSelection(date: Long) {
        startDate = date
        updateDateButton(binding.btnStartDate, date)
        if (endDate != null && endDate!! < date) {
            endDate = date
            updateDateButton(binding.btnEndDate, date)
        }
    }

    private fun handleEndDateSelection(date: Long) {
        endDate = date
        updateDateButton(binding.btnEndDate, date)
        if (startDate != null && startDate!! > date) {
            startDate = date
            updateDateButton(binding.btnStartDate, date)
        }
    }

    private fun setupButtons() {
        binding.btnClear.setOnClickListener {
            clearFilters()
            onClearFilters?.invoke()
            dismiss()
        }

        binding.btnApply.setOnClickListener {
            onFilterApplied?.invoke(createFilter())
            dismiss()
        }
    }

    private fun clearFilters() {
        binding.chipGroupCategories.clearCheck()
        binding.etMinAmount.text?.clear()
        binding.etMaxAmount.text?.clear()
        startDate = null
        endDate = null
        updateDateButton(binding.btnStartDate, System.currentTimeMillis())
        updateDateButton(binding.btnEndDate, System.currentTimeMillis())
    }

    private fun createFilter(): ExpenseFilter {
        val selectedCategories = (0 until binding.chipGroupCategories.childCount)
            .mapNotNull { binding.chipGroupCategories.getChildAt(it) as? Chip }
            .filter { it.isChecked }
            .map { it.text.toString() }
            .takeIf { it.isNotEmpty() }

        return ExpenseFilter(
            startDate = startDate,
            endDate = endDate,
            minAmount = binding.etMinAmount.text.toString().toDoubleOrNull(),
            maxAmount = binding.etMaxAmount.text.toString().toDoubleOrNull(),
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.getParcelable<ExpenseFilter>("initial_filter")?.let {
            viewModel.updateFilter(it)
        }
    }

    companion object {
        private const val TAG = "ExpenseFilterBottomSheet"

        fun newInstance(
            initialFilter: ExpenseFilter,
            onFilterApplied: (ExpenseFilter) -> Unit,
            onClearFilters: () -> Unit
        ): ExpenseFilterBottomSheet {
            return ExpenseFilterBottomSheet().apply {
                arguments = Bundle().apply {
                    putParcelable("initial_filter", initialFilter)
                }
                this.onFilterApplied = onFilterApplied
                this.onClearFilters = onClearFilters
            }
        }
    }
}