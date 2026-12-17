
package com.example.studentassignmentmanager

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.studentassignmentmanager.data.AppDatabase
import com.example.studentassignmentmanager.data.AssignmentRepository
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    lateinit var repository: AssignmentRepository
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(applicationContext)

        repository = AssignmentRepository(
            database.assignmentDao(),
            database.subjectDao()
        )

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        lifecycleScope.launch {
            repository.initializeSubjects()
        }
    }
}
