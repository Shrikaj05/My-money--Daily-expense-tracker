package com.example.dailyexpensetracker

import android.content.Context
import java.text.SimpleDateFormat
import java.util.*

object ExpenseRepository {
    val expenses = mutableListOf<Expense>()

    fun loadFromDb(context: Context) {
        val db = DatabaseHelper(context)
        val list = db.getAllExpenses()
        expenses.clear()
        expenses.addAll(list)
        
        // Ensure rich history if empty
        if (expenses.isEmpty()) {
            addDummyData(context)
        }
    }

    private fun addDummyData(context: Context) {
        val db = DatabaseHelper(context)
        val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val sdfTime = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val categories = listOf("Food", "Coffee", "Transport", "Shopping", "Groceries", "Entertainment", "Health", "Bills", "Other")
        val random = Random()
        
        // Generate data for the last 120 days to ensure every month/week is filled
        val calendar = Calendar.getInstance()
        for (i in 0 until 120) {
            val dateStr = sdfDate.format(calendar.time)
            
            // Add at least 1-3 expenses for EVERY day
            val itemsPerDay = random.nextInt(3) + 1
            for (j in 0 until itemsPerDay) {
                val category = categories[random.nextInt(categories.size)]
                val amount = (random.nextInt(500) + 100).toDouble()
                val description = "Lunch/Misc $category"
                
                // Random time during the day
                val tempCal = calendar.clone() as Calendar
                tempCal.set(Calendar.HOUR_OF_DAY, random.nextInt(24))
                tempCal.set(Calendar.MINUTE, random.nextInt(60))
                val timeStr = sdfTime.format(tempCal.time)
                
                db.insertExpense(Expense(
                    date = dateStr, 
                    time = timeStr,
                    category = category, 
                    amount = amount, 
                    description = description,
                    type = "Expense", // Missing parameter fixed
                    paymentMethod = if (random.nextBoolean()) "Card" else "Wallet" // Missing parameter fixed
                ))
            }
            // Move back exactly one day
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }
        
        // Ensure admin user exists
        db.insertUser("admin@mail.com", "admin123")
        
        // Final sync
        val list = db.getAllExpenses()
        expenses.clear()
        expenses.addAll(list)
    }
}
