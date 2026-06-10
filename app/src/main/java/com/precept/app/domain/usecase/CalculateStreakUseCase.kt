package com.precept.app.domain.usecase

import com.precept.app.data.model.EventType
import com.precept.app.data.repository.RecordRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class CalculateStreakUseCase @Inject constructor(
    private val recordRepository: RecordRepository
) {
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE

    suspend operator fun invoke(): Int {
        val allRecords = recordRepository.getRecordsAsList()
        if (allRecords.isEmpty()) return 0

        val relapseDates = allRecords
            .filter { it.eventType == EventType.RELAPSE.name || it.eventType == EventType.PORNO.name }
            .map { it.date }
            .toSet()

        val allDates = allRecords.map { it.date }.toSortedSet()
        val earliestDate = LocalDate.parse(allDates.first(), formatter)
        val today = LocalDate.now()

        var streak = 0
        var current = today

        while (!current.isBefore(earliestDate)) {
            val dateStr = current.format(formatter)
            if (dateStr in relapseDates) break
            streak++
            current = current.minusDays(1)
        }

        return streak
    }
}