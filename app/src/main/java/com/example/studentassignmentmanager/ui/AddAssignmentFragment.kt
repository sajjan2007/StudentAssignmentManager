
package com.example.studentassignmentmanager.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.studentassignmentmanager.MainActivity
import com.example.studentassignmentmanager.R
import com.example.studentassignmentmanager.data.AssignmentEntity
import com.example.studentassignmentmanager.data.SubjectEntity
import com.example.studentassignmentmanager.databinding.FragmentAddAssignmentBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class AddAssignmentFragment :
    Fragment(R.layout.fragment_add_assignment) {

    private var selectedDate = ""
    private var subjects: List<SubjectEntity> = emptyList()
    private var existingAssignment: AssignmentEntity? = null

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val binding = FragmentAddAssignmentBinding.bind(view)
        val repository = (requireActivity() as MainActivity).repository

        val assignmentId =
            arguments?.getInt("assignmentId", -1) ?: -1

        selectedDate = ""
        existingAssignment = null

        binding.btnSaveAssignment.isEnabled = false

        // Load subjects and existing assignment
        viewLifecycleOwner.lifecycleScope.launch {

            subjects = repository.allSubjects.first {
                it.isNotEmpty()
            }

            val subjectAdapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                subjects.map { it.subjectName }
            )

            subjectAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )

            binding.spinnerSubject.adapter = subjectAdapter

            if (assignmentId != -1) {

                existingAssignment =
                    repository.getAssignmentById(assignmentId)

                val assignment = existingAssignment

                if (assignment == null) {
                    Toast.makeText(
                        requireContext(),
                        "Assignment not found",
                        Toast.LENGTH_SHORT
                    ).show()

                    findNavController().popBackStack()
                    return@launch
                }

                binding.tvFormTitle.text = "Edit Assignment"
                binding.btnSaveAssignment.text = "Update Assignment"

                binding.etTitle.setText(assignment.title)

                binding.etDescription.setText(
                    assignment.description ?: ""
                )

                selectedDate = assignment.dueDate
                binding.btnSelectDate.text = selectedDate

                val subjectPosition = subjects.indexOfFirst {
                    it.subjectId == assignment.subjectId
                }

                if (subjectPosition >= 0) {
                    binding.spinnerSubject.setSelection(
                        subjectPosition
                    )
                }
            }

            binding.btnSaveAssignment.isEnabled = true
        }

        // Date picker
        binding.btnSelectDate.setOnClickListener {

            val calendar = Calendar.getInstance()

            if (selectedDate.isNotEmpty()) {
                val parts = selectedDate.split("-")

                if (parts.size == 3) {
                    calendar.set(
                        parts[0].toInt(),
                        parts[1].toInt() - 1,
                        parts[2].toInt()
                    )
                }
            }

            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->

                    selectedDate = String.format(
                        Locale.US,
                        "%04d-%02d-%02d",
                        year,
                        month + 1,
                        day
                    )

                    binding.btnSelectDate.text = selectedDate
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Save or update assignment
        binding.btnSaveAssignment.setOnClickListener {

            val title = binding.etTitle.text.toString().trim()

            val description =
                binding.etDescription.text.toString().trim()

            val subjectPosition =
                binding.spinnerSubject.selectedItemPosition

            if (title.isEmpty()) {
                binding.etTitle.error = "Enter assignment title"
                binding.etTitle.requestFocus()
                return@setOnClickListener
            }

            if (subjectPosition !in subjects.indices) {
                Toast.makeText(
                    requireContext(),
                    "Please select a subject",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (selectedDate.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    "Please select a due date",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val subjectId = subjects[subjectPosition].subjectId

            binding.btnSaveAssignment.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {

                val oldAssignment = existingAssignment

                if (oldAssignment == null) {

                    val newAssignment = AssignmentEntity(
                        subjectId = subjectId,
                        title = title,
                        description = description.ifBlank { null },
                        dueDate = selectedDate,
                        status = "PENDING"
                    )

                    repository.insertAssignment(newAssignment)

                } else {

                    val updatedAssignment = oldAssignment.copy(
                        subjectId = subjectId,
                        title = title,
                        description = description.ifBlank { null },
                        dueDate = selectedDate
                    )

                    repository.updateAssignment(updatedAssignment)
                }

                Toast.makeText(
                    requireContext(),
                    if (oldAssignment == null)
                        "Assignment saved successfully"
                    else
                        "Assignment updated successfully",
                    Toast.LENGTH_SHORT
                ).show()

                findNavController().popBackStack()
            }
        }

        // Cancel button
        binding.btnCancel.setOnClickListener {
            findNavController().popBackStack()
        }
    }
}
