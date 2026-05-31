package com.example.emat_dailytask.ui.screen.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.emat_dailytask.data.QuestionDataProvider
import com.example.emat_dailytask.data.model.TaskRecord
import com.example.emat_dailytask.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

class HistoryViewModel(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val allRecords: StateFlow<List<TaskRecord>> = taskRepository.getAllRecordsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val categoryMatrix = QuestionDataProvider.getCategoryMatrix()

    val categoryMatrices: StateFlow<List<CategoryMatrixData>> = allRecords
        .map { records ->
            buildMatrices(records)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _dialogState = MutableStateFlow<DialogState?>(null)
    val dialogState: StateFlow<DialogState?> = _dialogState.asStateFlow()

    private fun buildMatrices(records: List<TaskRecord>): List<CategoryMatrixData> {
        val checkedSet = records.map { Triple(it.year, it.category, it.questionNumber) }.toSet()

        return categoryMatrix.map { (category, yearMap) ->
            val yearRows = yearMap.entries
                .sortedByDescending { it.key }
                .map { (year, qNums) ->
                    val cells = qNums.map { qNum ->
                        CellData(
                            qNum = qNum,
                            isChecked = Triple(year, category, qNum) in checkedSet
                        )
                    }
                    YearRowData(year = year, cells = cells)
                }
            val totalCount = yearRows.sumOf { it.cells.size }
            val completedCount = yearRows.sumOf { row -> row.cells.count { it.isChecked } }

            CategoryMatrixData(
                category = category,
                totalCount = totalCount,
                completedCount = completedCount,
                yearRows = yearRows
            )
        }
    }

    fun onCellClicked(year: Int, category: String, qNum: Int, isChecked: Boolean) {
        if (isChecked) {
            _dialogState.value = DialogState.ConfirmDelete(year, category, qNum)
        } else {
            _dialogState.value = DialogState.ConfirmAdd(year, category, qNum)
        }
    }

    fun dismissDialog() {
        _dialogState.value = null
    }

    fun confirmDelete(year: Int, category: String, qNum: Int) {
        viewModelScope.launch {
            val record = taskRepository.findOneByYearCategoryQuestion(year, category, qNum)
            record?.let { taskRepository.delete(it) }
            _dialogState.value = null
        }
    }

    fun confirmAdd(year: Int, category: String, qNum: Int) {
        viewModelScope.launch {
            val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)

            val record = TaskRecord(
                date = calendar.timeInMillis,
                year = year,
                category = category,
                questionNumber = qNum
            )
            taskRepository.insert(record)
            _dialogState.value = null
        }
    }
}

sealed class DialogState {
    data class ConfirmDelete(val year: Int, val category: String, val qNum: Int) : DialogState()
    data class ConfirmAdd(val year: Int, val category: String, val qNum: Int) : DialogState()
}
