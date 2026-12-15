package com.example.campusstudyapp.adapter
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.*
import com.example.campusstudyapp.data.local.StudyGroupEntity
import com.example.campusstudyapp.databinding.ItemStudyGroupBinding

class StudyGroupAdapter(private val onGroupClick: (StudyGroupEntity) -> Unit) :
    ListAdapter<StudyGroupEntity, StudyGroupAdapter.VH>(Diff) {
    override fun onCreateViewHolder(p: ViewGroup, t: Int) = VH(ItemStudyGroupBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun onBindViewHolder(h: VH, pos: Int) {
        val g = getItem(pos)
        h.b.tvGroupTitle.text = g.title
        h.b.tvGroupCategory.text = g.category
        h.b.tvGroupCapacity.text = "Max: ${g.maxMembers} Members"
        h.b.tvGroupDescription.text = g.description
        h.itemView.setOnClickListener { onGroupClick(g) }
    }
    class VH(val b: ItemStudyGroupBinding) : RecyclerView.ViewHolder(b.root)
    companion object Diff : DiffUtil.ItemCallback<StudyGroupEntity>() {
        override fun areItemsTheSame(a: StudyGroupEntity, b: StudyGroupEntity) = a.id == b.id
        override fun areContentsTheSame(a: StudyGroupEntity, b: StudyGroupEntity) = a == b
    }
}
