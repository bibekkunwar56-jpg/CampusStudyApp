package com.example.campusstudyapp

import android.os.Bundle
import android.text.*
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
    private var fullList: List<StudyGroupEntity> = emptyList()
    private var selectedCategory = "All"
    private lateinit var adapter: StudyGroupAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityStudyGroupsBinding.inflate(layoutInflater)
        setContentView(b.root)

        adapter = StudyGroupAdapter { g ->
            val i = android.content.Intent(this, GroupDetailActivity::class.java)
            i.putExtra("GROUP_ID", g.id)
            startActivity(i)
        }
        b.rvStudyGroups.layoutManager = LinearLayoutManager(this)
        b.rvStudyGroups.adapter = adapter

        vm.allGroups.observe(this) { fullList = it; applyFilter() }
        b.etSearchGroup.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = applyFilter()
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
        b.btnFilterAllGroups.setOnClickListener { selectedCategory = "All"; applyFilter() }
        b.btnFilterProg.setOnClickListener { selectedCategory = "Programming"; applyFilter() }
        b.btnFilterLang.setOnClickListener { selectedCategory = "Language"; applyFilter() }
        b.btnBackGroups.setOnClickListener { finish() }
        b.btnAddGroup.setOnClickListener { showGroupForm(null) }
        b.btnMergeGroups.setOnClickListener { showMergeGroupsDialog() }
    }

    private fun currentStudentTag(): String {
        val prefs = getSharedPreferences("session", MODE_PRIVATE)
        val name = prefs.getString("userName", "Kunwar Bibek") ?: "Kunwar Bibek"
        val id = prefs.getString("userId", "2025621097") ?: "2025621097"
        return "$name ($id)"
    }

    private fun applyFilter() {
        val q = b.etSearchGroup.text.toString().trim().lowercase()
        adapter.submitList(fullList.filter { g ->
            val catOk = selectedCategory == "All" || g.category.contains(selectedCategory, true)
            val txtOk = q.isEmpty() || g.title.lowercase().contains(q) || g.description.lowercase().contains(q)
            catOk && txtOk
        })
    }

    private fun showMergeGroupsDialog() {
        if (fullList.size < 2) {
            Toast.makeText(this, "Create at least 2 study groups to merge!", Toast.LENGTH_SHORT).show()
            return
        }
        val names = fullList.map { "${it.title} [${it.category}]" }.toTypedArray()
        val checked = BooleanArray(fullList.size)
        AlertDialog.Builder(this)
            .setTitle("Select 2 Study Groups to Merge")
            .setMultiChoiceItems(names, checked) { _, which, isChecked -> checked[which] = isChecked }
            .setPositiveButton("Merge Selected") { _, _ ->
                val selected = fullList.filterIndexed { index, _ -> checked[index] }
                if (selected.size != 2) {
                    Toast.makeText(this, "Please select exactly 2 groups to merge", Toast.LENGTH_SHORT).show()
                } else {
                    val g1 = selected[0]
                    val g2 = selected[1]
                    val merged = StudyGroupEntity(
                        title = "${g1.title} + ${g2.title}",
                        category = g1.category,
                        maxMembers = g1.maxMembers + g2.maxMembers,
                        description = "Merged (${currentStudentTag()}):\n• ${g1.description}\n• ${g2.description}"
                    )
                    vm.insertGroup(merged)
                    vm.deleteGroup(g1)
                    vm.deleteGroup(g2)
                    Toast.makeText(this, "Merged into '${merged.title}'!", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showGroupForm(existing: StudyGroupEntity?) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(50, 20, 50, 10) }
        val t = EditText(this).apply { hint = "Group Title"; setText(existing?.title ?: "") }
        val c = EditText(this).apply { hint = "Category (Programming / Language / General)"; setText(existing?.category ?: "") }
        val m = EditText(this).apply { hint = "Max Members"; inputType = InputType.TYPE_CLASS_NUMBER; setText(existing?.maxMembers?.toString() ?: "") }
        val d = EditText(this).apply { hint = "Description"; setText(existing?.description ?: "") }
        listOf(t, c, m, d).forEach { box.addView(it) }
        AlertDialog.Builder(this).setTitle(if (existing == null) "Create Study Group" else "Edit Study Group").setView(box)
            .setPositiveButton("Save") { _, _ ->
                if (t.text.isNotBlank()) {
                    val descWithOwner = if (existing == null) "${d.text.toString().ifBlank { "Campus study session" }}\nCreated by: ${currentStudentTag()}" else d.text.toString()
                    val item = StudyGroupEntity(id = existing?.id ?: 0, title = t.text.toString(), category = c.text.toString().ifBlank { "Programming" }, maxMembers = m.text.toString().toIntOrNull() ?: 5, description = descWithOwner)
                    if (existing == null) vm.insertGroup(item) else vm.updateGroup(item)
                }
            }.setNegativeButton("Cancel", null).show()
    }
}
