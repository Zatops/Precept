package com.precept.app.ui.record

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.precept.app.data.model.EventType
import com.precept.app.ui.components.EventIcon
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordScreen(
    viewModel: RecordViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showTipsDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FloatingActionButton(
                    onClick = { viewModel.saveQuickSuccess() },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = CircleShape,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "快速打卡",
                        modifier = Modifier.size(20.dp)
                    )
                }
                FloatingActionButton(
                    onClick = { viewModel.showAddSheet() },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "添加记录")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            CalendarView(
                yearMonth = uiState.currentMonth,
                selectedDate = uiState.selectedDate,
                recordedDates = uiState.recordedDates,
                recordsByDate = uiState.recordsByDate,
                onDateClick = { viewModel.selectDate(it) },
                onMonthChange = { viewModel.changeMonth(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )

            if (uiState.records.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "这一天没有记录",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.records, key = { "${it.ids.joinToString()}_${it.date}" }) { merged ->
                        val dismissState = rememberSwipeToDismissBoxState()

                        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
                            LaunchedEffect(merged.eventType.name) {
                                viewModel.deleteRecord(merged)
                            }
                        }

                        SwipeToDismissBox(
                            state = dismissState,
                            backgroundContent = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(MaterialTheme.shapes.medium)
                                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f))
                                        .padding(horizontal = 20.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "删除",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            },
                            enableDismissFromStartToEnd = false
                        ) {
                            MergedRecordItem(
                                merged = merged,
                                onIconClick = { viewModel.incrementRecordCount(merged) },
                                onClick = { viewModel.showRecordDetail(merged) }
                            )
                        }
                    }

                    // 底部使用提示
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = "使用提示",
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { showTipsDialog = true },
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "使用说明",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.clickable { showTipsDialog = true }
                            )
                        }
                    }
                }
            }
        }
    }

    // 添加/编辑记录弹窗
    if (uiState.showAddSheet) {
        AddEditRecordSheet(
            editingRecord = uiState.editingRecord,
            onDismiss = { viewModel.hideAddSheet() },
            onSave = { type, customName, note, ts ->
                if (uiState.editingRecord != null) {
                    viewModel.updateRecord(uiState.editingRecord!!, type, customName, note, ts)
                } else {
                    viewModel.saveRecord(type, customName, note, ts)
                }
            },
            onDelete = uiState.editingRecord?.let { record ->
                {
                    viewModel.deleteRecord(
                        MergedRecord(
                            eventType = EventType.fromName(record.eventType),
                            customName = EventType.getCustomName(record.eventType),
                            count = 1,
                            latestTimestamp = record.timestamp,
                            date = record.date,
                            notes = listOfNotNull(record.note.takeIf { it.isNotBlank() }),
                            ids = listOf(record.id)
                        )
                    )
                }
            }
        )
    }

    // 记录详情弹窗
    if (uiState.showDetailSheet && uiState.detailRecord != null) {
        RecordDetailSheet(
            merged = uiState.detailRecord!!,
            onDismiss = { viewModel.hideRecordDetail() },
            onIncrement = { viewModel.incrementRecordCount(uiState.detailRecord!!) },
            onDecrement = { viewModel.decrementRecordCount(uiState.detailRecord!!) },
            onDelete = {
                viewModel.deleteRecord(uiState.detailRecord!!)
                viewModel.hideRecordDetail()
            },
            onEdit = {
                viewModel.hideRecordDetail()
                viewModel.showEditSheet(uiState.detailRecord!!)
            }
        )
    }

    // 使用提示弹窗
    if (showTipsDialog) {
        AlertDialog(
            onDismissRequest = { showTipsDialog = false },
            title = { Text("记录页使用说明", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TipItem("1. 点击日历中的日期查看/添加当天记录")
                    TipItem("2. 点击记录左侧图标可增加同类型记录次数")
                    TipItem("3. 点击记录卡片查看详情、编辑备注、调整次数")
                    TipItem("4. 左滑记录可删除")
                    TipItem("5. 使用 \"+\" 按钮添加新记录")
                    TipItem("6. 使用 \"✓\" 按钮快速记录禁欲成功")
                }
            },
            confirmButton = {
                TextButton(onClick = { showTipsDialog = false }) {
                    Text("知道了")
                }
            }
        )
    }
}

@Composable
private fun TipItem(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        lineHeight = 20.sp
    )
}

@Composable
private fun MergedRecordItem(
    merged: MergedRecord,
    onIconClick: () -> Unit,
    onClick: () -> Unit
) {
    val time = Instant.ofEpochMilli(merged.latestTimestamp)
        .atZone(ZoneId.systemDefault())
        .toLocalTime()
        .format(DateTimeFormatter.ofPattern("HH:mm"))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onIconClick() }
            ) {
                EventIcon(eventType = merged.eventType, size = 36.dp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onClick() }
            ) {
                Text(
                    text = merged.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (merged.notes.isNotEmpty()) {
                    Text(
                        text = merged.notes.first(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            Text(
                text = time,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
