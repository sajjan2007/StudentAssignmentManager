package com.example.studentassignmentmanager.data



import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "assignments",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["subjectId"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["subjectId"])]
)
data class AssignmentEntity(
    @PrimaryKey(autoGenerate = true)
    val assignmentId: Int = 0,
    val subjectId: Int,
    val title: String,
    val description: String? = null,
    val dueDate: String,
    val status: String = "PENDING"
)
