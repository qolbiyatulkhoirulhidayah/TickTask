package com.ticktask.app.models

data class User(
    val id: Int = 0,
    val email: String,
    val name: String,
    val photo: String = "" // Nama file gambar di drawable atau path
)