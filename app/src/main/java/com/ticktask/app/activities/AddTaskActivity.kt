package com.ticktask.app.activities

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import com.ticktask.app.R
import com.ticktask.app.database.DatabaseHelper
import com.ticktask.app.models.Task
import java.text.SimpleDateFormat
import java.util.*

class AddTaskActivity : AppCompatActivity() {

    private lateinit var etJudul: EditText
    private lateinit var etSubJudul: EditText
    private lateinit var etDeskripsi: EditText
    private lateinit var etDeadline: EditText
    private lateinit var tvPrioritasTinggi: TextView
    private lateinit var tvPrioritasSedang: TextView
    private lateinit var tvPrioritasRendah: TextView
    private lateinit var tvStatusLabel: TextView
    private lateinit var swStatus: SwitchCompat
    private lateinit var btnSave: Button
    private lateinit var btnBack: ImageView
    private lateinit var tvHeaderTitle: TextView

    private var selectedPrioritas: String = "Sedang"
    private var selectedStatus: String = "Belum Selesai"
    private lateinit var dbHelper: DatabaseHelper

    // Untuk mode edit
    private var taskId: Int = -1
    private var isEditMode: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        // Inisialisasi View
        etJudul = findViewById(R.id.et_judul)
        etSubJudul = findViewById(R.id.et_sub_judul)
        etDeskripsi = findViewById(R.id.et_deskripsi)
        etDeadline = findViewById(R.id.et_deadline)
        tvPrioritasTinggi = findViewById(R.id.tv_prioritas_tinggi)
        tvPrioritasSedang = findViewById(R.id.tv_prioritas_sedang)
        tvPrioritasRendah = findViewById(R.id.tv_prioritas_rendah)
        tvStatusLabel = findViewById(R.id.tv_status_label)
        swStatus = findViewById(R.id.sw_status)
        btnSave = findViewById(R.id.btn_save)
        btnBack = findViewById(R.id.btn_back)
        tvHeaderTitle = findViewById(R.id.tv_header_title) // Tambahkan ID ini di XML

        dbHelper = DatabaseHelper(this)

        // Cek apakah ini mode edit
        taskId = intent.getIntExtra("task_id", -1)
        isEditMode = taskId != -1

        if (isEditMode) {
            tvHeaderTitle.text = "Edit tugas"
            btnSave.text = "Update"
            loadTaskData(taskId)
        } else {
            tvHeaderTitle.text = "Tambah tugas"
            btnSave.text = "Simpan"
            // Set default deadline = hari ini (format: dd MMMM yyyy)
            setDefaultDeadline()
            // Set default prioritas ke Sedang
            setPrioritasSelected(tvPrioritasSedang)
        }

        btnBack.setOnClickListener { finish() }

        tvPrioritasTinggi.setOnClickListener { setPrioritasSelected(tvPrioritasTinggi) }
        tvPrioritasSedang.setOnClickListener { setPrioritasSelected(tvPrioritasSedang) }
        tvPrioritasRendah.setOnClickListener { setPrioritasSelected(tvPrioritasRendah) }

        swStatus.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                tvStatusLabel.text = "Selesai"
                selectedStatus = "Selesai"
            } else {
                tvStatusLabel.text = "Belum Selesai"
                selectedStatus = "Belum Selesai"
            }
        }

        etDeadline.setOnClickListener { showDatePicker() }

        btnSave.setOnClickListener {
            if (isEditMode) {
                updateTask()
            } else {
                saveTask()
            }
        }
    }

    private fun loadTaskData(taskId: Int) {
        val task = dbHelper.getTaskById(taskId)
        task?.let {
            // Isi data ke field
            etJudul.setText(it.mataKuliah)
            etSubJudul.setText(it.namaTugas)
            etDeskripsi.setText(it.deskripsi)
            etDeadline.setText(it.deadline)

            // Set Prioritas
            when (it.prioritas) {
                "Tinggi" -> setPrioritasSelected(tvPrioritasTinggi)
                "Sedang" -> setPrioritasSelected(tvPrioritasSedang)
                "Rendah" -> setPrioritasSelected(tvPrioritasRendah)
                else -> setPrioritasSelected(tvPrioritasSedang)
            }

            // Set Status
            if (it.status == "Selesai") {
                swStatus.isChecked = true
                tvStatusLabel.text = "Selesai"
                selectedStatus = "Selesai"
            } else {
                swStatus.isChecked = false
                tvStatusLabel.text = "Belum Selesai"
                selectedStatus = "Belum Selesai"
            }
        }
    }

    private fun setDefaultDeadline() {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
        etDeadline.setText(dateFormat.format(calendar.time))
    }

    private fun setPrioritasSelected(selectedView: TextView) {
        tvPrioritasTinggi.isSelected = false
        tvPrioritasSedang.isSelected = false
        tvPrioritasRendah.isSelected = false

        selectedView.isSelected = true

        selectedPrioritas = when (selectedView.id) {
            R.id.tv_prioritas_tinggi -> "Tinggi"
            R.id.tv_prioritas_sedang -> "Sedang"
            R.id.tv_prioritas_rendah -> "Rendah"
            else -> "Sedang"
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedDate = Calendar.getInstance()
                selectedDate.set(selectedYear, selectedMonth, selectedDay)
                val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
                etDeadline.setText(dateFormat.format(selectedDate.time))
            },
            year, month, day
        ).show()
    }

    private fun saveTask() {
        val judul = etJudul.text.toString().trim()
        val subJudul = etSubJudul.text.toString().trim()
        val deskripsi = etDeskripsi.text.toString().trim()
        val deadline = etDeadline.text.toString().trim()
        val progress = 0

        if (judul.isEmpty()) {
            etJudul.error = "Judul wajib diisi"
            return
        }

        if (subJudul.isEmpty()) {
            etSubJudul.error = "Sub judul wajib diisi"
            return
        }

        if (deadline.isEmpty()) {
            etDeadline.error = "Deadline wajib diisi"
            return
        }

        val task = Task(
            id = 0,
            mataKuliah = judul,
            namaTugas = subJudul,
            deskripsi = deskripsi,
            deadline = deadline,
            prioritas = selectedPrioritas,
            status = selectedStatus,
            progress = progress
        )

        val result = dbHelper.insertTask(task)
        if (result != -1L) {
            Toast.makeText(this, "Tugas berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Gagal menambahkan tugas", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateTask() {
        val judul = etJudul.text.toString().trim()
        val subJudul = etSubJudul.text.toString().trim()
        val deskripsi = etDeskripsi.text.toString().trim()
        val deadline = etDeadline.text.toString().trim()

        if (judul.isEmpty()) {
            etJudul.error = "Judul wajib diisi"
            return
        }

        if (subJudul.isEmpty()) {
            etSubJudul.error = "Sub judul wajib diisi"
            return
        }

        if (deadline.isEmpty()) {
            etDeadline.error = "Deadline wajib diisi"
            return
        }

        // Ambil task lama untuk mendapatkan progress
        val oldTask = dbHelper.getTaskById(taskId)
        val progress = oldTask?.progress ?: 0

        val task = Task(
            id = taskId,
            mataKuliah = judul,
            namaTugas = subJudul,
            deskripsi = deskripsi,
            deadline = deadline,
            prioritas = selectedPrioritas,
            status = selectedStatus,
            progress = progress
        )

        val rows = dbHelper.updateTask(task)
        if (rows > 0) {
            Toast.makeText(this, "Tugas berhasil diupdate!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Gagal mengupdate tugas", Toast.LENGTH_SHORT).show()
        }
    }
}