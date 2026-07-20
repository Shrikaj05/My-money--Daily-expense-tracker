package com.example.dailyexpensetracker

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.CalendarView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet
import java.text.SimpleDateFormat
import java.util.*

class CalendarActivity : AppCompatActivity() {

    private lateinit var lineChart: LineChart
    private lateinit var rvDateExpenses: RecyclerView
    private lateinit var tvSelectedDate: TextView
    private lateinit var tvNoExpenses: TextView
    private lateinit var cvCalendar: View
    private lateinit var llGraphView: View
    private lateinit var calendarView: CalendarView
    
    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar)

        lineChart = findViewById(R.id.lineChart)
        rvDateExpenses = findViewById(R.id.rvDateExpenses)
        tvSelectedDate = findViewById(R.id.tvSelectedDate)
        tvNoExpenses = findViewById(R.id.tvNoExpenses)
        cvCalendar = findViewById(R.id.cvCalendar)
        llGraphView = findViewById(R.id.llGraphView)
        calendarView = findViewById(R.id.calendarView)

        rvDateExpenses.layoutManager = LinearLayoutManager(this)

        // Navigation tab clicks
        findViewById<View>(R.id.tvTab7D).setOnClickListener { updateUIForRange("7D") }
        findViewById<View>(R.id.tvTab30D).setOnClickListener { updateUIForRange("30D") }
        findViewById<View>(R.id.tvTab12W).setOnClickListener { updateUIForRange("12W") }
        findViewById<View>(R.id.tvTab6M).setOnClickListener { updateUIForRange("6M") }
        findViewById<View>(R.id.tvTab1Y).setOnClickListener { updateUIForRange("1Y") }

        // Calendar click listener
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val dateStr = String.format("%d-%02d-%02d", year, month + 1, dayOfMonth)
            showDailyList(dateStr)
        }

        // Check if we came from "Weekly" card
        val startRange = intent.getStringExtra("RANGE") ?: "history"
        if (startRange == "weekly") {
            updateUIForRange("7D")
        } else {
            showMonthlyCalendar()
        }
    }

    private fun showMonthlyCalendar() {
        llGraphView.visibility = View.GONE
        cvCalendar.visibility = View.VISIBLE
        tvSelectedDate.text = "Full Transaction History"
        showList(ExpenseRepository.expenses)
    }

    private fun updateUIForRange(range: String) {
        if (range == "7D") {
            // ONLY 7D gets the graph
            llGraphView.visibility = View.VISIBLE
            cvCalendar.visibility = View.GONE
            setupWeeklyGraph()
        } else {
            // All other ranges (Monthly, 1Y, etc.) show the Calendar picker
            showMonthlyCalendar()
        }
    }

    private fun setupWeeklyGraph() {
        val calendar = Calendar.getInstance()
        val endDate = calendar.time
        calendar.add(Calendar.DAY_OF_YEAR, -6)
        val startDate = calendar.time

        val filtered = ExpenseRepository.expenses.filter {
            try {
                val d = sdf.parse(it.date)!!
                !d.before(startDate) && !d.after(endDate)
            } catch (e: Exception) { false }
        }

        val categories = listOf("Food", "Transport", "Shopping", "Bills")
        val colorMap = mapOf(
            "Food" to ContextCompat.getColor(this, R.color.color_food),
            "Transport" to ContextCompat.getColor(this, R.color.cat_transport),
            "Shopping" to ContextCompat.getColor(this, R.color.color_shopping),
            "Bills" to ContextCompat.getColor(this, R.color.color_bills)
        )

        val dataSets = ArrayList<ILineDataSet>()
        val xLabels = ArrayList<String>()
        
        for (category in categories) {
            val entries = ArrayList<Entry>()
            val tempCal = Calendar.getInstance()
            tempCal.time = startDate
            
            for (i in 0 until 7) {
                val dateStr = sdf.format(tempCal.time)
                if (category == categories[0]) xLabels.add(dayFormat.format(tempCal.time))
                
                val dayTotal = filtered.filter { it.date == dateStr && it.category == category }.sumOf { it.amount }
                entries.add(Entry(i.toFloat(), dayTotal.toFloat()))
                tempCal.add(Calendar.DAY_OF_YEAR, 1)
            }

            val dataSet = LineDataSet(entries, category).apply {
                color = colorMap[category] ?: Color.BLACK
                setCircleColor(color)
                lineWidth = 2.5f
                circleRadius = 4f
                mode = LineDataSet.Mode.CUBIC_BEZIER
                setDrawValues(false)
            }
            dataSets.add(dataSet)
        }

        lineChart.data = LineData(dataSets)
        lineChart.xAxis.valueFormatter = IndexAxisValueFormatter(xLabels)
        lineChart.xAxis.position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
        lineChart.description.isEnabled = false
        lineChart.animateX(800)
        lineChart.invalidate()

        tvSelectedDate.text = "Weekly Breakdown"
        showList(filtered)
    }

    private fun showDailyList(dateStr: String) {
        tvSelectedDate.text = "Expenses for $dateStr"
        val filtered = ExpenseRepository.expenses.filter { it.date == dateStr }
        showList(filtered)
    }

    private fun showList(list: List<Expense>) {
        if (list.isEmpty()) {
            tvNoExpenses.visibility = View.VISIBLE
            rvDateExpenses.visibility = View.GONE
        } else {
            tvNoExpenses.visibility = View.GONE
            rvDateExpenses.visibility = View.VISIBLE
            rvDateExpenses.adapter = ExpenseAdapter(list) { expense ->
                DatabaseHelper(this).deleteExpense(expense.id)
                ExpenseRepository.loadFromDb(this)
                showMonthlyCalendar() // Refresh
            }
        }
    }
}
