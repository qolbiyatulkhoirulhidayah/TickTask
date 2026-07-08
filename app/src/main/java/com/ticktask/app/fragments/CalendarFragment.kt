package com.ticktask.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.ticktask.app.R
import com.ticktask.app.adapters.TaskAdapter
import com.ticktask.app.database.DatabaseHelper
import com.ticktask.app.models.Task
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class CalendarFragment : Fragment() {

    private lateinit var tvMonthYear: TextView
    private lateinit var btnPrev: ImageView
    private lateinit var btnNext: ImageView
    private lateinit var btnToday: TextView
    private lateinit var tvTaskListTitle: TextView
    private lateinit var rvCalendarTasks: RecyclerView

    private var dayTextViews = mutableListOf<TextView>()
    private var currentCalendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Jakarta"))
    private val today = Calendar.getInstance(TimeZone.getTimeZone("Asia/Jakarta"))

    // Untuk menyimpan tanggal yang sedang dipilih
    private var selectedDay: Int = -1
    private var selectedMonth: Int = -1
    private var selectedYear: Int = -1

    // Database & task deadlines
    private lateinit var dbHelper: DatabaseHelper
    private val taskDeadlineSet = mutableSetOf<String>() // Format "dd MMMM yyyy"
    private lateinit var taskAdapter: TaskAdapter
    private var tasksForSelectedDate = mutableListOf<Task>()

    // Data libur nasional (dari API)
    private val holidays = mutableSetOf<String>() // Format "yyyy-MM-dd"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_calendar, container, false)

        tvMonthYear = view.findViewById(R.id.tv_month_year)
        btnPrev = view.findViewById(R.id.btn_prev)
        btnNext = view.findViewById(R.id.btn_next)
        btnToday = view.findViewById(R.id.btn_today)
        tvTaskListTitle = view.findViewById(R.id.tv_task_list_title)
        rvCalendarTasks = view.findViewById(R.id.rv_calendar_tasks)

        val dayIds = listOf(
            R.id.tv_day_1, R.id.tv_day_2, R.id.tv_day_3, R.id.tv_day_4, R.id.tv_day_5, R.id.tv_day_6, R.id.tv_day_7,
            R.id.tv_day_8, R.id.tv_day_9, R.id.tv_day_10, R.id.tv_day_11, R.id.tv_day_12, R.id.tv_day_13, R.id.tv_day_14,
            R.id.tv_day_15, R.id.tv_day_16, R.id.tv_day_17, R.id.tv_day_18, R.id.tv_day_19, R.id.tv_day_20, R.id.tv_day_21,
            R.id.tv_day_22, R.id.tv_day_23, R.id.tv_day_24, R.id.tv_day_25, R.id.tv_day_26, R.id.tv_day_27, R.id.tv_day_28,
            R.id.tv_day_29, R.id.tv_day_30, R.id.tv_day_31, R.id.tv_day_32, R.id.tv_day_33, R.id.tv_day_34, R.id.tv_day_35,
            R.id.tv_day_36, R.id.tv_day_37, R.id.tv_day_38, R.id.tv_day_39, R.id.tv_day_40, R.id.tv_day_41, R.id.tv_day_42
        )

        dayIds.forEach { id ->
            dayTextViews.add(view.findViewById(id))
        }

        dbHelper = DatabaseHelper(requireContext())
        taskAdapter = TaskAdapter(requireContext(), tasksForSelectedDate)
        rvCalendarTasks.layoutManager = LinearLayoutManager(context)
        rvCalendarTasks.adapter = taskAdapter

        // Ambil data libur nasional dari API
        fetchHolidays(currentCalendar.get(Calendar.YEAR))

        loadTaskDeadlines()
        generateCalendar()

        btnPrev.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, -1)
            clearSelection()
            generateCalendar()
            clearTaskList()
            // Ambil libur untuk bulan/tahun baru
            fetchHolidays(currentCalendar.get(Calendar.YEAR))
        }

        btnNext.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, 1)
            clearSelection()
            generateCalendar()
            clearTaskList()
            fetchHolidays(currentCalendar.get(Calendar.YEAR))
        }

        btnToday.setOnClickListener {
            currentCalendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Jakarta"))
            clearSelection()
            generateCalendar()
            clearTaskList()
            fetchHolidays(currentCalendar.get(Calendar.YEAR))
        }

        return view
    }

    // ======================================================== -->
    // AMBIL LIBUR NASIONAL DARI API
    // ======================================================== -->
    private fun fetchHolidays(year: Int) {
        val url = "https://api-harilibur.vercel.app/api?year=$year"
        val request = StringRequest(
            Request.Method.GET, url,
            { response ->
                try {
                    val json = JSONObject(response)
                    val jsonArray = json.getJSONArray("data")
                    holidays.clear()
                    for (i in 0 until jsonArray.length()) {
                        val item = jsonArray.getJSONObject(i)
                        val date = item.getString("date") // format "2026-01-01"
                        holidays.add(date)
                    }
                    generateCalendar()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            { error ->
                error.printStackTrace()
                // Fallback: jika API gagal, pakai hardcode kecil
                loadFallbackHolidays()
            }
        )
        Volley.newRequestQueue(requireContext()).add(request)
    }

    private fun loadFallbackHolidays() {
        // Hardcode beberapa libur nasional 2024-2026
        holidays.addAll(listOf(
            "2024-01-01", "2024-02-08", "2024-02-09", "2024-03-11", "2024-03-29",
            "2024-04-10", "2024-04-11", "2024-05-01", "2024-05-09", "2024-05-23",
            "2024-06-01", "2024-06-17", "2024-07-07", "2024-08-17", "2024-12-25",
            "2025-01-01", "2025-01-27", "2025-01-28", "2025-03-29", "2025-03-31",
            "2025-04-18", "2025-05-01", "2025-05-12", "2025-05-29", "2025-06-01",
            "2025-06-06", "2025-08-17", "2025-12-25",
            "2026-01-01", "2026-01-17", "2026-02-16", "2026-03-01", "2026-03-20",
            "2026-04-01", "2026-04-17", "2026-05-01", "2026-05-13", "2026-06-01",
            "2026-07-16", "2026-08-17", "2026-12-25"
        ))
        generateCalendar()
    }

    // ======================================================== -->
    // LOAD TUGAS DARI DATABASE
    // ======================================================== -->
    private fun loadTaskDeadlines() {
        val allTasks = dbHelper.getAllTasks()
        taskDeadlineSet.clear()
        for (task in allTasks) {
            val parts = task.deadline.split(", ")
            val datePart = if (parts.size > 1) parts[0] else task.deadline
            taskDeadlineSet.add(datePart)
        }
    }

    private fun clearSelection() {
        selectedDay = -1
        selectedMonth = -1
        selectedYear = -1
    }

    private fun clearTaskList() {
        tvTaskListTitle.visibility = View.GONE
        tasksForSelectedDate.clear()
        taskAdapter.updateTasks(tasksForSelectedDate)
    }

    // ======================================================== -->
    // GENERATE KALENDER
    // ======================================================== -->
    private fun generateCalendar() {
        val timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        currentCalendar.timeZone = timeZone

        val calendar = currentCalendar.clone() as Calendar
        calendar.set(Calendar.DAY_OF_MONTH, 1)

        val monthFormat = SimpleDateFormat("MMMM yyyy", Locale("id", "ID"))
        monthFormat.timeZone = timeZone
        tvMonthYear.text = monthFormat.format(calendar.time)

        val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        var day = 1
        var dayIndex = firstDayOfWeek - 1

        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYear = calendar.get(Calendar.YEAR)

        // Reset semua TextView
        for (i in 0 until dayTextViews.size) {
            val tv = dayTextViews[i]
            tv.text = ""
            tv.setBackgroundResource(0)
            tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
            tv.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
            tv.setOnClickListener(null)
        }

        // Buat clone calendar untuk menghitung hari per tanggal
        val tempCalendar = calendar.clone() as Calendar

        // Isi tanggal
        for (i in dayIndex until daysInMonth + dayIndex) {
            if (i < dayTextViews.size) {
                val tv = dayTextViews[i]
                val dayNumber = day.toString()
                tv.text = dayNumber

                // Set tanggal ke tempCalendar untuk mendapatkan hari
                tempCalendar.set(Calendar.DAY_OF_MONTH, day)
                val dayOfWeek = tempCalendar.get(Calendar.DAY_OF_WEEK)
                val isWeekend = dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY

                // Format tanggal untuk pengecekan deadline & libur
                val dateStr = "$dayNumber ${monthFormat.format(calendar.time)}"
                val hasTask = taskDeadlineSet.contains(dateStr)

                // Format tanggal untuk API libur (yyyy-MM-dd)
                val apiDateStr = "$currentYear-${String.format("%02d", currentMonth + 1)}-${String.format("%02d", day)}"
                val isHoliday = holidays.contains(apiDateStr)

                val isToday = day == today.get(Calendar.DAY_OF_MONTH) &&
                        currentMonth == today.get(Calendar.MONTH) &&
                        currentYear == today.get(Calendar.YEAR)

                val isSelected = day == selectedDay &&
                        currentMonth == selectedMonth &&
                        currentYear == selectedYear

                // Set background & warna
                when {
                    isToday -> {
                        tv.setBackgroundResource(R.drawable.bg_today)
                        tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                    }
                    isSelected -> {
                        tv.setBackgroundResource(R.drawable.bg_date_selected_light)
                        tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
                    }
                    else -> {
                        tv.setBackgroundResource(0)
                        // Warna merah untuk: Sabtu/Minggu ATAU hari libur nasional
                        if (isWeekend || isHoliday) {
                            tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.priority_high_text))
                        } else {
                            tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
                        }
                    }
                }

                // Tampilkan dot jika ada tugas (kecuali hari ini)
                if (hasTask && !isToday) {
                    tv.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, R.drawable.bg_dot_task)
                    tv.compoundDrawablePadding = 4
                } else {
                    tv.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
                }

                // Set click listener
                val currentDay = day
                tv.setOnClickListener {
                    handleDateClick(currentDay, currentMonth, currentYear)
                }

                day++
            }
        }

        val isCurrentMonth = currentMonth == today.get(Calendar.MONTH) &&
                currentYear == today.get(Calendar.YEAR)
        btnToday.visibility = if (isCurrentMonth) View.GONE else View.VISIBLE
    }

    // ======================================================== -->
    // KLIK TANGGAL
    // ======================================================== -->
    private fun handleDateClick(day: Int, month: Int, year: Int) {
        val isToday = day == today.get(Calendar.DAY_OF_MONTH) &&
                month == today.get(Calendar.MONTH) &&
                year == today.get(Calendar.YEAR)

        if (isToday) {
            clearSelection()
        } else {
            if (selectedDay == day && selectedMonth == month && selectedYear == year) {
                clearSelection()
            } else {
                selectedDay = day
                selectedMonth = month
                selectedYear = year
            }
        }

        generateCalendar()

        // Load tugas untuk tanggal yang dipilih
        val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
        val calendar = Calendar.getInstance()
        calendar.set(year, month, day)
        val dateString = dateFormat.format(calendar.time)

        loadTasksForDate(dateString)
    }

    private fun loadTasksForDate(dateString: String) {
        val allTasks = dbHelper.getAllTasks()
        val filteredTasks = allTasks.filter { task ->
            val parts = task.deadline.split(", ")
            val taskDate = if (parts.size > 1) parts[0] else task.deadline
            taskDate == dateString
        }

        tasksForSelectedDate.clear()
        tasksForSelectedDate.addAll(filteredTasks)

        if (filteredTasks.isNotEmpty()) {
            tvTaskListTitle.text = "Tugas pada $dateString"
            tvTaskListTitle.visibility = View.VISIBLE
        } else {
            tvTaskListTitle.text = "Tidak ada tugas pada $dateString"
            tvTaskListTitle.visibility = View.VISIBLE
        }

        taskAdapter.updateTasks(tasksForSelectedDate)
    }
}