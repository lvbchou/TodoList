package com.example.todolist.data
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "tasks")
data class Task (
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,       // Tên công việc
    val description: String, // Ghi chú
    val date: String,        // Thời gian
    val priority: Int,       // 1: Cao, 2: Trung bình, 3: Thấp
    var isCompleted: Boolean = false
) : Serializable