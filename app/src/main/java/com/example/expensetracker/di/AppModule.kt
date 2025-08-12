package com.example.expensetracker.di

import android.content.Context
import com.example.expensetracker.data.local.dao.ExpenseDao
import com.example.expensetracker.data.local.database.ExpenseDatabase
import com.example.expensetracker.data.repositories.ExpenseRepositoryImpl
import com.example.expensetracker.domain.repositories.ExpenseRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideExpenseDatabase(@ApplicationContext context: Context) : ExpenseDatabase {
        return ExpenseDatabase.getDatabase(context)
    }

    @Provides
    fun provideExpenseDao(expenseDatabase: ExpenseDatabase) = expenseDatabase.expenseDao()


    @Provides
    @Singleton
    fun provideExpenseRepository(expenseDao: ExpenseDao) : ExpenseRepository {
        return ExpenseRepositoryImpl(expenseDao)
    }

}