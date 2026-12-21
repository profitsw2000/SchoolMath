package ru.profitsw2000.historyscreen.data.domain.repository

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import ru.profitsw2000.core.model.PrimitiveTestResultModel
import ru.profitsw2000.historyscreen.data.model.PrimitiveTestResultHistoryFilter

interface PrimitiveTestResultsHistoryRepository {
    fun getPagedPrimitiveTestResults(historyFilter: PrimitiveTestResultHistoryFilter): Flow<PagingData<PrimitiveTestResultModel>>
}