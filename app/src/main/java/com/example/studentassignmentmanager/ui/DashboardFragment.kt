
package com.example.studentassignmentmanager.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.studentassignmentmanager.MainActivity
import com.example.studentassignmentmanager.R
import com.example.studentassignmentmanager.databinding.FragmentDashboardBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardFragment : Fragment(R.layout.fragment_dashboard) {

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val binding = FragmentDashboardBinding.bind(view)
        val repository = (requireActivity() as MainActivity).repository

        binding.btnViewAssignments.setOnClickListener {
            findNavController().navigate(
                R.id.action_dashboard_to_list
            )
        }

        binding.btnAddAssignment.setOnClickListener {
            findNavController().navigate(
                R.id.action_dashboard_to_add
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {
                launch {
                    repository.pendingCount.collect { count ->
                        binding.tvPendingCount.text = count.toString()
                    }
                }

                launch {
                    repository.completedCount.collect { count ->
                        binding.tvCompletedCount.text = count.toString()
                    }
                }

                launch {
                    repository.pendingAssignments.collect { assignments ->

                        val today = SimpleDateFormat(
                            "yyyy-MM-dd",
                            Locale.US
                        ).format(Date())

                        val upcoming = assignments
                            .filter { it.dueDate >= today }
                            .sortedBy { it.dueDate }
                            .take(5)

                        binding.tvUpcomingDeadlines.text =
                            if (upcoming.isEmpty()) {
                                "No upcoming assignments"
                            } else {
                                upcoming.joinToString("\n\n") {
                                    "${it.title}\nDue: ${it.dueDate}"
                                }
                            }
                    }
                }
            }
        }
    }
}
