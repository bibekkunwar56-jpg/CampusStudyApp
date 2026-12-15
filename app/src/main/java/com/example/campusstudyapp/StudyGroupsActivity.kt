package com.example.campusstudyapp
import android.os.Bundle
import android.text.InputType
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.*
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.campusstudyapp.adapter.StudyGroupAdapter
import com.example.campusstudyapp.data.local.StudyGroupEntity
import com.example.campusstudyapp.databinding.ActivityStudyGroupsBinding

class StudyGroupsActivity : AppCompatActivity() {
    private lateinit var b: ActivityStudyGroupsBinding
    private val vm: CampusViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityStudyGroupsBinding.inflate(layoutInflater)
        setContentView(b.root)
        val adapter = StudyGroupAdapter { g ->
            AlertDialog.Builder(this).setTitle(g.title)
                .setMessage("Category: ${g.category}\nCapacity: ${g.maxMembers} students\n\n${g.description}")
                .setPositiveButton("Join Group") { _, _ -> Toast.makeText(this, "Joined ${g.title}!", Toast.LENGTH_SHORT).show() }
                .setNegativeButton("Delete") { _, _ -> vm.deleteGroup(g) }
                .setNeutralButton("Close", null).show()
        }
        b.rvStudyGroups.layoutManager = LinearLayoutManager(this)
        b.rvStudyGroups.adapter = adapter
        vm.allGroups.observe(this) { adapter.submitList(it) }
        b.btnBackGroups.setOnClickListener { finish() }
        b.btnAddGroup.setOnClickListener {
            val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(50, 20, 50, 10) }
            val t = EditText(this).apply { hint = "Group Title" }
            val c = EditText(this).apply { hint = "Category / Subject" }
            val m = EditText(this).apply { hint = "Max Members"; inputType = InputType.TYPE_CLASS_NUMBER }
            val d = EditText(this).apply { hint = "Description" }
            listOf(t, c, m, d).forEach { box.addView(it) }
            AlertDialog.Builder(this).setTitle("Create Study Group").setView(box)
                .setPositiveButton("Create") { _, _ ->
                    if (t.text.isNotBlank()) vm.insertGroup(StudyGroupEntity(title = t.text.toString(), category = c.text.toString().ifBlank { "General" }, maxMembers = m.text.toString().toIntOrNull() ?: 5, description = d.text.toString().ifBlank { "Campus study session" }))
                }.setNegativeButton("Cancel", null).show()
        }
    }
}
