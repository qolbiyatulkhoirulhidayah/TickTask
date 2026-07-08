package com.ticktask.app.models

data class Task(
    var id: Int = 0,
    var mataKuliah: String = "",
    var namaTugas: String = "",
    var deskripsi: String = "",
    var deadline: String = "",
    var prioritas: String = "",  // "Tinggi", "Sedang", "Rendah"
    var status: String = "",     // "Belum dimulai", "Dalam pengerjaan", "Selesai", "Terlambat"
    var progress: Int = 0
)