package ru.profitsw2000.historyscreen.data.domain.usecase

import ru.profitsw2000.historyscreen.data.domain.repository.PrimitiveTestSettingsHistoryRepository

class PrimitiveTestSettingsHistoryUseCase(
    private val primitiveTestSettingsHistoryRepository: PrimitiveTestSettingsHistoryRepository
) {

    suspend fun getTestTaskNumbersList(): List<Int> {
        return primitiveTestSettingsHistoryRepository.getTestTaskNumbersList()
    }

    suspend fun getTestTaskDurationsList(): List<Int> {
        return primitiveTestSettingsHistoryRepository.getTestTaskDurationsList()
    }

    suspend fun getTestComplexityLevelsList(): List<Int> {
        return primitiveTestSettingsHistoryRepository.getTestComplexityLevelsList()
    }

    suspend fun getExtraFieldNumbersList(): List<Int> {
        return primitiveTestSettingsHistoryRepository.getExtraFieldNumbersList()
    }

}