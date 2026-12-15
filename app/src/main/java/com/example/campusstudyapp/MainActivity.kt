package com.example.campusstudyapp
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.campusstudyapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var b: ActivityMainBinding
    private val vm: CampusViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)
        vm.allGroups.observe(this) { b.tvGroupCount.text = it.size.toString() }
        vm.allTasks.observe(this) { list -> b.tvPendingTaskCount.text = list.count { !it.status.equals("Completed", true) }.toString() }
        b.btnViewGroups.setOnClickListener { startActivity(Intent(this, StudyGroupsActivity::class.java)) }
        b.btnViewTasks.setOnClickListener { startActivity(Intent(this, TasksActivity::class.java)) }
    }
}
