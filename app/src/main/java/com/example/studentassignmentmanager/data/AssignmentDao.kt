package com.example.studentassignmentmanager.data



import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AssignmentDao {

    @Insert
    suspend fun insertAssignment(assignment: AssignmentEntity)

    @Update
    suspend fun updateAssignment(assignment: AssignmentEntity)

    @Delete
    suspend fun deleteAssignment(assignment: AssignmentEntity)

    @Query("SELECT * FROM assignments ORDER BY dueDate ASC")
    fun getAllAssignments(): Flow<List<AssignmentEntity>>

    @Query("SELECT * FROM assignments WHERE assignmentId = :id")
    suspend fun getAssignmentById(id: Int): AssignmentEntity?

    @Query("SELECT * FROM assignments WHERE status = 'PENDING' ORDER BY dueDate ASC")
    fun getPendingAssignments(): Flow<List<AssignmentEntity>>

    @Query("SELECT * FROM assignments WHERE status = 'COMPLETED' ORDER BY dueDate ASC")
    fun getCompletedAssignments(): Flow<List<AssignmentEntity>>

    @Query("UPDATE assignments SET status = :status WHERE assignmentId = :id")
    suspend fun updateStatus(id: Int, status: String)

    @Query("SELECT COUNT(*) FROM assignments WHERE status = 'PENDING'")
    fun getPendingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM assignments WHERE status = 'COMPLETED'")
    fun getCompletedCount(): Flow<Int>

    @Query("SELECT * FROM assignments WHERE title LIKE '%' || :keyword || '%' ORDER BY dueDate ASC")
    fun searchAssignments(keyword: String): Flow<List<AssignmentEntity>>
}
