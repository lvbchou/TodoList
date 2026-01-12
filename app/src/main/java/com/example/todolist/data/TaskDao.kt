package com.example.todolist.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow

//lưu các lệnh sql
@Dao
interface TaskDao {
    // 1. Lấy danh sách task chưa hoàn thành theo mức độ ưu tiên cụ thể
    // Truyền số vào: 1 (Cao), 2 (Vừa), 3 (Thấp)
    @Query("SELECT * FROM tasks WHERE isCompleted = 0 AND priority = :priorityLevel ORDER BY date ASC")
    fun getTasksByPriority(priorityLevel: Int): Flow<List<Task>>

    // 2. Lấy riêng danh sách đã hoàn thành (Mục thứ 4)
    @Query("SELECT * FROM tasks WHERE isCompleted = 1 ORDER BY date DESC")
    fun getCompletedTasks(): Flow<List<Task>>

    // 3. Tìm kiếm (Cái này thì tìm chung trong tất cả)
    @Query("SELECT * FROM tasks WHERE title LIKE '%' || :searchQuery || '%' ORDER BY isCompleted ASC, priority ASC, date ASC")
    fun searchTasks(searchQuery: String): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)
}