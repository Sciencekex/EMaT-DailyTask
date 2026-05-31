package com.example.emat_dailytask.ui.screen.checkin

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.emat_dailytask.data.QuestionDataProvider
import com.example.emat_dailytask.data.model.TaskRecord
import com.example.emat_dailytask.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

class CheckInViewModel(
    application: Application,
    private val taskRepository: TaskRepository
) : AndroidViewModel(application) {

    private val _selectedYear = MutableStateFlow(2025)
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    private val _selectedCategory = MutableStateFlow("")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedQuestionNumber = MutableStateFlow<Int?>(null)
    val selectedQuestionNumber: StateFlow<Int?> = _selectedQuestionNumber.asStateFlow()

    private val _todayCount = MutableStateFlow(0)
    val todayCount: StateFlow<Int> = _todayCount.asStateFlow()

    val availableYears: StateFlow<List<Int>> = QuestionDataProvider.years
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableCategories: StateFlow<List<String>> = _selectedYear
        .combine(QuestionDataProvider.years) { year, _ ->
            QuestionDataProvider.getCategories(year)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableQuestions: StateFlow<List<Int>> = combine(
        _selectedYear,
        _selectedCategory
    ) { year, category ->
        if (category.isNotEmpty()) {
            QuestionDataProvider.getQuestionNumbers(year, category)
        } else {
            emptyList()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _submitSuccess = MutableStateFlow(false)
    val submitSuccess: StateFlow<Boolean> = _submitSuccess.asStateFlow()

    init {
        val initialCategories = QuestionDataProvider.getCategories(_selectedYear.value)
        _selectedCategory.value = initialCategories.firstOrNull() ?: ""
        viewModelScope.launch {
            refreshTodayCount()
        }
    }

    fun onYearSelected(year: Int) {
        _selectedYear.value = year
        val categories = QuestionDataProvider.getCategories(year)
        _selectedCategory.value = categories.firstOrNull() ?: ""
        _selectedQuestionNumber.value = null
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
        _selectedQuestionNumber.value = null
    }

    fun onQuestionSelected(qNum: Int) {
        _selectedQuestionNumber.value = qNum
    }

    fun submitRecord() {
        val qNum = _selectedQuestionNumber.value ?: return
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val todayStart = calendar.timeInMillis

        val record = TaskRecord(
            date = todayStart,
            year = _selectedYear.value,
            category = _selectedCategory.value,
            questionNumber = qNum
        )
        viewModelScope.launch {
            taskRepository.insert(record)
            refreshTodayCount()
            _submitSuccess.value = true
        }
    }

    fun resetSubmitSuccess() {
        _submitSuccess.value = false
    }

    private suspend fun refreshTodayCount() {
        _todayCount.value = taskRepository.getTodayCount()
    }
}
