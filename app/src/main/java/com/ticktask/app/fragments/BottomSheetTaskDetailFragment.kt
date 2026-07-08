package com.ticktask.app.fragments

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.ticktask.app.R
import com.ticktask.app.activities.AddTaskActivity
import com.ticktask.app.database.DatabaseHelper
import com.ticktask.app.models.Task
import java.text.SimpleDateFormat
import java.util.*

class BottomSheetTaskDetailFragment : BottomSheetDialogFragment() {

    private lateinit var tvTitle: TextView          // Judul (header)
    private lateinit var llSheetPriority: LinearLayout  // Wrapper Priority Badge
    private lateinit var tvPriority: TextView       // Priority badge text
    private lateinit var tvSubtitle: TextView       // Sub Judul (body)
    private lateinit var tvDeadline: TextView       // Deadline
    private lateinit var tvStatus: TextView         // Status
    private lateinit var tvProgress: TextView       // Progress text
    private lateinit var sbProgress: SeekBar        // Progress slider
    private lateinit var tvDescription: TextView    // Deskripsi
    private lateinit var btnEdit: ImageButton       // <-- UBAH dari Button ke ImageButton
    private lateinit var btnDelete: ImageButton     // <-- UBAH dari Button ke ImageButton
    private lateinit var btnComplete: Button

    private var taskId: Int = 0
    private lateinit var dbHelper: DatabaseHelper

    private val dateFormatWithTime = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID"))
    private val dateFormatNoTime = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.bottom_sheet_task_detail, container, false)

        tvTitle = view.findViewById(R.id.tv_sheet_title)
        llSheetPriority = view.findViewById(R.id.ll_sheet_priority)
        tvPriority = view.findViewById(R.id.tv_sheet_priority)
        tvSubtitle = view.findViewById(R.id.tv_sheet_subtitle)
        tvDeadline = view.findViewById(R.id.tv_sheet_deadline)
        tvStatus = view.findViewById(R.id.tv_sheet_status)
        tvProgress = view.findViewById(R.id.tv_sheet_progress)
        sbProgress = view.findViewById(R.id.sb_sheet_progress)
        tvDescription = view.findViewById(R.id.tv_sheet_description)
        btnEdit = view.findViewById(R.id.btn_edit)
        btnDelete = view.findViewById(R.id.btn_delete)
        btnComplete = view.findViewById(R.id.btn_complete)

        dbHelper = DatabaseHelper(requireContext())
        taskId = arguments?.getInt("task_id", 0) ?: 0

        loadTaskData()

        sbProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvProgress.text = "$progress%"
                if (fromUser) {
                    updateTaskProgressAndStatus(progress)
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        btnEdit.setOnClickListener {
            val intent = Intent(requireContext(), AddTaskActivity::class.java)
            intent.putExtra("task_id", taskId)
            startActivity(intent)
            dismiss()
        }

        btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }

        btnComplete.setOnClickListener {
            updateTaskProgressAndStatus(100)
            Toast.makeText(requireContext(), "🎉 Tugas selesai!", Toast.LENGTH_SHORT).show()
            dismiss()
        }

        return view
    }

    private fun loadTaskData() {
        val task = dbHelper.getTaskById(taskId)
        task?.let {
            // HEADER: Judul
            tvTitle.text = it.mataKuliah

            // DEADLINE: 1 baris di bawah header
            tvDeadline.text = it.deadline

            // BODY: Sub Judul
            tvSubtitle.text = it.namaTugas

            // ========================================= -->
            // PRIORITY BADGE - WARNA DINAMIS
            // ========================================= -->
            when (it.prioritas) {
                "Tinggi" -> {
                    llSheetPriority.setBackgroundResource(R.drawable.bg_priority_rounded_high)
                    tvPriority.setTextColor(ContextCompat.getColor(requireContext(), R.color.priority_high_text))
                    tvPriority.text = "Tinggi"
                }
                "Sedang" -> {
                    llSheetPriority.setBackgroundResource(R.drawable.bg_priority_medium)
                    tvPriority.setTextColor(ContextCompat.getColor(requireContext(), R.color.priority_medium_text))
                    tvPriority.text = "Sedang"
                }
                "Rendah" -> {
                    llSheetPriority.setBackgroundResource(R.drawable.bg_priority_low)
                    tvPriority.setTextColor(ContextCompat.getColor(requireContext(), R.color.priority_low_text))
                    tvPriority.text = "Rendah"
                }
                "Selesai" -> {
                    llSheetPriority.setBackgroundResource(R.drawable.bg_priority_complete)
                    tvPriority.setTextColor(ContextCompat.getColor(requireContext(), R.color.priority_complete_text))
                    tvPriority.text = "Selesai"
                }
                else -> {
                    llSheetPriority.setBackgroundResource(R.drawable.bg_priority_medium)
                    tvPriority.setTextColor(ContextCompat.getColor(requireContext(), R.color.priority_medium_text))
                    tvPriority.text = it.prioritas
                }
            }

            tvStatus.text = it.status
            tvProgress.text = "${it.progress}%"
            sbProgress.progress = it.progress
            tvDescription.text = it.deskripsi

            // Cek status deadline
            val currentStatus = determineStatus(it, it.progress)
            if (currentStatus != it.status) {
                it.status = currentStatus
                dbHelper.updateTask(it)
                tvStatus.text = currentStatus
            }
        }
    }

    private fun updateTaskProgressAndStatus(progress: Int) {
        val success = dbHelper.updateTaskProgress(taskId, progress)
        if (!success) {
            Toast.makeText(requireContext(), "Gagal menyimpan progress", Toast.LENGTH_SHORT).show()
            return
        }

        val task = dbHelper.getTaskById(taskId) ?: return
        val newStatus = determineStatus(task, progress)

        if (newStatus != task.status) {
            task.status = newStatus
            dbHelper.updateTask(task)
        }

        tvStatus.text = newStatus
        tvProgress.text = "$progress%"
        sbProgress.progress = progress
    }

    private fun determineStatus(task: Task, progress: Int): String {
        if (progress == 100) return "Selesai"

        val deadlineDate = parseDeadline(task.deadline)
        if (deadlineDate == null) return task.status

        val now = Date()

        if (deadlineDate.before(now) && progress < 100) {
            return "Terlambat"
        }

        return when {
            progress == 0 -> "Belum dimulai"
            progress in 1..99 -> "Dalam pengerjaan"
            else -> task.status
        }
    }

    private fun parseDeadline(deadlineStr: String): Date? {
        try {
            return dateFormatWithTime.parse(deadlineStr)
        } catch (e: Exception) {
            try {
                val date = dateFormatNoTime.parse(deadlineStr)
                val cal = Calendar.getInstance()
                cal.time = date
                cal.set(Calendar.HOUR_OF_DAY, 23)
                cal.set(Calendar.MINUTE, 59)
                cal.set(Calendar.SECOND, 59)
                return cal.time
            } catch (e2: Exception) {
                return null
            }
        }
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Tugas")
            .setMessage("Yakin ingin menghapus tugas ini?")
            .setPositiveButton("Hapus") { _, _ ->
                dbHelper.deleteTask(taskId)
                Toast.makeText(requireContext(), "Tugas dihapus", Toast.LENGTH_SHORT).show()
                dismiss()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun getTheme(): Int = R.style.BottomSheetDialogTheme

    companion object {
        fun newInstance(taskId: Int): BottomSheetTaskDetailFragment {
            val fragment = BottomSheetTaskDetailFragment()
            val args = Bundle()
            args.putInt("task_id", taskId)
            fragment.arguments = args
            return fragment
        }
    }
}