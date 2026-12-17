
package com.example.studentassignmentmanager.ui

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studentassignmentmanager.MainActivity
import com.example.studentassignmentmanager.R
import com.example.studentassignmentmanager.databinding.FragmentAssignmentListBinding
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class AssignmentListFragment :
    Fragment(R.layout.fragment_assignment_list) {

    private val selectedFilter = MutableStateFlow("ALL")
    private val searchKeyword = MutableStateFlow("")

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val binding = FragmentAssignmentListBinding.bind(view)
        val repository = (requireActivity() as MainActivity).repository

        val adapter = AssignmentAdapter { assignment ->

            findNavController().navigate(
                R.id.action_list_to_detail,
                bundleOf("assignmentId" to assignment.assignmentId)
            )
        }

        binding.rvAssignments.layoutManager =
            LinearLayoutManager(requireContext())

        binding.rvAssignments.adapter = adapter

        binding.etSearch.setText(searchKeyword.value)

        binding.etSearch.doAfterTextChanged {
            searchKeyword.value = it.toString().trim()
        }

        binding.btnAll.setOnClickListener {
            selectedFilter.value = "ALL"
        }

        binding.btnPending.setOnClickListener {
            selectedFilter.value = "PENDING"
        }

        binding.btnCompleted.setOnClickListener {
            selectedFilter.value = "COMPLETED"
        }

        binding.fabAddAssignment.setOnClickListener {
            findNavController().navigate(
                R.id.action_list_to_add
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {
                launch {
                    combine(
                        repository.allAssignments,
                        repository.allSubjects,
                        selectedFilter,
                        searchKeyword
                    ) { assignments, subjects, filter, keyword ->

                        val subjectNames = subjects.associate {
                            it.subjectId to it.subjectName
                        }

                        val filteredAssignments = assignments.filter {
                                assignment ->

                            val matchesFilter =
                                filter == "ALL" ||
                                        assignment.status == filter

                            val matchesSearch =
                                assignment.title.contains(
                                    keyword,
                                    ignoreCase = true
                                ) ||
                                        (subjectNames[assignment.subjectId]
                                            ?: "").contains(
                                            keyword,
                                            ignoreCase = true
                                        )

                            matchesFilter && matchesSearch
                        }

                        Pair(filteredAssignments, subjectNames)

                    }.collect { (assignments, subjectNames) ->

                        adapter.submitData(
                            assignments,
                            subjectNames
                        )

                        binding.tvEmpty.visibility =
                            if (assignments.isEmpty()) {
                                View.VISIBLE
                            } else {
                                View.GONE
                            }
                    }
                }

                launch {
                    selectedFilter.collect { filter ->

                        val buttons = mapOf(
                            "ALL" to binding.btnAll,
                            "PENDING" to binding.btnPending,
                            "COMPLETED" to binding.btnCompleted
                        )

                        buttons.forEach { (status, button) ->

                            val selected = status == filter

                            button.backgroundTintList =
                                ColorStateList.valueOf(
                                    Color.parseColor(
                                        if (selected) "#1E3A8A"
                                        else "#E2E8F0"
                                    )
                                )

                            button.setTextColor(
                                Color.parseColor(
                                    if (selected) "#FFFFFF"
                                    else "#1E3A8A"
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
