package com.example.emat_dailytask.data

import android.content.Context
import com.example.emat_dailytask.data.model.QuestionItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.IOException

object QuestionDataProvider {

    private var questionList: List<QuestionItem> = emptyList()
    private var initialized = false

    private val _years = MutableStateFlow<List<Int>>(emptyList())
    val years: StateFlow<List<Int>> = _years.asStateFlow()

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        try {
            val json = context.assets.open("question_map.json").bufferedReader().use { it.readText() }
            val type = object : TypeToken<List<QuestionItem>>() {}.type
            questionList = Gson().fromJson(json, type)
            _years.value = questionList.map { it.year }.distinct().sorted()
        } catch (e: IOException) {
            questionList = emptyList()
            _years.value = emptyList()
        }
    }

    fun getYears(): List<Int> {
        return questionList.map { it.year }.distinct().sorted()
    }

    fun getCategories(year: Int): List<String> {
        return questionList.filter { it.year == year }.map { it.section }.distinct()
    }

    fun getQuestionNumbers(year: Int, category: String): List<Int> {
        return questionList
            .filter { it.year == year && it.section == category }
            .map { it.qnum }
            .filter { it > 0 }
            .distinct()
            .sorted()
    }

    fun getCategoryMatrix(): Map<String, Map<Int, List<Int>>> {
        val categories = listOf("微分積分", "線形代数", "確率・統計")
        val years = getYears()
        val result = mutableMapOf<String, Map<Int, List<Int>>>()
        for (cat in categories) {
            val yearMap = mutableMapOf<Int, List<Int>>()
            for (year in years) {
                val qNums = getQuestionNumbers(year, cat)
                if (qNums.isNotEmpty()) {
                    yearMap[year] = qNums
                }
            }
            result[cat] = yearMap
        }
        return result
    }
}
