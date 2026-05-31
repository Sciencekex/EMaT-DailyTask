package com.example.emat_dailytask.data.model

data class QuestionItem(
    val id: String,
    val year: Int,
    val section: String,
    val qnum: Int,
    val page_start: Int,
    val page_end: Int,
    val pages: List<Int>
)
