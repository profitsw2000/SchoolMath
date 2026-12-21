package ru.profitsw2000.historyscreen.data.domain.usecase

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import ru.profitsw2000.core.model.PrimitiveTestResultModel
import ru.profitsw2000.historyscreen.data.domain.repository.PrimitiveTestResultsHistoryRepository
import ru.profitsw2000.historyscreen.data.model.PrimitiveTestResultHistoryFilter

class PrimitiveTestResultsHistoryUseCase(
    private val primitiveTestResultsHistoryRepository: PrimitiveTestResultsHistoryRepository
) {
    operator fun invoke(historyFilter: PrimitiveTestResultHistoryFilter): Flow<PagingData<PrimitiveTestResultModel>> {
        return primitiveTestResultsHistoryRepository.getPagedPrimitiveTestResults(historyFilter)
    }
}