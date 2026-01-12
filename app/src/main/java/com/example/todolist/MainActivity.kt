package com.example.todolist

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.todolist.adapter.TaskAdapter
import com.example.todolist.viewmodel.TaskViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private val taskViewModel: TaskViewModel by viewModels()

    private lateinit var adapterHigh: TaskAdapter
    private lateinit var adapterMedium: TaskAdapter
    private lateinit var adapterLow: TaskAdapter
    private lateinit var adapterCompleted: TaskAdapter

    // Thêm Adapter và View cho tìm kiếm
    private lateinit var adapterSearch: TaskAdapter
    private lateinit var layoutMainLists: LinearLayout
    private lateinit var rvSearchResults: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Khởi tạo adapter (Tận dụng hàm createTaskAdapter cũ)
        adapterHigh = createTaskAdapter()
        adapterMedium = createTaskAdapter()
        adapterLow = createTaskAdapter()
        adapterCompleted = createTaskAdapter()
        adapterSearch = createTaskAdapter() // Adapter cho tìm kiếm

        // 2. Setup RecyclerView chính
        setupRecyclerView(R.id.rvHigh, adapterHigh)
        setupRecyclerView(R.id.rvMedium, adapterMedium)
        setupRecyclerView(R.id.rvLow, adapterLow)
        setupRecyclerView(R.id.rvCompleted, adapterCompleted)

        // Setup RecyclerView tìm kiếm
        rvSearchResults = findViewById(R.id.rvSearchResults)
        rvSearchResults.layoutManager = LinearLayoutManager(this)
        rvSearchResults.adapter = adapterSearch

        // Lấy layout chứa các list chính để tí nữa ẩn/hiện
        layoutMainLists = findViewById(R.id.layoutMainLists)

        // 3. Quan sát dữ liệu chính (Observer) - Giữ nguyên code cũ
        taskViewModel.highPriorityTasks.observe(this) { list ->
            adapterHigh.submitList(list)
            findViewById<TextView>(R.id.tvHighPriority).visibility =
                if (list.isEmpty()) View.GONE else View.VISIBLE
        }
        taskViewModel.mediumPriorityTasks.observe(this) { list ->
            adapterMedium.submitList(list)
            findViewById<TextView>(R.id.tvMediumPriority).visibility =
                if (list.isEmpty()) View.GONE else View.VISIBLE
        }
        taskViewModel.lowPriorityTasks.observe(this) { list ->
            adapterLow.submitList(list)
            findViewById<TextView>(R.id.tvLowPriority).visibility =
                if (list.isEmpty()) View.GONE else View.VISIBLE
        }
        taskViewModel.completedTasks.observe(this) { list ->
            adapterCompleted.submitList(list)
            findViewById<TextView>(R.id.tvCompleted).visibility =
                if (list.isEmpty()) View.GONE else View.VISIBLE
        }

        // --- QUAN TRỌNG: Quan sát kết quả tìm kiếm ---
        taskViewModel.searchResults.observe(this) { list ->
            adapterSearch.submitList(list)
        }

        // 4. Xử lý nút Add (FAB) - Giữ nguyên
        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            val dialog = TaskDialogFragment.newInstance(null)
            dialog.show(supportFragmentManager, "TaskDialog")
        }

        // 5. Xử lý ô Tìm kiếm
        val etSearch = findViewById<EditText>(R.id.etSearch)
        etSearch.addTextChangedListener { text ->
            val query = text.toString().trim()

            if (query.isNotEmpty()) {
                // ĐANG TÌM KIẾM: Ẩn list chính, hiện list search
                layoutMainLists.visibility = View.GONE
                rvSearchResults.visibility = View.VISIBLE

                // Gửi từ khóa cho ViewModel tìm
                taskViewModel.search(query)
            } else {
                // KHÔNG TÌM: Hiện list chính, ẩn list search
                layoutMainLists.visibility = View.VISIBLE
                rvSearchResults.visibility = View.GONE
            }
        }
    }

    private fun createTaskAdapter(): TaskAdapter {
        return TaskAdapter(
            onTaskClick = { task ->
                // Xử lý khi click vào item -> MỞ FRAGMENT SỬA
                // Truyền task cần sửa vào
                val dialog = TaskDialogFragment.newInstance(task)
                dialog.show(supportFragmentManager, "TaskDialog")
            },
            onDeleteClick = { task -> taskViewModel.delete(task) },
            onCheckClick = { task, isChecked ->
                val updatedTask = task.copy(isCompleted = isChecked)
                taskViewModel.update(updatedTask)
            }
        )
    }

    private fun setupRecyclerView(id: Int, adapter: TaskAdapter) {
        val rv = findViewById<RecyclerView>(id)
        rv.adapter = adapter
        rv.layoutManager = LinearLayoutManager(this)
        rv.isNestedScrollingEnabled = false
    }
}