package com.precept.app.domain.usecase

import com.precept.app.data.model.RecordEntity
import com.precept.app.data.repository.RecordRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetRecordsByDateUseCase @Inject constructor(
    private val recordRepository: RecordRepository
) {
    operator fun invoke(date: String): Flow<List<RecordEntity>> =
        recordRepository.getRecordsByDate(date)
}
