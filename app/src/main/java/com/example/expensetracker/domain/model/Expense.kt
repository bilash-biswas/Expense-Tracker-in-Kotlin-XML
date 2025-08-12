package com.example.expensetracker.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Expense(
    val id: Long? = null,
    val title: String,
    val amount: Double,
    val category: String,
    val date: Long,
    val description: String? = null,
    val order: Int = 0
) : Parcelable
