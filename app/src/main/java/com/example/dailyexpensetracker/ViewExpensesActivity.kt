package com.example.dailyexpensetracker

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ViewExpensesActivity : AppCompatActivity() {
    private lateinit var adapter: ExpenseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_expenses)

        val rvExpenses = findViewById<RecyclerView>(R.id.rvExpenses)
        rvExpenses.layoutManager = LinearLayoutManager(this)
        
        adapter = ExpenseAdapter(ExpenseRepository.expenses.toMutableList()) { expense ->
            val db = DatabaseHelper(this)
            db.deleteExpense(expense.id)
            ExpenseRepository.loadFromDb(this)
            adapter.updateData(ExpenseRepository.expenses)
        }
        rvExpenses.adapter = adapter
    }
}
