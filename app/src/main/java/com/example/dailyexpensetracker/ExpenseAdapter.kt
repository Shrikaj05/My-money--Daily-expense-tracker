package com.example.dailyexpensetracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ExpenseAdapter(
    private var expenses: List<Expense>,
    private val onDeleteClick: ((Expense) -> Unit)? = null
) : RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_expense, parent, false)
        return ExpenseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val expense = expenses[position]
        holder.tvExpenseName.text = expense.description
        holder.tvAmount.text = "₹${String.format("%.2f", expense.amount)}"
        holder.tvCategory.text = "${expense.category} • ${expense.date} ${expense.time}"
        
        holder.btnDelete.setOnClickListener {
            onDeleteClick?.invoke(expense)
        }
    }

    override fun getItemCount() = expenses.size

    fun updateData(newList: List<Expense>) {
        expenses = newList
        notifyDataSetChanged()
    }

    class ExpenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvExpenseName: TextView = itemView.findViewById(R.id.tvExpenseName)
        val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
    }
}
