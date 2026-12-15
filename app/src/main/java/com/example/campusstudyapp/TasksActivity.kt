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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTasksBinding.inflate(layoutInflater)
        setContentView(b.root)
        val adapter = TaskAdapter { task ->
            val next = if (task.status.equals("Completed", true)) "Pending" else "Completed"
            AlertDialog.Builder(this).setTitle(task.taskTitle)
                .setMessage("Due: ${task.dueDate}\nStatus: ${task.status}")
                .setPositiveButton("Mark $next") { _, _ -> vm.updateTask(task.copy(status = next)) }
                .setNegativeButton("Delete") { _, _ -> vm.deleteTask(task) }
                .setNeutralButton("Close", null).show()
        }
        b.rvTasks.layoutManager = LinearLayoutManager(this)
        b.rvTasks.adapter = adapter
        vm.allTasks.observe(this) { adapter.submitList(it) }
        b.btnBackTasks.setOnClickListener { finish() }
        b.btnAddTask.setOnClickListener {
            val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(50, 20, 50, 10) }
            val t = EditText(this).apply { hint = "Assignment / Task Title" }
            val d = EditText(this).apply { hint = "Due Date (e.g., 2026-12-20)" }
            box.addView(t); box.addView(d)
            AlertDialog.Builder(this).setTitle("Add Assignment / Task").setView(box)
                .setPositiveButton("Save") { _, _ ->
                    if (t.text.isNotBlank()) vm.insertTask(TaskEntity(groupId = 1, userId = "2025621097", taskTitle = t.text.toString(), dueDate = d.text.toString().ifBlank { "2026-12-20" }, status = "Pending"))
                }.setNegativeButton("Cancel", null).show()
        }
    }
}
