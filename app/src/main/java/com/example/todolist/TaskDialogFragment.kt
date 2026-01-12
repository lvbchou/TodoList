package com.example.todolist

import android.app.DatePickerDialog
import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.*
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.example.todolist.data.Task
import com.example.todolist.viewmodel.TaskViewModel
import com.google.android.material.textfield.TextInputEditText
import java.util.Calendar

class TaskDialogFragment : DialogFragment() {
    private val taskViewModel: TaskViewModel by activityViewModels()
    private var taskToEdit: Task? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            taskToEdit = it.getSerializable("task_arg") as? Task
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_add_task, container, false)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        return dialog
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etTitle = view.findViewById<TextInputEditText>(R.id.etTitle)
        val etDate = view.findViewById<TextInputEditText>(R.id.etDate)
        val rgPriority = view.findViewById<RadioGroup>(R.id.rgPriority)
        val btnSave = view.findViewById<Button>(R.id.btnSave)
        val btnCancel = view.findViewById<Button>(R.id.btnCancel)
        val tvHeader = view.findViewById<TextView>(R.id.tvHeader)

        // --- CẤU HÌNH QUAN TRỌNG CHO Ô NGÀY ---
        // 1. Tắt khả năng focus (để không hiện bàn phím)
        etDate.isFocusable = false
        // 2. Đảm bảo vẫn nhận sự kiện click
        etDate.isClickable = true
        // 3. Tắt con trỏ nhấp nháy
        etDate.isCursorVisible = false
        // 4. (Tuỳ chọn) Đặt keyListener null để chắc chắn không nhận phím cứng
        etDate.keyListener = null

        // --- CHECK MODE: THÊM HAY SỬA? ---
        if (taskToEdit != null) {
            etTitle.setText(taskToEdit!!.title)
            etDate.setText(taskToEdit!!.date)
            tvHeader?.text = "Edit your task"
            when (taskToEdit!!.priority) {
                1 -> rgPriority.check(R.id.rbHigh)
                2 -> rgPriority.check(R.id.rbMedium)
                else -> rgPriority.check(R.id.rbLow)
            }
        } else {
            btnSave.text = "SAVE"
            tvHeader?.text = "Add a task"

            // Mặc định điền ngày hôm nay vào ô Date cho tiện (Optional)
            val calendar = Calendar.getInstance()
            val today = "${calendar.get(Calendar.DAY_OF_MONTH)}/${calendar.get(Calendar.MONTH) + 1}/${calendar.get(Calendar.YEAR)}"
            etDate.setText(today)
        }

        // Logic DatePicker
        etDate.setOnClickListener {
            // Lấy ngày hiện tại (hoặc ngày đang có trong ô) để mở lịch đúng chỗ đó
            val calendar = Calendar.getInstance()

            // Nếu muốn mở lịch đúng ngày đang hiển thị trong ô (trường hợp Edit)
            // Bạn có thể parse string trong etDate.text để set cho calendar,
            // nhưng để đơn giản thì cứ mở ngày hiện tại cũng được.

            DatePickerDialog(requireContext(), { _, year, month, day ->
                // Format lại tháng (tháng trong Calendar chạy từ 0-11 nên phải +1)
                val selectedDate = "$day/${month + 1}/$year"
                etDate.setText(selectedDate)
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnCancel.setOnClickListener { dismiss() }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val date = etDate.text.toString().trim()

            val priority = when (rgPriority.checkedRadioButtonId) {
                R.id.rbHigh -> 1
                R.id.rbMedium -> 2
                else -> 3
            }

            // Kiểm tra cả Title và Date
            if (title.isNotEmpty() && date.isNotEmpty()) {
                if (taskToEdit != null) {
                    val updatedTask = taskToEdit!!.copy(
                        title = title, date = date, priority = priority
                    )
                    taskViewModel.update(updatedTask)
                    Toast.makeText(context, "Your task is updated", Toast.LENGTH_SHORT).show()
                } else {
                    val newTask = Task(title = title, description = "", date = date, priority = priority)
                    taskViewModel.insert(newTask)
                    Toast.makeText(context, "Your task is added", Toast.LENGTH_SHORT).show()
                }
                dismiss()
            } else {
                Toast.makeText(context, "Please enter title and select date", Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        fun newInstance(task: Task?): TaskDialogFragment {
            val fragment = TaskDialogFragment()
            val args = Bundle()
            if (task != null) {
                args.putSerializable("task_arg", task)
            }
            fragment.arguments = args
            return fragment
        }
    }
}