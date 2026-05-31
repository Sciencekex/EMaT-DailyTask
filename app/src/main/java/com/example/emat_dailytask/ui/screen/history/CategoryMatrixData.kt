package com.example.emat_dailytask.ui.screen.history

data class CellData(
    val qNum: Int,
    val isChecked: Boolean
)

data class YearRowData(
    val year: Int,
    val cells: List<CellData>
)

data class CategoryMatrixData(
    val category: String,
    val totalCount: Int,
    val completedCount: Int,
    val yearRows: List<YearRowData>
)
