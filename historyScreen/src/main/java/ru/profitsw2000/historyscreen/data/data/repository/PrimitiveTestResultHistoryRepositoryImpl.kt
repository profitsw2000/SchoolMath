package ru.profitsw2000.historyscreen.data.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.profitsw2000.core.mappers.PrimitiveTestResultMapper
import ru.profitsw2000.core.model.PrimitiveTestResultModel
import ru.profitsw2000.core.room.dao.PrimitiveTestResultDao
import ru.profitsw2000.historyscreen.data.domain.repository.PrimitiveTestResultsHistoryRepository
import ru.profitsw2000.historyscreen.data.model.PrimitiveTestResultHistoryFilter

class PrimitiveTestResultHistoryRepositoryImpl(
    private val dao: PrimitiveTestResultDao,
    private val mapper: PrimitiveTestResultMapper
): PrimitiveTestResultsHistoryRepository {
    override fun getPagedPrimitiveTestResults(historyFilter: PrimitiveTestResultHistoryFilter): Flow<PagingData<PrimitiveTestResultModel>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false,
                initialLoadSize = 20
            ),
            pagingSourceFactory = {
                dao.getPagedTestResults(
                    primitiveMathOperationType = historyFilter.primitiveMathOperationType,
                    testTasksNumber = historyFilter.tasksNumber?.get(0),
                    testComplexityCode = historyFilter.complexityCode?.get(0),
                    extraFieldNumber = historyFilter.extraFieldNumber?.get(0),
                    testDurationTime = historyFilter.taskDuration?.get(0)
                )
            }
        ).flow.map { pagingData ->
            pagingData.map { entity ->
                mapper.map(entity)
            }
        }
    }

}