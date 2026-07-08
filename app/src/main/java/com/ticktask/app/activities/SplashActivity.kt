package com.ticktask.app.activities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.ticktask.app.R
import com.ticktask.app.database.DatabaseHelper
import com.ticktask.app.utils.NotificationScheduler

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // ======== CEK & ISI DATABASE JIKA KOSONG ========
        val dbHelper = DatabaseHelper(this)
        if (dbHelper.isDatabaseEmpty()) {
            val count = dbHelper.insertDummyDataManually()
            Toast.makeText(this, "$count data dummy berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
        }

        // ======== JADWALKAN NOTIFIKASI (HANYA SEKALI) ========
        try {
            val scheduler = NotificationScheduler(this)
            scheduler.scheduleDailyCheck()
        } catch (e: Exception) {
            // Jika gagal, jangan crash aplikasi
            e.printStackTrace()
        }

        // ======== DELAY UNTUK PINDAH HALAMAN ========
        Handler(Looper.getMainLooper()).postDelayed({
            val currentUser = FirebaseAuth.getInstance().currentUser
            val intent = if (currentUser != null) {
                Intent(this, MainActivity::class.java)
            } else {
                Intent(this, LoginActivity::class.java)
            }
            startActivity(intent)
            finish()
        }, 2000)
    }
}