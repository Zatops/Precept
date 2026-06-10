package com.precept.app.domain.usecase

import com.precept.app.data.model.EventType
import com.precept.app.data.model.RecordEntity
import com.precept.app.data.repository.RecordRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class AutoBackfillUseCase @Inject constructor(
    private val recordRepository: RecordRepository
) {
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE

    sealed class BackfillResult {
        data class Success(val count: Int) : BackfillResult()
        data class Error(val message: String) : BackfillResult()
    }

    suspend operator fun invoke(): BackfillResult {
        val recordedDates = recordRepository.getAllRecordedDates().first()
        if (recordedDates.isEmpty()) {
            return BackfillResult.Error("没有历史记录，无需补签")
        }

        val today = LocalDate.now()
        val recordedDateSet = recordedDates.map { LocalDate.parse(it, formatter) }.toSet()

        val day11 = today.minusDays(11)

        // 第11天有记录 → 补第10天到今天之间所有缺失
        if (day11 in recordedDateSet) {
            return doBackfill(today.minusDays(10), today, recordedDateSet)
        }

        // 第11天无记录 → 在近10天内找最远的有记录的日期，从它的次日补到今天
        var anchor: LocalDate? = null
        for (i in 10 downTo 1) {
            val date = today.minusDays(i.toLong())
            if (date in recordedDateSet) {
                anchor = date
                break
            }
        }

        if (anchor == null) {
            return BackfillResult.Error("近10天内没有记录，请手动补录")
        }

        return doBackfill(anchor.plusDays(1), today, recordedDateSet)
    }

    private suspend fun doBackfill(
        startDate: LocalDate,
        endDate: LocalDate,
        recordedDateSet: Set<LocalDate>
    ): BackfillResult {
        val now = System.currentTimeMillis()
        val records = mutableListOf<RecordEntity>()
        var current = startDate

        while (!current.isAfter(endDate)) {
            if (current !in recordedDateSet) {
                records.add(
                    RecordEntity(
                        eventType = EventType.SUCCESS.name,
                        timestamp = current.atStartOfDay().toEpochSecond(ZoneOffset.UTC) * 1000,
                        date = current.format(formatter),
                        note = "自动补签",
                        createdAt = now,
                        updatedAt = now
                    )
                )
            }
            current = current.plusDays(1)
        }

        if (records.isNotEmpty()) {
            recordRepository.insertAll(records)
        }
        return BackfillResult.Success(records.size)
    }
}