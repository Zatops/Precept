package com.precept.app.domain.usecase

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.precept.app.data.model.RecordEntity
import com.precept.app.data.repository.RecordRepository
import javax.inject.Inject

class RestoreUseCase @Inject constructor(
    private val recordRepository: RecordRepository
) {
    private val gson = Gson()

    suspend operator fun invoke(json: String): Int {
        val type = object : TypeToken<List<RecordEntity>>() {}.type
        val records: List<RecordEntity> = gson.fromJson(json, type)

        val clearedRecords = records.map { it.copy(id = 0) }
        recordRepository.insertAll(clearedRecords)
        return clearedRecords.size
    }
}