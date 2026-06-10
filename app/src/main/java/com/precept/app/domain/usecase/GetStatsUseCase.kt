package com.precept.app.domain.usecase

import com.precept.app.data.model.EventType
import com.precept.app.data.model.RecordEntity
import com.precept.app.data.repository.RecordRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject

class GetStatsUseCase @Inject constructor(
    private val recordRepository: RecordRepository,
    private val calculateStreakUseCase: CalculateStreakUseCase
) {
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE

    data class StatsData(
        val totalRecords: Int,
        val recordsByType: Map<String, Int>,
        val recordsByDate: Map<String, Int>,
        val longestStreak: Int,
        val currentStreak: Int
    )

    suspend operator fun invoke(startDate: String, endDate: String): StatsData {
        val records = recordRepository.getRecordsAsList()
        val rangeRecords = records.filter { it.date in startDate..endDate }

        val recordsByType = rangeRecords.groupBy { it.eventType }
            .mapValues { it.value.size }

        val recordsByDate = rangeRecords.groupBy { it.date }
            .mapValues { it.value.size }

        val currentStreak = calculateStreakUseCase()
        val longestStreak = calculateLongestStreak(records)

        return StatsData(
            totalRecords = rangeRecords.size,
            recordsByType = recordsByType,
            recordsByDate = recordsByDate,
            longestStreak = longestStreak,
            currentStreak = currentStreak
        )
    }

    private fun calculateLongestStreak(allRecords: List<RecordEntity>): Int {
        if (allRecords.isEmpty()) return 0

        val relapseDates = allRecords
            .filter { it.eventType == EventType.RELAPSE.name || it.eventType == EventType.PORNO.name }
            .map { it.date }.toSortedSet()

        val allDates = allRecords.map { it.date }.toSortedSet()
        val earliestDate = LocalDate.parse(allDates.first(), formatter)
        val today = LocalDate.now()

        if (relapseDates.isEmpty()) {
            // 没有破戒记录，从最早记录到今天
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

        // 最后一次破戒到今天的间隔
        val lastRelapse = LocalDate.parse(relapseDates.last(), formatter)
        val tailGap = ChronoUnit.DAYS.between(lastRelapse, today).toInt()
        if (tailGap > longest) longest = tailGap

        return longest.coerceAtLeast(0)
    }
}