package com.ticktask.app.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.ticktask.app.models.Notification
import com.ticktask.app.models.Task
import com.ticktask.app.models.User

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "TickTask.db"
        private const val DATABASE_VERSION = 4 // INCREMENT VERSI

        // Tabel TASKS
        private const val TABLE_TASKS = "tasks"
        private const val COLUMN_ID = "id"
        private const val COLUMN_MATAKULIAH = "mata_kuliah"
        private const val COLUMN_NAMATUGAS = "nama_tugas"
        private const val COLUMN_DESKRIPSI = "deskripsi"
        private const val COLUMN_DEADLINE = "deadline"
        private const val COLUMN_PRIORITAS = "prioritas"
        private const val COLUMN_STATUS = "status"
        private const val COLUMN_PROGRESS = "progress"

        // Tabel USERS
        private const val TABLE_USERS = "users"
        private const val COLUMN_USER_ID = "id"
        private const val COLUMN_USER_EMAIL = "email"
        private const val COLUMN_USER_NAME = "name"
        private const val COLUMN_USER_PHOTO = "photo"

        // Tabel NOTIFICATIONS
        private const val TABLE_NOTIFICATIONS = "notifications"
        private const val COLUMN_NOTIF_ID = "id"
        private const val COLUMN_NOTIF_TASK_ID = "task_id"
        private const val COLUMN_NOTIF_TITLE = "title"
        private const val COLUMN_NOTIF_MESSAGE = "message"
        private const val COLUMN_NOTIF_TIMESTAMP = "timestamp"
        private const val COLUMN_NOTIF_IS_READ = "is_read"
    }

    // ============================================================
    // ==== CREATE TABLE ====
    // ============================================================
    override fun onCreate(db: SQLiteDatabase) {
        // Tabel TASKS
        val createTaskTable = """
            CREATE TABLE $TABLE_TASKS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_MATAKULIAH TEXT NOT NULL,
                $COLUMN_NAMATUGAS TEXT NOT NULL,
                $COLUMN_DESKRIPSI TEXT,
                $COLUMN_DEADLINE TEXT NOT NULL,
                $COLUMN_PRIORITAS TEXT NOT NULL,
                $COLUMN_STATUS TEXT NOT NULL,
                $COLUMN_PROGRESS INTEGER DEFAULT 0
            )
        """.trimIndent()
        db.execSQL(createTaskTable)

        // Tabel USERS
        val createUserTable = """
            CREATE TABLE $TABLE_USERS (
                $COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_USER_EMAIL TEXT UNIQUE NOT NULL,
                $COLUMN_USER_NAME TEXT NOT NULL,
                $COLUMN_USER_PHOTO TEXT
            )
        """.trimIndent()
        db.execSQL(createUserTable)

        // Tabel NOTIFICATIONS
        val createNotifTable = """
            CREATE TABLE $TABLE_NOTIFICATIONS (
                $COLUMN_NOTIF_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NOTIF_TASK_ID INTEGER NOT NULL,
                $COLUMN_NOTIF_TITLE TEXT NOT NULL,
                $COLUMN_NOTIF_MESSAGE TEXT NOT NULL,
                $COLUMN_NOTIF_TIMESTAMP TEXT NOT NULL,
                $COLUMN_NOTIF_IS_READ INTEGER DEFAULT 0
            )
        """.trimIndent()
        db.execSQL(createNotifTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TASKS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTIFICATIONS")
        onCreate(db)
    }

    // ============================================================
    // ==== INSERT DATA DUMMY (MANUAL) ====
    // ============================================================
    fun insertDummyDataManually(): Int {
        val db = writableDatabase
        db.delete(TABLE_TASKS, null, null)

        val dummyTasks = listOf(
            Task(
                mataKuliah = "Mobile Programming",
                namaTugas = "Proyek Aplikasi Monitoring",
                deskripsi = "Membuat laporan akhir aplikasi monitoring tugas mahasiswa menggunakan Android.",
                deadline = "12 Juni 2026",
                prioritas = "Tinggi",
                status = "Dalam pengerjaan",
                progress = 70
            ),
            Task(
                mataKuliah = "Database Sistem",
                namaTugas = "Tugas ERD",
                deskripsi = "Buat ERD untuk sistem perpustakaan digital.",
                deadline = "15 Juni 2026",
                prioritas = "Sedang",
                status = "Belum dimulai",
                progress = 0
            ),
            Task(
                mataKuliah = "Pemrograman Web",
                namaTugas = "Proposal APSI",
                deskripsi = "Membuat proposal aplikasi sistem informasi.",
                deadline = "18 Juni 2026",
                prioritas = "Sedang",
                status = "Belum dimulai",
                progress = 0
            ),
            Task(
                mataKuliah = "Jaringan Komputer",
                namaTugas = "Simulasi Jaringan",
                deskripsi = "Membuat simulasi jaringan dengan Cisco Packet Tracer.",
                deadline = "10 Juni 2026",
                prioritas = "Tinggi",
                status = "Terlambat",
                progress = 45
            ),
            Task(
                mataKuliah = "Sistem Operasi",
                namaTugas = "Laporan Praktikum",
                deskripsi = "Membuat laporan praktikum sistem operasi modul 4-6.",
                deadline = "08 Juni 2026",
                prioritas = "Rendah",
                status = "Selesai",
                progress = 100
            ),
            Task(
                mataKuliah = "Matematika Diskrit",
                namaTugas = "Tugas Logika",
                deskripsi = "Mengerjakan soal logika matematika bab 5-7.",
                deadline = "20 Juni 2026",
                prioritas = "Rendah",
                status = "Belum dimulai",
                progress = 0
            )
        )

        var count = 0
        for (task in dummyTasks) {
            val values = ContentValues().apply {
                put(COLUMN_MATAKULIAH, task.mataKuliah)
                put(COLUMN_NAMATUGAS, task.namaTugas)
                put(COLUMN_DESKRIPSI, task.deskripsi)
                put(COLUMN_DEADLINE, task.deadline)
                put(COLUMN_PRIORITAS, task.prioritas)
                put(COLUMN_STATUS, task.status)
                put(COLUMN_PROGRESS, task.progress)
            }
            val id = db.insert(TABLE_TASKS, null, values)
            if (id > 0) count++
        }
        db.close()
        return count
    }

    // ============================================================
    // ==== CRUD OPERATIONS - TASKS ====
    // ============================================================
    fun insertTask(task: Task): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_MATAKULIAH, task.mataKuliah)
            put(COLUMN_NAMATUGAS, task.namaTugas)
            put(COLUMN_DESKRIPSI, task.deskripsi)
            put(COLUMN_DEADLINE, task.deadline)
            put(COLUMN_PRIORITAS, task.prioritas)
            put(COLUMN_STATUS, task.status)
            put(COLUMN_PROGRESS, task.progress)
        }
        val id = db.insert(TABLE_TASKS, null, values)
        db.close()
        return id
    }

    fun getAllTasks(): List<Task> {
        val taskList = mutableListOf<Task>()
        val db = readableDatabase
        val cursor = db.query(TABLE_TASKS, null, null, null, null, null, "$COLUMN_DEADLINE ASC")
        if (cursor.moveToFirst()) {
            do {
                val task = Task(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    mataKuliah = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MATAKULIAH)),
                    namaTugas = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAMATUGAS)),
                    deskripsi = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESKRIPSI)),
                    deadline = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEADLINE)),
                    prioritas = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRIORITAS)),
                    status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)),
                    progress = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PROGRESS))
                )
                taskList.add(task)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return taskList
    }

    fun getTaskById(id: Int): Task? {
        val db = readableDatabase
        val cursor = db.query(TABLE_TASKS, null, "$COLUMN_ID = ?", arrayOf(id.toString()), null, null, null)
        var task: Task? = null
        if (cursor.moveToFirst()) {
            task = Task(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                mataKuliah = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MATAKULIAH)),
                namaTugas = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAMATUGAS)),
                deskripsi = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESKRIPSI)),
                deadline = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEADLINE)),
                prioritas = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRIORITAS)),
                status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)),
                progress = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PROGRESS))
            )
        }
        cursor.close()
        db.close()
        return task
    }

    fun updateTask(task: Task): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_MATAKULIAH, task.mataKuliah)
            put(COLUMN_NAMATUGAS, task.namaTugas)
            put(COLUMN_DESKRIPSI, task.deskripsi)
            put(COLUMN_DEADLINE, task.deadline)
            put(COLUMN_PRIORITAS, task.prioritas)
            put(COLUMN_STATUS, task.status)
            put(COLUMN_PROGRESS, task.progress)
        }
        val rows = db.update(TABLE_TASKS, values, "$COLUMN_ID = ?", arrayOf(task.id.toString()))
        db.close()
        return rows
    }

    fun updateTaskProgress(taskId: Int, progress: Int): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PROGRESS, progress)
        }
        val rows = db.update(TABLE_TASKS, values, "$COLUMN_ID = ?", arrayOf(taskId.toString()))
        db.close()
        return rows > 0
    }

    fun deleteTask(id: Int) {
        val db = writableDatabase
        db.delete(TABLE_TASKS, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
    }

    // ============================================================
    // ==== CRUD OPERATIONS - USERS ====
    // ============================================================
    fun saveUser(email: String, name: String, semester: String = "Semester 4", jurusan: String = "D3 Sistem Informasi", photo: String = "") {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USER_EMAIL, email)
            put(COLUMN_USER_NAME, name)
            put(COLUMN_USER_PHOTO, photo)
        }
        db.insertWithOnConflict(TABLE_USERS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        db.close()
    }

    fun getUser(email: String): User? {
        val db = readableDatabase
        val cursor = db.query(TABLE_USERS, null, "$COLUMN_USER_EMAIL = ?", arrayOf(email), null, null, null)
        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME)),
                photo = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PHOTO))
            )
        }
        cursor.close()
        db.close()
        return user
    }

    fun updateUser(email: String, name: String, semester: String, jurusan: String, photo: String = "") {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USER_NAME, name)
            put(COLUMN_USER_PHOTO, photo)
        }
        db.update(TABLE_USERS, values, "$COLUMN_USER_EMAIL = ?", arrayOf(email))
        db.close()
    }

    // ============================================================
    // ==== CRUD OPERATIONS - NOTIFICATIONS ====
    // ============================================================
    fun insertNotification(taskId: Int, title: String, message: String, timestamp: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NOTIF_TASK_ID, taskId)
            put(COLUMN_NOTIF_TITLE, title)
            put(COLUMN_NOTIF_MESSAGE, message)
            put(COLUMN_NOTIF_TIMESTAMP, timestamp)
            put(COLUMN_NOTIF_IS_READ, 0)
        }
        db.insert(TABLE_NOTIFICATIONS, null, values)
        db.close()
    }

    fun getAllNotifications(): List<Notification> {
        val list = mutableListOf<Notification>()
        val db = readableDatabase
        val cursor = db.query(TABLE_NOTIFICATIONS, null, null, null, null, null, "$COLUMN_NOTIF_TIMESTAMP DESC")
        if (cursor.moveToFirst()) {
            do {
                val notif = Notification(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_ID)),
                    taskId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_TASK_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_TITLE)),
                    message = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_MESSAGE)),
                    timestamp = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_TIMESTAMP)),
                    isRead = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_IS_READ)) == 1
                )
                list.add(notif)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    fun deleteAllNotifications() {
        val db = writableDatabase
        db.delete(TABLE_NOTIFICATIONS, null, null)
        db.close()
    }

    fun markNotificationAsRead(notifId: Int) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NOTIF_IS_READ, 1)
        }
        db.update(TABLE_NOTIFICATIONS, values, "$COLUMN_NOTIF_ID = ?", arrayOf(notifId.toString()))
        db.close()
    }

    // ============================================================
    // ==== STATISTIK ====
    // ============================================================
    fun getActiveTasksCount(): Int {
        val db = readableDatabase
        val cursor = db.query(TABLE_TASKS, arrayOf("COUNT(*)"), "$COLUMN_STATUS != ?", arrayOf("Selesai"), null, null, null)
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        db.close()
        return count
    }

    fun getCompletedTasksCount(): Int {
        val db = readableDatabase
        val cursor = db.query(TABLE_TASKS, arrayOf("COUNT(*)"), "$COLUMN_STATUS = ?", arrayOf("Selesai"), null, null, null)
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        db.close()
        return count
    }

    fun getOverdueTasksCount(): Int {
        val db = readableDatabase
        val cursor = db.query(TABLE_TASKS, arrayOf("COUNT(*)"), "$COLUMN_STATUS = ?", arrayOf("Terlambat"), null, null, null)
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        db.close()
        return count
    }

    fun isDatabaseEmpty(): Boolean {
        val db = readableDatabase
        val cursor = db.query(TABLE_TASKS, arrayOf("COUNT(*)"), null, null, null, null, null)
        var isEmpty = true
        if (cursor.moveToFirst()) {
            isEmpty = cursor.getInt(0) == 0
        }
        cursor.close()
        db.close()
        return isEmpty
    }
}