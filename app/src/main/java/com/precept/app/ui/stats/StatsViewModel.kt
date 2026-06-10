package com.precept.app.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.precept.app.data.model.EventType
import com.precept.app.data.model.RecordEntity
import com.precept.app.data.repository.RecordRepository
import com.precept.app.domain.usecase.CalculateDisciplineScoreUseCase
import com.precept.app.domain.usecase.CalculateStreakUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val calculateStreakUseCase: CalculateStreakUseCase,
    private val calculateDisciplineScoreUseCase: CalculateDisciplineScoreUseCase,
    private val recordRepository: RecordRepository
) : ViewModel() {

    data class ChartPoint(
        val label: String,
        val count: Int,
        val dateStr: String,
        val details: Map<String, Int>
    )

    data class StatsUiState(
        val selectedTab: Int = 0,
        val chartType: Int = 0,
        val chartData: List<ChartPoint> = emptyList(),
        val selectedEventTypes: Set<String> = EventType.entries.map { it.name }.toSet(),
        val totalRecords: Int = 0,
        val currentStreak: Int = 0,
        val longestStreak: Int = 0,
        val disciplineScore: Int = 0,
        val periodLabel: String = "本周",
        val selectedChartPoint: ChartPoint? = null
    )

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()
    private var recordsCollectionJob: Job? = null
    private var latestRecords: List<RecordEntity> = emptyList()

    init {
        recordsCollectionJob = viewModelScope.launch {
            recordRepository.getAllRecords().collect { records ->
                latestRecords = records
                recalculate()
            }
        }
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index, selectedChartPoint = null) }
        recalculate()
    }

    fun toggleEventType(typeName: String) {
        val current = _uiState.value.selectedEventTypes.toMutableSet()
        if (typeName in current) {
            if (current.size > 1) current.remove(typeName)
        } else {
            current.add(typeName)
        }
        _uiState.update { it.copy(selectedEventTypes = current, selectedChartPoint = null) }
        recalculate()
    }

    fun cycleChartType() {
        val next = (_uiState.value.chartType + 1) % 2
        _uiState.update { it.copy(chartType = next, selectedChartPoint = null) }
    }

    fun selectChartPoint(point: ChartPoint?) {
        _uiState.update { it.copy(selectedChartPoint = point) }
    }

    private fun recalculate() {
        val allRecords = latestRecords
        val today = LocalDate.now()
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        val state = _uiState.value

        val (startDate, endDate, label) = when (state.selectedTab) {
            0 -> Triple(today.minusDays(6), today, "本周")
            1 -> Triple(today.withDayOfMonth(1), today, "本月")
            else -> Triple(today.withDayOfYear(1), today, "本年")
        }

        val startStr = startDate.format(formatter)
        val endStr = endDate.format(formatter)

        val rangeRecords = allRecords.filter { it.date in startStr..endStr }
        val filteredRecords = rangeRecords.filter { it.eventType in state.selectedEventTypes }

        val chartData = buildChartData(today, formatter, state.selectedTab, filteredRecords)

        viewModelScope.launch {
            val streak = with(Dispatchers.Default) { calculateStreakUseCase() }
            val score = with(Dispatchers.Default) { calculateDisciplineScoreUseCase() }

            _uiState.update {
                it.copy(
                    chartData = chartData,
                    totalRecords = filteredRecords.size,
                    currentStreak = streak,
                    longestStreak = calculateLongestStreakFromRecords(allRecords),
                    disciplineScore = score,
                    periodLabel = label
                )
            }
        }
    }

    private fun buildChartData(
        today: LocalDate,
        formatter: DateTimeFormatter,
        tab: Int,
        filteredRecords: List<RecordEntity>
    ): List<ChartPoint> {
        return when (tab) {
            0 -> {
                val result = mutableListOf<ChartPoint>()
                for (daysAgo in 6 downTo 0) {
                    val date = today.minusDays(daysAgo.toLong())
                    val dateStr = date.format(formatter)
                    val dayRecords = filteredRecords.filter { it.date == dateStr }
                    val details = dayRecords.groupBy { it.eventType }.mapValues { it.value.size }
                    result.add(ChartPoint(
                        label = date.dayOfMonth.toString(),
                        count = dayRecords.size,
                        dateStr = dateStr,
                        details = details
                    ))
                }
                result
            }
            1 -> {
                val yearMonth = YearMonth.from(today)
                val result = mutableListOf<ChartPoint>()
                for (day in 1..yearMonth.lengthOfMonth()) {
                    val date = yearMonth.atDay(day)
                    val dateStr = date.format(formatter)
                    val dayRecords = filteredRecords.filter { it.date == dateStr }
                    val details = dayRecords.groupBy { it.eventType }.mapValues { it.value.size }
                    result.add(ChartPoint(
                        label = day.toString(),
                        count = dayRecords.size,
                        dateStr = dateStr,
                        details = details
                    ))
                }
                result
            }
            else -> {
                val result = mutableListOf<ChartPoint>()
                for (month in 1..12) {
                    val yearMonth = YearMonth.of(today.year, month)
                    val monthStart = yearMonth.atDay(1).format(formatter)
                    val monthEnd = yearMonth.atEndOfMonth().format(formatter)
                    val monthRecords = filteredRecords.filter { it.date in monthStart..monthEnd }
                    val details = monthRecords.groupBy { it.eventType }.mapValues { it.value.size }
                    result.add(ChartPoint(
                        label = "${month}月",
                        count = monthRecords.size,
                        dateStr = monthStart,
                        details = details
                    ))
                }
                result
            }
        }
    }

    private fun calculateLongestStreakFromRecords(allRecords: List<RecordEntity>): Int {
        if (allRecords.isEmpty()) return 0

        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        val relapseDates = allRecords
            .filter { it.eventType == EventType.RELAPSE.name || it.eventType == EventType.PORNO.name }
            .map { it.date }.toSortedSet()

        val allDates = allRecords.map { it.date }.toSortedSet()
        val earliestDate = LocalDate.parse(allDates.first(), formatter)
        val today = LocalDate.now()

        if (relapseDates.isEmpty()) {
            return ChronoUnit.DAYS.between(earliestDate, today).toInt() + 1
        }

        var longest = 0
        var streakStart = earliestDate

        for (relapseDateStr in relapseDates) {
            val relapseDate = LocalDate.parse(relapseDateStr, formatter)
            val gap = ChronoUnit.DAYS.between(streakStart, relapseDate).toInt()
            if (gap > longest) longest = gap
            streakStart = relapseDate.plusDays(1)
        }

        val lastRelapse = LocalDate.parse(relapseDates.last(), formatter)
        val tailGap = ChronoUnit.DAYS.between(lastRelapse, today).toInt()
        if (tailGap > longest) longest = tailGap

        return longest.coerceAtLeast(0)
    }
}