package ru.profitsw2000.historyscreen.data.domain.repository

import ru.profitsw2000.core.utils.PrimitiveMathOperationType

interface PrimitiveTestSettingsHistoryRepository {

    suspend fun getTestTaskNumbersList(): List<Int>

    suspend fun getTestTaskDurationsList(): List<Int>

    suspend fun getTestComplexityLevelsList(): List<Int>

    suspend fun getExtraFieldNumbersList(): List<Int>

}