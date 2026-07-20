package com.example.dailyexpensetracker

data class Expense(
    val id: Int = 0,
    val date: String,
    val time: String,
    val category: String,
    val amount: Double,
    val description: String,
    val type: String, // "Income" or "Expense"
    val paymentMethod: String // "Card" or "Wallet"
)
