package com.ticktask.app.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ticktask.app.R
import com.ticktask.app.database.DatabaseHelper
import com.ticktask.app.models.Notification

class NotificationAdapter(
    private val context: Context,
    private var list: List<Notification>
) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    fun updateData(newList: List<Notification>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val notif = list[position]
        holder.tvTitle.text = notif.title
        holder.tvMessage.text = notif.message
        holder.tvTimestamp.text = notif.timestamp

        // Ambil prioritas dari database
        val dbHelper = DatabaseHelper(context)
        val task = dbHelper.getTaskById(notif.taskId)
        val priority = task?.prioritas ?: "Sedang"
        holder.tvPriority.text = priority

        when (priority) {
            "Tinggi" -> {
                holder.tvPriority.setTextColor(ContextCompat.getColor(context, R.color.priority_high_text))
                holder.tvPriority.setBackgroundColor(ContextCompat.getColor(context, R.color.priority_high_bg))
            }
            "Sedang" -> {
                holder.tvPriority.setTextColor(ContextCompat.getColor(context, R.color.priority_medium_text))
                holder.tvPriority.setBackgroundColor(ContextCompat.getColor(context, R.color.priority_medium_bg))
            }
            "Rendah" -> {
                holder.tvPriority.setTextColor(ContextCompat.getColor(context, R.color.priority_low_text))
                holder.tvPriority.setBackgroundColor(ContextCompat.getColor(context, R.color.priority_low_bg))
            }
            else -> {
                holder.tvPriority.setTextColor(ContextCompat.getColor(context, R.color.priority_medium_text))
                holder.tvPriority.setBackgroundColor(ContextCompat.getColor(context, R.color.priority_medium_bg))
            }
        }
    }

    override fun getItemCount(): Int = list.size

    class ViewHolder(view: android.view.View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tv_notif_title)
        val tvMessage: TextView = view.findViewById(R.id.tv_notif_message)
        val tvTimestamp: TextView = view.findViewById(R.id.tv_notif_timestamp)
        val tvPriority: TextView = view.findViewById(R.id.tv_notif_priority)
    }
}