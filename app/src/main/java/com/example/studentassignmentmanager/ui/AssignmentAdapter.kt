
package com.example.studentassignmentmanager.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.studentassignmentmanager.data.AssignmentEntity
import com.example.studentassignmentmanager.databinding.ItemAssignmentBinding

class AssignmentAdapter(
    private val onItemClick: (AssignmentEntity) -> Unit
) : RecyclerView.Adapter<AssignmentAdapter.AssignmentViewHolder>() {

    private var assignments: List<AssignmentEntity> = emptyList()
    private var subjectNames: Map<Int, String> = emptyMap()

    fun submitData(
        newAssignments: List<AssignmentEntity>,
        newSubjectNames: Map<Int, String>
    ) {
        assignments = newAssignments
        subjectNames = newSubjectNames
        notifyDataSetChanged()
    }

    inner class AssignmentViewHolder(
        private val binding: ItemAssignmentBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(assignment: AssignmentEntity) {

            binding.tvAssignmentTitle.text = assignment.title

            binding.tvSubjectName.text =
                subjectNames[assignment.subjectId] ?: "Unknown Subject"

            binding.tvDueDate.text = "Due: ${assignment.dueDate}"

            binding.tvStatus.text = assignment.status

            if (assignment.status == "COMPLETED") {
                binding.tvStatus.setBackgroundColor(
                    Color.parseColor("#DCFCE7")
                )
                binding.tvStatus.setTextColor(
                    Color.parseColor("#166534")
                )
            } else {
                binding.tvStatus.setBackgroundColor(
                    Color.parseColor("#FEF3C7")
                )
                binding.tvStatus.setTextColor(
                    Color.parseColor("#92400E")
                )
            }

            binding.root.setOnClickListener {
                onItemClick(assignment)
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AssignmentViewHolder {

        val binding = ItemAssignmentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return AssignmentViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: AssignmentViewHolder,
        position: Int
    ) {
        holder.bind(assignments[position])
    }

    override fun getItemCount(): Int = assignments.size
}
