package com.precept.app.domain.usecase

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.precept.app.data.model.RecordEntity
import com.precept.app.data.repository.RecordRepository
import javax.inject.Inject

class BackupUseCase @Inject constructor(
    private val recordRepository: RecordRepository
) {
    private val gson = Gson()

    suspend operator fun invoke(): String {
        val records = recordRepository.getRecordsAsList()
        return gson.toJson(records)
    }
}
