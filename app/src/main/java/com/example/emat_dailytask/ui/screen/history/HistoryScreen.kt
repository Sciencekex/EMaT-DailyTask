package com.example.emat_dailytask.ui.screen.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val COLOR_DIFF_INTEGRAL = Color(0xFFE65100)
private val COLOR_LINEAR_ALGEBRA = Color(0xFF1565C0)
private val COLOR_PROB_STATS = Color(0xFF2E7D32)
private val COLOR_CELL_BORDER = Color(0xFF546E7A)
private val COLOR_SURFACE_VARIANT = Color(0xFF263238)

fun categoryColor(category: String): Color = when (category) {
    "微分積分" -> COLOR_DIFF_INTEGRAL
    "線形代数" -> COLOR_LINEAR_ALGEBRA
    "確率・統計" -> COLOR_PROB_STATS
    else -> COLOR_DIFF_INTEGRAL
}

fun categoryHeaderBg(category: String): Color = when (category) {
    "微分積分" -> Color(0xFFBF360C)
    "線形代数" -> Color(0xFF0D47A1)
    "確率・統計" -> Color(0xFF1B5E20)
    else -> Color(0xFFBF360C)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel
) {
    val matrices by viewModel.categoryMatrices.collectAsState()
    val dialogState by viewModel.dialogState.collectAsState()

    dialogState?.let { state ->
        when (state) {
            is DialogState.ConfirmDelete -> {
                AlertDialog(
                    onDismissRequest = { viewModel.dismissDialog() },
                    title = { Text("确认取消打卡") },
                    text = {
                        Text("是否取消 ${state.year}年 ${state.category} Q${state.qNum} 的打卡记录？")
                    },
                    confirmButton = {
                        TextButton(onClick = { viewModel.confirmDelete(state.year, state.category, state.qNum) }) {
                            Text("确认取消")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.dismissDialog() }) {
                            Text("返回")
                        }
                    }
                )
            }
            is DialogState.ConfirmAdd -> {
                AlertDialog(
                    onDismissRequest = { viewModel.dismissDialog() },
                    title = { Text("确认补卡") },
                    text = {
                        Text("是否为 ${state.year}年 ${state.category} Q${state.qNum} 补打卡记录？")
                    },
                    confirmButton = {
                        TextButton(onClick = { viewModel.confirmAdd(state.year, state.category, state.qNum) }) {
                            Text("确认补卡")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.dismissDialog() }) {
                            Text("返回")
                        }
                    }
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("通关绿墙") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        if (matrices.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "暂无题目数据",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(matrices, key = { it.category }) { matrix ->
                    CategorySection(matrix = matrix, onCellClick = { year, category, qNum, checked ->
                        viewModel.onCellClicked(year, category, qNum, checked)
                    })
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun CategorySection(
    matrix: CategoryMatrixData,
    onCellClick: (Int, String, Int, Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(COLOR_SURFACE_VARIANT)
    ) {
        CategoryHeader(matrix = matrix)

        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            matrix.yearRows.forEach { yearRow ->
                YearRow(
                    year = yearRow.year,
                    cells = yearRow.cells,
                    category = matrix.category,
                    onCellClick = onCellClick
                )
            }
        }
    }
}

@Composable
private fun CategoryHeader(matrix: CategoryMatrixData) {
    val bgColor = categoryHeaderBg(matrix.category)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = matrix.category,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${matrix.totalCount}问",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "已完成 ${matrix.completedCount}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun YearRow(
    year: Int,
    cells: List<CellData>,
    category: String,
    onCellClick: (Int, String, Int, Boolean) -> Unit
) {
    val rowScrollState = rememberScrollState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${year}",
            modifier = Modifier.width(42.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = categoryColor(category).copy(alpha = 0.7f),
            textAlign = TextAlign.End
        )

        Spacer(modifier = Modifier.width(4.dp))

        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rowScrollState),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            cells.forEach { cell ->
                CellSquare(
                    cell = cell,
                    categoryColor = categoryColor(category),
                    onClick = { onCellClick(year, category, cell.qNum, cell.isChecked) }
                )
            }
        }
    }
}

@Composable
private fun CellSquare(
    cell: CellData,
    categoryColor: Color,
    onClick: () -> Unit
) {
    val bgColor = if (cell.isChecked) categoryColor else Color.Transparent
    val borderColor = if (cell.isChecked) categoryColor else COLOR_CELL_BORDER

    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(4.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${cell.qNum}",
            fontSize = 10.sp,
            fontWeight = if (cell.isChecked) FontWeight.Bold else FontWeight.Normal,
            color = if (cell.isChecked) Color.White else COLOR_CELL_BORDER,
            textAlign = TextAlign.Center
        )
    }
}
