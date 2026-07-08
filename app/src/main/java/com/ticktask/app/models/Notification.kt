package com.ticktask.app.models

data class Notification(
    val id: Int = 0,
    val taskId: Int,
    val title: String,
    val message: String,
    val timestamp: String,
    val isRead: Boolean = false
)