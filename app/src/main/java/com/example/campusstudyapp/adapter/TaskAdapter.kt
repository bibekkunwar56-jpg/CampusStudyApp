package com.example.campusstudyapp.adapter
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.*
import com.example.campusstudyapp.data.local.TaskEntity
import com.example.campusstudyapp.databinding.ItemTaskBinding

class TaskAdapter(private val onTaskClick: (TaskEntity) -> Unit) :
    ListAdapter<TaskEntity, TaskAdapter.VH>(Diff) {
    override fun onCreateViewHolder(p: ViewGroup, t: Int) = VH(ItemTaskBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun onBindViewHolder(h: VH, pos: Int) {
        val task = getItem(pos)
        h.b.tvTaskTitle.text = task.taskTitle
        h.b.tvDueDate.text = "Due: ${task.dueDate} • ID: ${task.userId}"
        h.b.tvStatus.text = task.status
        val done = task.status.equals("Completed", true)
        h.b.tvStatus.setBackgroundColor(Color.parseColor(if (done) "#DCFCE7" else "#FEF3C7"))
        h.b.tvStatus.setTextColor(Color.parseColor(if (done) "#15803D" else "#B45309"))
        h.itemView.setOnClickListener { onTaskClick(task) }
    }
    class VH(val b: ItemTaskBinding) : RecyclerView.ViewHolder(b.root)
    companion object Diff : DiffUtil.ItemCallback<TaskEntity>() {
        override fun areItemsTheSame(a: TaskEntity, b: TaskEntity) = a.id == b.id
        override fun areContentsTheSame(a: TaskEntity, b: TaskEntity) = a == b
    }
}
