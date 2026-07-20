package com.example.dailyexpensetracker

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.TextView
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.*

class DashboardActivity : AppCompatActivity() {

    private lateinit var tvTotalExpensesValue: TextView
    private lateinit var tvTodayExpenseValue: TextView
    private lateinit var tvWeeklyExpenseValue: TextView
    private lateinit var tvMonthExpenseValue: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        // Initial load from DB
        ExpenseRepository.loadFromDb(this)

        tvTotalExpensesValue = findViewById(R.id.tvTotalExpensesValue)
        tvTodayExpenseValue = findViewById(R.id.tvTodayExpenseValue)
        tvWeeklyExpenseValue = findViewById(R.id.tvWeeklyExpenseValue)
        tvMonthExpenseValue = findViewById(R.id.tvMonthExpenseValue)

        val cvAddExpense = findViewById<MaterialCardView>(R.id.cvAddExpense)
        val cvHistory = findViewById<MaterialCardView>(R.id.cvHistory)
        val cvSummary = findViewById<MaterialCardView>(R.id.cvSummary)
        val cvViewExpenses = findViewById<MaterialCardView>(R.id.cvViewExpenses)
        
        val cvToday = findViewById<MaterialCardView>(R.id.cvToday)
        val cvWeekly = findViewById<MaterialCardView>(R.id.cvWeekly)
        val cvMonthly = findViewById<MaterialCardView>(R.id.cvMonthly)

        cvAddExpense.setOnClickListener { startActivity(Intent(this, AddExpenseActivity::class.java)) }
        cvViewExpenses.setOnClickListener { startActivity(Intent(this, ViewExpensesActivity::class.java)) }
        cvSummary.setOnClickListener { startActivity(Intent(this, SummaryActivity::class.java)) }
        cvHistory.setOnClickListener { startActivity(Intent(this, CalendarActivity::class.java)) }
        
        // Pass a range type to CalendarActivity to show relevant data
        cvToday.setOnClickListener { 
            val intent = Intent(this, CalendarActivity::class.java)
            intent.putExtra("RANGE", "today")
            startActivity(intent) 
        }
        cvWeekly.setOnClickListener { 
            val intent = Intent(this, CalendarActivity::class.java)
            intent.putExtra("RANGE", "weekly")
            startActivity(intent) 
        }
        cvMonthly.setOnClickListener { 
            val intent = Intent(this, CalendarActivity::class.java)
            intent.putExtra("RANGE", "monthly")
            startActivity(intent) 
        }
    }

    override fun onResume() {
        super.onResume()
        ExpenseRepository.loadFromDb(this)
        updateDashboardStats()
    }

    private fun updateDashboardStats() {
        val allExpenses = ExpenseRepository.expenses
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val now = Calendar.getInstance()
        val todayStr = sdf.format(now.time)

        // 1. Total
        tvTotalExpensesValue.text = "₹${String.format("%.2f", allExpenses.sumOf { it.amount })}"

        // 2. Today
        val todayTotal = allExpenses.filter { it.date == todayStr }.sumOf { it.amount }
        tvTodayExpenseValue.text = "₹${String.format("%.2f", todayTotal)}"

        // 3. Weekly (Last 7 days)
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -7)
        val weekAgoDate = calendar.time
        
        val weeklyTotal = allExpenses.filter {
            try {
                val expenseDate = sdf.parse(it.date)!!
                expenseDate.after(weekAgoDate) || it.date == todayStr
            } catch (e: Exception) { false }
        }.sumOf { it.amount }
        tvWeeklyExpenseValue.text = "₹${String.format("%.2f", weeklyTotal)}"

        // 4. Monthly (Current Month)
        val currentMonth = now.get(Calendar.MONTH)
        val currentYear = now.get(Calendar.YEAR)
        
        val monthTotal = allExpenses.filter {
            try {
                val expenseDate = sdf.parse(it.date)!!
                val expCal = Calendar.getInstance()
                expCal.time = expenseDate
                expCal.get(Calendar.MONTH) == currentMonth && expCal.get(Calendar.YEAR) == currentYear
            } catch (e: Exception) { false }
        }.sumOf { it.amount }
        tvMonthExpenseValue.text = "₹${String.format("%.2f", monthTotal)}"
    }
}
