package com.example.todolist.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.todolist.data.AppDatabase
import com.example.todolist.data.Task
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).taskDao()

    // 4 list chính
    val highPriorityTasks = dao.getTasksByPriority(1).asLiveData()
    val mediumPriorityTasks = dao.getTasksByPriority(2).asLiveData()
    val lowPriorityTasks = dao.getTasksByPriority(3).asLiveData()
    val completedTasks = dao.getCompletedTasks().asLiveData()

    // --- PHẦN TÌM KIẾM ---
    // 1. Biến lưu từ khóa đang gõ (Mutable)
    private val _searchQuery = MutableLiveData<String>()

    // 2. Kết quả tìm kiếm (Tự động chạy lại query khi _searchQuery thay đổi)
    val searchResults: LiveData<List<Task>> = _searchQuery.switchMap { query ->
        dao.searchTasks(query).asLiveData()
    }

    // 3. Hàm MainActivity gọi để set từ khóa
    fun search(query: String) {
        _searchQuery.value = query
    }

    // Các hàm CRUD giữ nguyên
    fun insert(task: Task) = viewModelScope.launch { dao.insertTask(task) }
    fun update(task: Task) = viewModelScope.launch { dao.updateTask(task) }
    fun delete(task: Task) = viewModelScope.launch { dao.deleteTask(task) }
}