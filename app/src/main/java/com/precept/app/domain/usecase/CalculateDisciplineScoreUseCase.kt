package com.precept.app.domain.usecase

import com.precept.app.data.model.EventType
import com.precept.app.data.repository.RecordRepository
import javax.inject.Inject

class CalculateDisciplineScoreUseCase @Inject constructor(
    private val recordRepository: RecordRepository,
    private val calculateStreakUseCase: CalculateStreakUseCase
) {
    private val weights = mapOf(
        EventType.SUCCESS.name to 2,
        EventType.WET_DREAM.name to 0,
        EventType.URGE.name to 1,
        EventType.EXERCISE.name to 1,
        EventType.CUSTOM.name to 1,
        EventType.RELAPSE.name to -20,
        EventType.PORNO.name to -15
    )

    suspend operator fun invoke(): Int {
        val records = recordRepository.getRecordsAsList()
        val streak = calculateStreakUseCase()

        val bonusScore = records.sumOf { record ->
            val baseType = if (record.eventType.startsWith("CUSTOM:")) "CUSTOM" else record.eventType
            weights[baseType] ?: 0
        }

        val totalScore = (streak * 10) + bonusScore
        return totalScore.coerceAtLeast(0)
    }
}