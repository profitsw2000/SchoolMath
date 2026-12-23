package ru.profitsw2000.historyscreen.data.data.repository

import ru.profitsw2000.core.mappers.PrimitiveTestResultMapper
import ru.profitsw2000.core.room.database.AppDatabase
import ru.profitsw2000.historyscreen.data.domain.repository.PrimitiveTestSettingsHistoryRepository

class PrimitiveTestSettingsHistoryRepositoryImpl(
    private val database: AppDatabase
) : PrimitiveTestSettingsHistoryRepository {
    override suspend fun getTestTaskNumbersList(): List<Int> {
        return database.primitiveTestResultDao.getDistinctTasksNumbers()
    }

    override suspend fun getTestTaskDurationsList(): List<Int> {
        return database.primitiveTestResultDao.getDistinctDurationTimes()
    }

    override suspend fun getTestComplexityLevelsList(): List<Int> {
        return database.primitiveTestResultDao.getDistinctComplexityCodes()
    }

    override suspend fun getExtraFieldNumbersList(): List<Int> {
        return database.primitiveTestResultDao.getDistinctExtraFieldNumbers()
    }
}