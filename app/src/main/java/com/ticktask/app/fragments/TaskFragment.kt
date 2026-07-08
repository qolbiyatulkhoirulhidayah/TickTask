package com.ticktask.app.fragments

import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.ticktask.app.R
import com.ticktask.app.activities.AddTaskActivity
import com.ticktask.app.adapters.TaskAdapter
import com.ticktask.app.database.DatabaseHelper
import com.ticktask.app.models.Task

class TaskFragment : Fragment() {

    private lateinit var rvTasks: RecyclerView
    private lateinit var adapter: TaskAdapter
    private lateinit var dbHelper: DatabaseHelper
    private var allTasks = mutableListOf<Task>()
    private var filteredTasks = mutableListOf<Task>()

    private lateinit var etSearch: EditText
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var btnAll: MaterialButton
    private lateinit var btnActive: MaterialButton
    private lateinit var btnCompleted: MaterialButton
    private lateinit var btnOverdue: MaterialButton
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var ivNotification: ImageView

    private var currentFilter: String = "All"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_task, container, false)

        rvTasks = view.findViewById(R.id.rv_tasks)
        etSearch = view.findViewById(R.id.et_search)
        fabAdd = view.findViewById(R.id.fab_add)
        btnAll = view.findViewById(R.id.btn_all)
        btnActive = view.findViewById(R.id.btn_active)
        btnCompleted = view.findViewById(R.id.btn_completed)
        btnOverdue = view.findViewById(R.id.btn_overdue)
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_task)
        ivNotification = view.findViewById(R.id.iv_notification_task)

        dbHelper = DatabaseHelper(requireContext())

        rvTasks.layoutManager = LinearLayoutManager(context)
        adapter = TaskAdapter(requireContext(), mutableListOf())
        rvTasks.adapter = adapter

        // SET DEFAULT SELECTED: ALL
        btnAll.isSelected = true
        updateButtonStates(btnAll)

        loadTasks()

        // ========================================= -->
        // PULL-TO-REFRESH
        // ========================================= -->
        swipeRefreshLayout.setOnRefreshListener {
            loadTasks()
            swipeRefreshLayout.isRefreshing = false
        }

        // ========================================= -->
        // NOTIFIKASI ICON -> BUKA NOTIFICATION FRAGMENT
        // ========================================= -->
        ivNotification.setOnClickListener {
            val fragment = NotificationFragment()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }

        // ========================================= -->
        // FILTER BUTTONS
        // ========================================= -->
        btnAll.setOnClickListener {
            currentFilter = "All"
            filterTasks("All")
            updateButtonStates(btnAll)
        }
        btnActive.setOnClickListener {
            currentFilter = "Active"
            filterTasks("Active")
            updateButtonStates(btnActive)
        }
        btnCompleted.setOnClickListener {
            currentFilter = "Completed"
            filterTasks("Completed")
            updateButtonStates(btnCompleted)
        }
        btnOverdue.setOnClickListener {
            currentFilter = "Overdue"
            filterTasks("Overdue")
            updateButtonStates(btnOverdue)
        }

        etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterSearch(s.toString())
            }

            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        fabAdd.setOnClickListener {
            startActivity(android.content.Intent(context, AddTaskActivity::class.java))
        }

        return view
    }

    override fun onResume() {
        super.onResume()
        loadTasks()
    }

    private fun loadTasks() {
        allTasks = dbHelper.getAllTasks().toMutableList()
        // Terapkan filter yang aktif
        filterTasks(currentFilter)
    }

    private fun filterTasks(filter: String) {
        currentFilter = filter
        filteredTasks = when (filter) {
            "All" -> allTasks.toMutableList()
            "Active" -> allTasks.filter { it.status != "Selesai" }.toMutableList()
            "Completed" -> allTasks.filter { it.status == "Selesai" }.toMutableList()
            "Overdue" -> allTasks.filter { it.status == "Terlambat" }.toMutableList()
            else -> allTasks.toMutableList()
        }
        adapter.updateTasks(filteredTasks)
    }

    private fun filterSearch(query: String) {
        if (TextUtils.isEmpty(query)) {
            filterTasks(currentFilter)
        } else {
            val searchResult = filteredTasks.filter { task ->
                task.namaTugas.contains(query, ignoreCase = true) ||
                        task.mataKuliah.contains(query, ignoreCase = true)
            }.toMutableList()
            adapter.updateTasks(searchResult)
        }
    }

    private fun updateButtonStates(activeButton: MaterialButton) {
        val buttons = listOf(btnAll, btnActive, btnCompleted, btnOverdue)
        buttons.forEach { button ->
            if (button == activeButton) {
                // SELECTED
                button.isSelected = true
                button.backgroundTintList = android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.filter_selected_bg)
                )
                button.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                button.strokeColor = android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.filter_selected_stroke)
                )
                button.strokeWidth = 2
            } else {
                // UNSELECTED
                button.isSelected = false
                button.backgroundTintList = android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.white)
                )
                button.setTextColor(ContextCompat.getColor(requireContext(), R.color.blue))
                button.strokeColor = android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.filter_unselected_stroke)
                )
                button.strokeWidth = 1
            }
        }
    }
}