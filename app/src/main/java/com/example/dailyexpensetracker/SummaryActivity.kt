package com.example.dailyexpensetracker

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import java.text.SimpleDateFormat
import java.util.*

class SummaryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_summary)

        val pieChart = findViewById<PieChart>(R.id.pieChart)
        val rvSummaryLegend = findViewById<RecyclerView>(R.id.rvSummaryLegend)

        // 1. Process Data - Filter for CURRENT MONTH ONLY
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val now = Calendar.getInstance()
        val currentMonth = now.get(Calendar.MONTH)
        val currentYear = now.get(Calendar.YEAR)

        val monthlyExpenses = ExpenseRepository.expenses.filter {
            try {
                val d = sdf.parse(it.date)!!
                val c = Calendar.getInstance().apply { time = d }
                c.get(Calendar.MONTH) == currentMonth && c.get(Calendar.YEAR) == currentYear
            } catch (e: Exception) { false }
        }

        val totalAmount = monthlyExpenses.sumOf { it.amount }
        val categoryMap = monthlyExpenses.groupBy { it.category }
            .mapValues { it.value.sumOf { exp -> exp.amount } }

        val entries = ArrayList<PieEntry>()
        val legendItems = ArrayList<LegendItem>()
        val colors = ArrayList<Int>()

        val colorMap = mapOf(
            "Food" to R.color.cat_food,
            "Coffee" to R.color.cat_coffee,
            "Transport" to R.color.cat_transport,
            "Shopping" to R.color.cat_shopping,
            "Groceries" to R.color.cat_groceries,
            "Entertainment" to R.color.cat_entertainment,
            "Health" to R.color.cat_health,
            "Bills" to R.color.cat_bills,
            "Other" to R.color.cat_other
        )

        categoryMap.entries.forEach { entry ->
            val colorRes = colorMap[entry.key] ?: R.color.cat_other
            val colorInt = ContextCompat.getColor(this, colorRes)
            val percentage = if (totalAmount > 0) (entry.value / totalAmount * 100).toFloat() else 0f
            
            entries.add(PieEntry(entry.value.toFloat(), entry.key))
            legendItems.add(LegendItem(entry.key, entry.value, percentage, colorInt))
            colors.add(colorInt)
        }

        // 2. Setup Donut Chart
        val dataSet = PieDataSet(entries, "")
        dataSet.colors = colors
        dataSet.setDrawValues(false)

        pieChart.data = PieData(dataSet)
        pieChart.isDrawHoleEnabled = true
        pieChart.setHoleColor(Color.WHITE)
        pieChart.centerText = "Month Total\n₹${String.format("%.2f", totalAmount)}"
        pieChart.setCenterTextSize(16f)
        pieChart.description.isEnabled = false
        pieChart.legend.isEnabled = false
        pieChart.animateY(1000)
        pieChart.invalidate()

        // 3. Setup Legend List
        rvSummaryLegend.layoutManager = LinearLayoutManager(this)
        rvSummaryLegend.adapter = SummaryLegendAdapter(legendItems)
    }

    data class LegendItem(val category: String, val amount: Double, val percentage: Float, val color: Int)

    class SummaryLegendAdapter(private val items: List<LegendItem>) :
        RecyclerView.Adapter<SummaryLegendAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val colorIndicator: View = view.findViewById(R.id.viewColorIndicator)
            val name: TextView = view.findViewById(R.id.tvCategoryName)
            val percent: TextView = view.findViewById(R.id.tvPercentage)
            val amount: TextView = view.findViewById(R.id.tvAmount)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_summary_legend, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.colorIndicator.setBackgroundColor(item.color)
            holder.name.text = item.category
            holder.percent.text = "${String.format("%.1f", item.percentage)}%"
            holder.amount.text = "₹${String.format("%.2f", item.amount)}"
        }

        override fun getItemCount() = items.size
    }
}
