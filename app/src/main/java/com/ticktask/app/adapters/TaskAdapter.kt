package com.ticktask.app.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.RecyclerView
import com.ticktask.app.R
import com.ticktask.app.fragments.BottomSheetTaskDetailFragment
import com.ticktask.app.models.Task
import com.ticktask.app.views.CircularProgressView

class TaskAdapter(
    private val context: Context,
    private var taskList: List<Task>
) : RecyclerView.Adapter<TaskAdapter.ViewHolder>() {

    fun updateTasks(newList: List<Task>) {
        this.taskList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_task_detail, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val task = taskList[position]

        holder.tvCourseName.text = task.mataKuliah
        holder.tvTaskTitle.text = task.namaTugas
        holder.tvDeadline.text = task.deadline

        // ============================================================
        // SET PRIORITY BADGE - WARNA SESUAI PRIORITAS
        // ============================================================
        when (task.prioritas) {
            "Tinggi" -> {
                holder.llPriorityBadge.setBackgroundResource(R.drawable.bg_priority_rounded_high)
                holder.tvPriority.setTextColor(ContextCompat.getColor(context, R.color.priority_high_text))
                holder.tvPriority.text = "Tinggi"
            }
            "Sedang" -> {
                holder.llPriorityBadge.setBackgroundResource(R.drawable.bg_priority_medium)
                holder.tvPriority.setTextColor(ContextCompat.getColor(context, R.color.priority_medium_text))
                holder.tvPriority.text = "Sedang"
            }
            "Rendah" -> {
                holder.llPriorityBadge.setBackgroundResource(R.drawable.bg_priority_low)
                holder.tvPriority.setTextColor(ContextCompat.getColor(context, R.color.priority_low_text))
                holder.tvPriority.text = "Rendah"
            }
            else -> {
                holder.llPriorityBadge.setBackgroundResource(R.drawable.bg_priority_medium)
                holder.tvPriority.setTextColor(ContextCompat.getColor(context, R.color.priority_medium_text))
                holder.tvPriority.text = task.prioritas
            }
        }

        // ============================================================
        // CIRCULAR PROGRESS
        // ============================================================
        holder.circularProgress.setProgress(task.progress.toFloat())

        // ============================================================
        // CLICK LISTENER - BOTTOM SHEET
        // ============================================================
        holder.itemView.setOnClickListener {
            if (context is FragmentActivity) {
                val bottomSheet = BottomSheetTaskDetailFragment.newInstance(task.id)
                bottomSheet.show(context.supportFragmentManager, "TaskDetail")
            }
        }
    }

    override fun getItemCount(): Int = taskList.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCourseName: TextView = itemView.findViewById(R.id.tv_course_name)
        val tvTaskTitle: TextView = itemView.findViewById(R.id.tv_task_title)
        val tvDeadline: TextView = itemView.findViewById(R.id.tv_deadline)
        val llPriorityBadge: LinearLayout = itemView.findViewById(R.id.ll_priority_badge)
        val tvPriority: TextView = itemView.findViewById(R.id.tv_priority)
        val circularProgress: CircularProgressView = itemView.findViewById(R.id.circular_progress)
    }
}