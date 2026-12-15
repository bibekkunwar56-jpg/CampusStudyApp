package com.example.campusstudyapp

import android.os.Bundle
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.*
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.campusstudyapp.adapter.TaskAdapter
import com.example.campusstudyapp.data.local.TaskEntity
import com.example.campusstudyapp.databinding.ActivityTasksBinding

class TasksActivity : AppCompatActivity() {
    private lateinit var b: ActivityTasksBinding
    private val vm: CampusViewModel by viewModels()
    private var fullTasks: List<TaskEntity> = emptyList()
    private var statusFilter = "All"
    private var onlyMine = false
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTasksBinding.inflate(layoutInflater)
        setContentView(b.root)

        adapter = TaskAdapter { task ->
            val next = if (task.status.equals("Completed", true)) "Pending" else "Completed"
            AlertDialog.Builder(this).setTitle(task.taskTitle)
                .setMessage("Assigned ID: ${task.userId}\nDue: ${task.dueDate}\nStatus: ${task.status}")
                .setPositiveButton("Mark $next") { _, _ -> vm.updateTask(task.copy(status = next)) }
                .setNegativeButton("Delete") { _, _ -> vm.deleteTask(task) }
                .setNeutralButton("Close", null).show()
        }
        b.rvTasks.layoutManager = LinearLayoutManager(this)
        b.rvTasks.adapter = adapter

        vm.allTasks.observe(this) { fullTasks = it; applyFilter() }
        b.btnFilterAllTasks.setOnClickListener { statusFilter = "All"; onlyMine = false; b.btnFilterMyTasks.text = "My Tasks"; applyFilter() }
        b.btnFilterPending.setOnClickListener { statusFilter = "Pending"; applyFilter() }
        b.btnFilterCompleted.setOnClickListener { statusFilter = "Completed"; applyFilter() }
        b.btnFilterMyTasks.setOnClickListener { onlyMine = !onlyMine; b.btnFilterMyTasks.text = if (onlyMine) "My Tasks ✓" else "My Tasks"; applyFilter() }
        b.btnBackTasks.setOnClickListener { finish() }
        b.btnAddTask.setOnClickListener {
            val uid = getSharedPreferences("session", MODE_PRIVATE).getString("userId", "2025621097") ?: "2025621097"
            val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(50, 20, 50, 10) }
            val t = EditText(this).apply { hint = "Assignment / Task Title" }
            val d = EditText(this).apply { hint = "Due Date (e.g., 2026-12-20)" }
            box.addView(t); box.addView(d)
            AlertDialog.Builder(this).setTitle("Add Task (ID: $uid)").setView(box)
                .setPositiveButton("Save") { _, _ ->
                    if (t.text.isNotBlank()) vm.insertTask(TaskEntity(groupId = 1, userId = uid, taskTitle = t.text.toString(), dueDate = d.text.toString().ifBlank { "2026-12-20" }, status = "Pending"))
                }.setNegativeButton("Cancel", null).show()
        }
    }

    private fun applyFilter() {
        val uid = getSharedPreferences("session", MODE_PRIVATE).getString("userId", "2025621097") ?: "2025621097"
        adapter.submitList(fullTasks.filter { task ->
            val stOk = statusFilter == "All" || task.status.equals(statusFilter, true)
            val userOk = !onlyMine || task.userId == uid
            stOk && userOk
        })
    }
}
