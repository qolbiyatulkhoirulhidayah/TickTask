package com.ticktask.app.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.firebase.auth.FirebaseAuth
import com.ticktask.app.R
import com.ticktask.app.adapters.TaskAdapter
import com.ticktask.app.database.DatabaseHelper
import java.text.SimpleDateFormat
import java.util.*

class HomeFragment : Fragment() {

    private lateinit var tvGreeting: TextView
    private lateinit var tvUserInfo: TextView
    private lateinit var tvTugasAktif: TextView          // <-- TAMBAHKAN
    private lateinit var tvDeadlineTerdekat: TextView
    private lateinit var tvDeadlineTanggal: TextView
    private lateinit var llDeadlinePriority: LinearLayout
    private lateinit var tvDeadlinePrioritas: TextView
    private lateinit var rvUpcoming: RecyclerView
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: TaskAdapter
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var ivNotification: ImageView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        tvGreeting = view.findViewById(R.id.tv_greeting)
        tvUserInfo = view.findViewById(R.id.tv_user_info)
        tvTugasAktif = view.findViewById(R.id.tv_tugas_aktif)    // <-- INISIALISASI
        tvDeadlineTerdekat = view.findViewById(R.id.tv_deadline_terdekat)
        tvDeadlineTanggal = view.findViewById(R.id.tv_deadline_tanggal)
        llDeadlinePriority = view.findViewById(R.id.ll_deadline_priority)
        tvDeadlinePrioritas = view.findViewById(R.id.tv_deadline_prioritas)
        rvUpcoming = view.findViewById(R.id.rv_upcoming)
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_home)
        ivNotification = view.findViewById(R.id.iv_notification)

        setUserHeader()

        dbHelper = DatabaseHelper(requireContext())

        rvUpcoming.layoutManager = LinearLayoutManager(context)
        adapter = TaskAdapter(requireContext(), dbHelper.getAllTasks())
        rvUpcoming.adapter = adapter

        updateUI()

        // ========================================= -->
        // PULL-TO-REFRESH
        // ========================================= -->
        swipeRefreshLayout.setOnRefreshListener {
            updateUI()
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

        return view
    }

    private fun setUserHeader() {
        val user = FirebaseAuth.getInstance().currentUser
        val email = user?.email ?: "User"

        val nama = if (email.contains("@")) {
            email.substringBefore("@")
        } else {
            email
        }

        val displayName = nama.split(".").joinToString(" ") {
            it.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }

        tvGreeting.text = "Halo, $displayName!"
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun updateUI() {
        try {
            val allTasks = dbHelper.getAllTasks()
            adapter.updateTasks(allTasks)

            // ========================================= -->
            // UPDATE TUGAS AKTIF (BELUM SELESAI)
            // ========================================= -->
            val tugasAktif = allTasks.filter { it.status != "Selesai" }
            tvTugasAktif.text = tugasAktif.size.toString()

            // ========================================= -->
            // HITUNG TUGAS HARI INI
            // ========================================= -->
            val todayDate = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")).format(Date())
            val tasksToday = allTasks.filter { task ->
                val parts = task.deadline.split(", ")
                val datePart = if (parts.size > 1) parts[0] else task.deadline
                datePart == todayDate && task.status != "Selesai"
            }
            val count = tasksToday.size
            tvUserInfo.text = if (count > 0) "Hari ini ada $count tugas" else "Tidak ada tugas hari ini"

            // ========================================= -->
            // UPDATE DEADLINE TERDEKAT
            // ========================================= -->
            if (allTasks.isNotEmpty()) {
                // Cari tugas dengan deadline terdekat (yang belum selesai)
                val tugasBelumSelesai = allTasks.filter { it.status != "Selesai" }
                if (tugasBelumSelesai.isNotEmpty()) {
                    val first = tugasBelumSelesai[0]
                    tvDeadlineTerdekat.text = first.namaTugas
                    tvDeadlineTanggal.text = first.deadline

                    when (first.prioritas) {
                        "Tinggi" -> {
                            llDeadlinePriority.setBackgroundResource(R.drawable.bg_priority_rounded_high)
                            tvDeadlinePrioritas.setTextColor(ContextCompat.getColor(requireContext(), R.color.priority_high_text))
                            tvDeadlinePrioritas.text = "Tinggi"
                        }
                        "Sedang" -> {
                            llDeadlinePriority.setBackgroundResource(R.drawable.bg_priority_medium)
                            tvDeadlinePrioritas.setTextColor(ContextCompat.getColor(requireContext(), R.color.priority_medium_text))
                            tvDeadlinePrioritas.text = "Sedang"
                        }
                        "Rendah" -> {
                            llDeadlinePriority.setBackgroundResource(R.drawable.bg_priority_low)
                            tvDeadlinePrioritas.setTextColor(ContextCompat.getColor(requireContext(), R.color.priority_low_text))
                            tvDeadlinePrioritas.text = "Rendah"
                        }
                        else -> {
                            llDeadlinePriority.setBackgroundResource(R.drawable.bg_priority_medium)
                            tvDeadlinePrioritas.setTextColor(ContextCompat.getColor(requireContext(), R.color.priority_medium_text))
                            tvDeadlinePrioritas.text = first.prioritas
                        }
                    }
                } else {
                    tvDeadlineTerdekat.text = "Semua tugas selesai! 🎉"
                    tvDeadlineTanggal.text = ""
                    llDeadlinePriority.visibility = View.GONE
                }
            } else {
                tvDeadlineTerdekat.text = "Tidak ada tugas"
                tvDeadlineTanggal.text = ""
                tvDeadlinePrioritas.text = ""
                llDeadlinePriority.visibility = View.GONE
            }

        } catch (e: Exception) {
            Log.e("HomeFragment", "Error: ${e.message}")
        }
    }
}