package com.example.campusstudyapp

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.*
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.campusstudyapp.adapter.TaskAdapter
import com.example.campusstudyapp.data.local.*
import com.example.campusstudyapp.databinding.ActivityGroupDetailBinding
import java.text.SimpleDateFormat
import java.util.*

class GroupDetailActivity : AppCompatActivity() {
    private lateinit var b: ActivityGroupDetailBinding
    private val vm: CampusViewModel by viewModels()
    private var groupId: Int = -1
    private var currentGroup: StudyGroupEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityGroupDetailBinding.inflate(layoutInflater)
        setContentView(b.root)

        groupId = intent.getIntExtra("GROUP_ID", -1)
        if (groupId == -1) { finish(); return }

        loadChatHistory()

        val taskAdapter = TaskAdapter { task ->
            val next = if (task.status.equals("Completed", true)) "Pending" else "Completed"
            AlertDialog.Builder(this).setTitle(task.taskTitle)
                .setMessage("Assigned to: ${task.userId}\nDue: ${task.dueDate}\nStatus: ${task.status}")
                .setPositiveButton("Mark $next") { _, _ -> vm.updateTask(task.copy(status = next)) }
                .setNegativeButton("Delete") { _, _ -> vm.deleteTask(task) }
                .setNeutralButton("Close", null).show()
        }
        b.rvGroupTasks.layoutManager = LinearLayoutManager(this)
        b.rvGroupTasks.adapter = taskAdapter

        vm.allGroups.observe(this) { list ->
            val g = list.find { it.id == groupId }
            if (g == null) { finish(); return@observe }
            currentGroup = g
            val tag = currentStudentTag()
            val isJoined = g.description.contains(tag)
            b.tvDetailCategory.text = "${g.category.uppercase()} • CAPACITY: ${g.maxMembers} STUDENTS"
            b.tvDetailTitle.text = g.title
            b.tvDetailDesc.text = g.description
            b.btnJoinLeaveGroup.text = if (isJoined) "Joined ✓ (Tap to Leave Group)" else "Apply to Join Study Group"
        }

        vm.allTasks.observe(this) { tasks ->
            taskAdapter.submitList(tasks.filter { it.groupId == groupId })
        }

        b.btnBackDetail.setOnClickListener { finish() }

        b.btnJoinLeaveGroup.setOnClickListener {
            val g = currentGroup ?: return@setOnClickListener
            val tag = currentStudentTag()
            val line = "\nJoined: $tag"
            val newDesc = if (g.description.contains(tag)) g.description.replace(line, "") else g.description + line
            vm.updateGroup(g.copy(description = newDesc))
            Toast.makeText(this, if (newDesc.contains(tag)) "Joined group!" else "Left group", Toast.LENGTH_SHORT).show()
        }

        b.btnSendChat.setOnClickListener {
            val msg = b.etChatInput.text.toString().trim()
            if (msg.isNotEmpty()) {
                val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                val entry = "[$time] ${currentStudentTag()}: $msg"
                val chatPrefs = getSharedPreferences("group_chats", MODE_PRIVATE)
                val existing = chatPrefs.getString("chat_$groupId", "") ?: ""
                val updated = if (existing.isEmpty()) entry else "$existing\n$entry"
                chatPrefs.edit().putString("chat_$groupId", updated).apply()
                b.etChatInput.text.clear()
                loadChatHistory()
            }
        }

        b.btnAddGroupTask.setOnClickListener {
            val uid = getSharedPreferences("session", MODE_PRIVATE).getString("userId", "2025621097") ?: "2025621097"
            val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(50, 20, 50, 10) }
            val etTitle = EditText(this).apply { hint = "Group Task Title (e.g., Prepare Slides)" }
            val etDue = EditText(this).apply { hint = "Due Date (e.g., 2026-12-20)" }
            box.addView(etTitle); box.addView(etDue)
            AlertDialog.Builder(this).setTitle("Assign Task to Group (ID: $uid)").setView(box)
                .setPositiveButton("Assign") { _, _ ->
                    if (etTitle.text.isNotBlank()) {
                        vm.insertTask(TaskEntity(groupId = groupId, userId = uid, taskTitle = etTitle.text.toString(), dueDate = etDue.text.toString().ifBlank { "2026-12-20" }, status = "Pending"))
                    }
                }.setNegativeButton("Cancel", null).show()
        }

        b.btnEditGroupDetail.setOnClickListener {
            val g = currentGroup ?: return@setOnClickListener
            val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(50, 20, 50, 10) }
            val t = EditText(this).apply { setText(g.title) }
            val c = EditText(this).apply { setText(g.category) }
            val m = EditText(this).apply { inputType = InputType.TYPE_CLASS_NUMBER; setText(g.maxMembers.toString()) }
            val d = EditText(this).apply { setText(g.description) }
            listOf(t, c, m, d).forEach { box.addView(it) }
            AlertDialog.Builder(this).setTitle("Edit Study Group").setView(box)
                .setPositiveButton("Save") { _, _ ->
                    if (t.text.isNotBlank()) vm.updateGroup(g.copy(title = t.text.toString(), category = c.text.toString(), maxMembers = m.text.toString().toIntOrNull() ?: g.maxMembers, description = d.text.toString()))
                }.setNegativeButton("Cancel", null).show()
        }

        b.btnDeleteGroupDetail.setOnClickListener {
            val g = currentGroup ?: return@setOnClickListener
            AlertDialog.Builder(this).setTitle("Delete Group?")
                .setMessage("Delete '${g.title}' permanently?")
                .setPositiveButton("Delete") { _, _ -> vm.deleteGroup(g) }
                .setNegativeButton("Cancel", null).show()
        }
    }

    private fun loadChatHistory() {
        val history = getSharedPreferences("group_chats", MODE_PRIVATE).getString("chat_$groupId", "") ?: ""
        b.tvChatMessages.text = if (history.isEmpty()) "No messages yet. Start the group discussion!" else history
        b.svChat.post { b.svChat.fullScroll(View.FOCUS_DOWN) }
    }

    private fun currentStudentTag(): String {
        val prefs = getSharedPreferences("session", MODE_PRIVATE)
        val name = prefs.getString("userName", "Kunwar Bibek") ?: "Kunwar Bibek"
        val id = prefs.getString("userId", "2025621097") ?: "2025621097"
        return "$name ($id)"
    }
}
