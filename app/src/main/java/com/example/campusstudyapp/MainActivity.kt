package com.example.campusstudyapp

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.campusstudyapp.data.local.*
import com.example.campusstudyapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var b: ActivityMainBinding
    private val vm: CampusViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        refreshProfileUI()

        vm.allGroups.observe(this) { b.tvGroupCount.text = it.size.toString() }
        vm.allTasks.observe(this) { list ->
            val done = list.count { it.status.equals("Completed", true) }
            b.tvCompletedTaskCount.text = done.toString()
            b.tvPendingTaskCount.text = (list.size - done).toString()
        }

        b.btnSwitchUser.setOnClickListener { showLoginDialog() }
        b.btnViewGroups.setOnClickListener { startActivity(Intent(this, StudyGroupsActivity::class.java)) }
        b.btnViewTasks.setOnClickListener { startActivity(Intent(this, TasksActivity::class.java)) }
        b.btnLoadDemo.setOnClickListener {
            b.btnLoadDemo.isEnabled = false
            val uid = getSharedPreferences("session", MODE_PRIVATE).getString("userId", "2025621097") ?: "2025621097"
            vm.insertGroup(StudyGroupEntity(title = "Android Kotlin Capstone", category = "Programming", maxMembers = 5, description = "Weekly Room DB & MVVM practice in Library 3F."))
            vm.insertGroup(StudyGroupEntity(title = "Korean TOPIK Speaking Club", category = "Language", maxMembers = 4, description = "Practice Korean conversation every Thursday at 5 PM."))
            vm.insertTask(TaskEntity(groupId = 1, userId = uid, taskTitle = "Submit Final Android ZIP", dueDate = "2026-12-18", status = "Pending"))
            vm.insertTask(TaskEntity(groupId = 1, userId = uid, taskTitle = "Push Source Code to GitHub", dueDate = "2026-12-15", status = "Completed"))
            Toast.makeText(this, "Sample Data Loaded!", Toast.LENGTH_SHORT).show()
            b.btnLoadDemo.postDelayed({ b.btnLoadDemo.isEnabled = true }, 1000)
        }
    }

    private fun refreshProfileUI() {
        val prefs = getSharedPreferences("session", MODE_PRIVATE)
        b.tvProfileName.text = prefs.getString("userName", "Kunwar Bibek")
        val id = prefs.getString("userId", "2025621097")
        val dept = prefs.getString("userDept", "Computer Software")
        b.tvProfileDetails.text = "ID: $id • $dept"
    }

    private fun showLoginDialog() {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(50, 20, 50, 10) }
        val etId = EditText(this).apply { hint = "Student ID (e.g., 2025621098)" }
        val etName = EditText(this).apply { hint = "Student Name (e.g., Minho Kim)" }
        val etDept = EditText(this).apply { hint = "Department (e.g., Computer Software)" }
        listOf(etId, etName, etDept).forEach { box.addView(it) }

        AlertDialog.Builder(this)
            .setTitle("Student Login / Switch Profile")
            .setView(box)
            .setPositiveButton("Login") { _, _ ->
                val id = etId.text.toString().trim()
                val name = etName.text.toString().trim()
                val dept = etDept.text.toString().trim().ifEmpty { "Computer Software" }
                if (id.isNotEmpty() && name.isNotEmpty()) {
                    getSharedPreferences("session", MODE_PRIVATE).edit()
                        .putString("userId", id)
                        .putString("userName", name)
                        .putString("userDept", dept)
                        .apply()
                    refreshProfileUI()
                    Toast.makeText(this, "Welcome, $name ($id)!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Please enter Student ID and Name", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
