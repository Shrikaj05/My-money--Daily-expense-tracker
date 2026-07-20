package com.example.dailyexpensetracker

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.*

class AddExpenseActivity : AppCompatActivity() {

    private var selectedCategory: String = "Food" // Default

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_expense)

        val etExpenseName = findViewById<TextInputEditText>(R.id.etExpenseName)
        val etAmount = findViewById<TextInputEditText>(R.id.etAmount)
        val rvCategoryPicker = findViewById<RecyclerView>(R.id.rvCategoryPicker)
        val btnSaveExpense = findViewById<MaterialButton>(R.id.btnSaveExpense)

        val categories = listOf(
            Category("Food", R.drawable.ic_food, "#FFF3E0"), 
            Category("Coffee", R.drawable.ic_coffee, "#EFEBE9"), 
            Category("Transport", R.drawable.ic_transport, "#E3F2FD"), 
            Category("Shopping", R.drawable.ic_shopping, "#F3E5F5"), 
            Category("Groceries", R.drawable.ic_groceries, "#E8F5E9"), 
            Category("Entertainment", R.drawable.ic_entertainment, "#FFFDE7"), 
            Category("Health", R.drawable.ic_health, "#FFEBEE"), 
            Category("Bills", R.drawable.ic_bills, "#E0F2F1"), 
            Category("Other", R.drawable.ic_other, "#ECEFF1") 
        )

        // Setup Grid
        rvCategoryPicker.layoutManager = GridLayoutManager(this, 3)
        rvCategoryPicker.adapter = CategoryPickerAdapter(categories) { category ->
            selectedCategory = category.name
        }

        btnSaveExpense.setOnClickListener {
            val expenseName = etExpenseName.text.toString()
            val amountStr = etAmount.text.toString()

            if (expenseName.isNotEmpty() && amountStr.isNotEmpty()) {
                try {
                    val amount = amountStr.toDouble()
                    val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val sdfTime = SimpleDateFormat("hh:mm a", Locale.getDefault())
                    val currentDate = sdfDate.format(Date())
                    val currentTime = sdfTime.format(Date())
                    
                    val expense = Expense(
                        date = currentDate,
                        time = currentTime,
                        category = selectedCategory,
                        amount = amount,
                        description = expenseName,
                        type = "Expense", // Default for this screen
                        paymentMethod = "Wallet" // Default
                    )
                    
                    val db = DatabaseHelper(this)
                    val result = db.insertExpense(expense)
                    
                    if (result != -1L) {
                        // Refresh the repository list from DB to keep it in sync
                        ExpenseRepository.loadFromDb(this)
                        Toast.makeText(this, "Expense Saved!", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, "Error saving expense", Toast.LENGTH_SHORT).show()
                    }
                } catch (_: NumberFormatException) {
                    Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            }
        }
    }

    data class Category(val name: String, val iconRes: Int, val colorHex: String)

    inner class CategoryPickerAdapter(
        private val list: List<Category>,
        private val onSelect: (Category) -> Unit
    ) : RecyclerView.Adapter<CategoryPickerAdapter.ViewHolder>() {

        private var selectedPos = 0

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val card: MaterialCardView = view.findViewById(R.id.cardCategory)
            val icon: ImageView = view.findViewById(R.id.ivCategoryIcon)
            val name: TextView = view.findViewById(R.id.tvCategoryName)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_category_picker, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = list[position]
            holder.name.text = item.name
            holder.icon.setImageResource(item.iconRes)

            // Base color for the category
            val baseColor = Color.parseColor(item.colorHex)
            
            if (selectedPos == position) {
                holder.card.strokeWidth = 6
                holder.card.strokeColor = Color.parseColor("#1A237E") 
                holder.card.setCardBackgroundColor(baseColor)
                holder.card.cardElevation = 12f
            } else {
                holder.card.strokeWidth = 0
                holder.card.setCardBackgroundColor(baseColor)
                holder.card.cardElevation = 4f
            }

            holder.itemView.setOnClickListener {
                val oldPos = selectedPos
                selectedPos = holder.adapterPosition
                notifyItemChanged(oldPos)
                notifyItemChanged(selectedPos)
                onSelect(item)
            }
        }

        override fun getItemCount() = list.size
    }
}
