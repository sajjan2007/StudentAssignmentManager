package com.example.studentassignmentmanager.data


class AssignmentRepository(
    private val assignmentDao: AssignmentDao,
    private val subjectDao: SubjectDao
) {

    val allAssignments = assignmentDao.getAllAssignments()

    val pendingAssignments = assignmentDao.getPendingAssignments()

    val completedAssignments = assignmentDao.getCompletedAssignments()

    val pendingCount = assignmentDao.getPendingCount()

    val completedCount = assignmentDao.getCompletedCount()

    val allSubjects = subjectDao.getAllSubjects()

    suspend fun insertAssignment(assignment: AssignmentEntity) {
        assignmentDao.insertAssignment(assignment)
    }

    suspend fun updateAssignment(assignment: AssignmentEntity) {
        assignmentDao.updateAssignment(assignment)
    }

    suspend fun deleteAssignment(assignment: AssignmentEntity) {
        assignmentDao.deleteAssignment(assignment)
    }

    suspend fun getAssignmentById(id: Int): AssignmentEntity? {
        return assignmentDao.getAssignmentById(id)
    }

    suspend fun updateStatus(id: Int, status: String) {
        assignmentDao.updateStatus(id, status)
    }

    fun searchAssignments(keyword: String) =
        assignmentDao.searchAssignments(keyword)

    suspend fun getSubjectById(id: Int): SubjectEntity? {
        return subjectDao.getSubjectById(id)
    }

    suspend fun initializeSubjects() {
        if (subjectDao.getSubjectCount() == 0) {
            subjectDao.insertSubjects(
                listOf(
                    SubjectEntity(
                        subjectName = "Android Programming",
                        semester = "2026-2"
                    ),
                    SubjectEntity(
                        subjectName = "Database",
                        semester = "2026-2"
                    ),
                    SubjectEntity(
                        subjectName = "Korean Language",
                        semester = "2026-2"
                    )
                )
            )
        }
    }
}
