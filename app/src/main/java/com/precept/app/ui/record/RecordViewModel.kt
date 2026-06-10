package com.precept.app.ui.record

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.precept.app.data.model.EventType
import com.precept.app.data.model.RecordEntity
import com.precept.app.data.repository.RecordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class MergedRecord(
    val eventType: EventType,
    val customName: String?,
    val count: Int,
    val latestTimestamp: Long,
    val date: String,
    val notes: List<String>,
    val ids: List<Long>
) {
    val displayName: String
        get() {
            val baseName = customName ?: eventType.displayName
            return if (count > 1) "$baseName ×$count" else baseName
        }
}

@HiltViewModel
class RecordViewModel @Inject constructor(
    private val recordRepository: RecordRepository
) : ViewModel() {

    data class RecordUiState(
        val selectedDate: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
        val records: List<MergedRecord> = emptyList(),
        val recordedDates: Set<String> = emptySet(),
        val recordsByDate: Map<String, List<RecordEntity>> = emptyMap(),
        val currentMonth: YearMonth = YearMonth.now(),
        val showAddSheet: Boolean = false,
        val editingRecord: RecordEntity? = null,
        val showDetailSheet: Boolean = false,
        val detailRecord: MergedRecord? = null
    )

    private val _uiState = MutableStateFlow(RecordUiState())
    val uiState: StateFlow<RecordUiState> = _uiState.asStateFlow()
    private var recordsCollectionJob: Job? = null

    init {
        loadRecords()
    }

    fun loadRecords() {
        recordsCollectionJob?.cancel()
        recordsCollectionJob = viewModelScope.launch {
            val month = _uiState.value.currentMonth
            val startDate = month.atDay(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
            val endDate = month.atEndOfMonth().format(DateTimeFormatter.ISO_LOCAL_DATE)

            recordRepository.getRecordsByDateRange(startDate, endDate).collect { rangeRecords ->
                val byDate = rangeRecords.groupBy { it.date }
                val selectedDate = _uiState.value.selectedDate
                val dayRecords = byDate[selectedDate] ?: emptyList()
                val recorded = byDate.keys

                _uiState.update {
                    it.copy(
                        records = mergeRecords(dayRecords),
                        recordedDates = recorded,
                        recordsByDate = byDate
                    )
                }
            }
        }
    }

    private fun mergeRecords(records: List<RecordEntity>): List<MergedRecord> {
        return records.groupBy { it.eventType }
            .map { (typeStr, group) ->
                val eventType = EventType.fromName(typeStr)
                val customName = EventType.getCustomName(typeStr)
                val sorted = group.sortedByDescending { it.timestamp }
                MergedRecord(
                    eventType = eventType,
                    customName = customName,
                    count = sorted.size,
                    latestTimestamp = sorted.first().timestamp,
                    date = sorted.first().date,
                    notes = sorted.mapNotNull { it.note.takeIf { n -> n.isNotBlank() } },
                    ids = sorted.map { it.id }
                )
            }
            .sortedByDescending { it.latestTimestamp }
    }

    fun selectDate(date: String) {
        _uiState.update { it.copy(selectedDate = date) }
        val byDate = _uiState.value.recordsByDate
        val dayRecords = byDate[date] ?: emptyList()
        _uiState.update { it.copy(records = mergeRecords(dayRecords)) }
    }

    fun changeMonth(yearMonth: YearMonth) {
        _uiState.update { it.copy(currentMonth = yearMonth) }
        loadRecords()
    }

    fun showAddSheet() {
        _uiState.update { it.copy(showAddSheet = true, editingRecord = null) }
    }

    fun showEditSheet(record: MergedRecord) {
        val byDate = _uiState.value.recordsByDate
        val dayRecords = byDate[record.date] ?: emptyList()
        val matchingRecord = dayRecords.find {
            it.eventType == EventType.toStorageString(record.eventType, record.customName) && it.id in record.ids
        }
        _uiState.update { it.copy(showAddSheet = true, editingRecord = matchingRecord) }
    }

    fun hideAddSheet() {
        _uiState.update { it.copy(showAddSheet = false, editingRecord = null) }
    }

    fun showRecordDetail(record: MergedRecord) {
        _uiState.update { it.copy(showDetailSheet = true, detailRecord = record) }
    }

    fun hideRecordDetail() {
        _uiState.update { it.copy(showDetailSheet = false, detailRecord = null) }
    }

    fun incrementRecordCount(merged: MergedRecord) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val record = RecordEntity(
                eventType = EventType.toStorageString(merged.eventType, merged.customName),
                timestamp = now,
                date = merged.date,
                note = "",
                createdAt = now,
                updatedAt = now
            )
            recordRepository.insert(record)
            loadRecords()
        }
    }

    fun decrementRecordCount(merged: MergedRecord) {
        viewModelScope.launch {
            val allRecords = _uiState.value.recordsByDate[merged.date] ?: emptyList()
            val typeStr = EventType.toStorageString(merged.eventType, merged.customName)
            val sameTypeRecords = allRecords.filter { it.eventType == typeStr && it.id in merged.ids }
            if (sameTypeRecords.isNotEmpty()) {
                val toDelete = sameTypeRecords.sortedByDescending { it.timestamp }.first()
                recordRepository.delete(toDelete)
                loadRecords()
            }
        }
    }

    fun updateRecordTimestamp(record: RecordEntity, newTimestamp: Long) {
        viewModelScope.launch {
            val updated = record.copy(
                timestamp = newTimestamp,
                date = java.time.Instant.ofEpochMilli(newTimestamp)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                    .format(DateTimeFormatter.ISO_LOCAL_DATE),
                updatedAt = System.currentTimeMillis()
            )
            recordRepository.update(updated)
            loadRecords()
        }
    }

    fun saveQuickSuccess() {
        viewModelScope.launch {
            val selectedDate = _uiState.value.selectedDate
            val now = System.currentTimeMillis()
            val record = RecordEntity(
                eventType = EventType.SUCCESS.name,
                timestamp = now,
                date = selectedDate,
                note = "",
                createdAt = now,
                updatedAt = now
            )
            recordRepository.insert(record)
            loadRecords()
        }
    }

    fun saveRecord(eventType: EventType, customName: String?, note: String, timestamp: Long) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val selectedDate = _uiState.value.selectedDate

            val record = RecordEntity(
                eventType = EventType.toStorageString(eventType, customName),
                timestamp = timestamp,
                date = selectedDate,
                note = note,
                createdAt = now,
                updatedAt = now
            )
            recordRepository.insert(record)
            hideAddSheet()
            loadRecords()
        }
    }

    fun deleteRecord(record: MergedRecord) {
        viewModelScope.launch {
            val allRecords = _uiState.value.recordsByDate[record.date] ?: emptyList()
            val toDelete = allRecords.filter { it.id in record.ids }
            toDelete.forEach { recordRepository.delete(it) }
            loadRecords()
        }
    }

    fun updateRecord(record: RecordEntity, eventType: EventType, customName: String?, note: String, timestamp: Long) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updated = record.copy(
                eventType = EventType.toStorageString(eventType, customName),
                timestamp = timestamp,
                note = note,
                updatedAt = now
            )
            recordRepository.update(updated)
            hideAddSheet()
            loadRecords()
        }
    }
}