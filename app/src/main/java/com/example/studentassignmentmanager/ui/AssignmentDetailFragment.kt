
package com.example.studentassignmentmanager.ui

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.studentassignmentmanager.MainActivity
import com.example.studentassignmentmanager.R
import com.example.studentassignmentmanager.data.AssignmentEntity
import com.example.studentassignmentmanager.databinding.FragmentAssignmentDetailBinding
import kotlinx.coroutines.launch

class AssignmentDetailFragment :
    Fragment(R.layout.fragment_assignment_detail) {

    private var currentAssignment: AssignmentEntity? = null

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val binding = FragmentAssignmentDetailBinding.bind(view)
        val repository = (requireActivity() as MainActivity).repository

        val assignmentId =
            arguments?.getInt("assignmentId", -1) ?: -1

        currentAssignment = null

        binding.btnMarkCompleted.isEnabled = false
        binding.btnEditAssignment.isEnabled = false
        binding.btnDeleteAssignment.isEnabled = false

        // Load assignment details
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {
                repository.allAssignments.collect { assignments ->

                    val assignment = assignments.find {
                        it.assignmentId == assignmentId
                    }

                    if (assignment == null) {
                        currentAssignment = null
                        findNavController().popBackStack()
                        return@collect
                    }

                    currentAssignment = assignment

                    val subject = repository.getSubjectById(
                        assignment.subjectId
                    )

                    binding.tvDetailTitle.text = assignment.title

                    binding.tvDetailSubject.text =
                        subject?.subjectName ?: "Unknown Subject"

                    binding.tvDetailDueDate.text =
                        assignment.dueDate

                    binding.tvDetailDescription.text =
                        assignment.description ?: "No description"

                    binding.tvDetailStatus.text = assignment.status

                    if (assignment.status == "COMPLETED") {

                        binding.tvDetailStatus.setBackgroundColor(
                            Color.parseColor("#DCFCE7")
                        )

                        binding.tvDetailStatus.setTextColor(
                            Color.parseColor("#166534")
                        )

                        binding.btnMarkCompleted.text =
                            "Mark as Pending"

                    } else {

                        binding.tvDetailStatus.setBackgroundColor(
                            Color.parseColor("#FEF3C7")
                        )

                        binding.tvDetailStatus.setTextColor(
                            Color.parseColor("#92400E")
                        )

                        binding.btnMarkCompleted.text =
                            "Mark as Completed"
                    }

                    binding.btnMarkCompleted.isEnabled = true
                    binding.btnEditAssignment.isEnabled = true
                    binding.btnDeleteAssignment.isEnabled = true
                }
            }
        }

        // Change assignment status
        binding.btnMarkCompleted.setOnClickListener {

            val assignment = currentAssignment
                ?: return@setOnClickListener

            val newStatus =
                if (assignment.status == "PENDING")
                    "COMPLETED"
                else
                    "PENDING"

            binding.btnMarkCompleted.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {

                repository.updateStatus(
                    assignment.assignmentId,
                    newStatus
                )

                Toast.makeText(
                    requireContext(),
                    "Status updated successfully",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Edit assignment
        binding.btnEditAssignment.setOnClickListener {

            val assignment = currentAssignment
                ?: return@setOnClickListener

            findNavController().navigate(
                R.id.action_detail_to_edit,
                bundleOf(
                    "assignmentId" to assignment.assignmentId
                )
            )
        }

        // Delete assignment
        binding.btnDeleteAssignment.setOnClickListener {

            val assignment = currentAssignment
                ?: return@setOnClickListener

            AlertDialog.Builder(requireContext())
                .setTitle("Delete Assignment")
                .setMessage(
                    "Are you sure you want to delete this assignment?"
                )
                .setPositiveButton("Delete") { _, _ ->

                    binding.btnDeleteAssignment.isEnabled = false

                    viewLifecycleOwner.lifecycleScope.launch {

                        repository.deleteAssignment(assignment)

                        Toast.makeText(
                            requireContext(),
                            "Assignment deleted successfully",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // Return to assignment list
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }
    }
}
