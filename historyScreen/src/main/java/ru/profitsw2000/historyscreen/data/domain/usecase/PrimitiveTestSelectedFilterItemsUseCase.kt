package ru.profitsw2000.historyscreen.data.domain.usecase

import ru.profitsw2000.core.utils.PrimitiveMathOperationType
import ru.profitsw2000.historyscreen.data.domain.repository.PrimitiveTestSelectedFilterItemsRepository
import ru.profitsw2000.historyscreen.data.domain.repository.PrimitiveTestSettingsHistoryRepository
import ru.profitsw2000.historyscreen.data.model.PrimitiveTestResultHistoryFilter

class PrimitiveTestSelectedFilterItemsUseCase(
    private val primitiveTestSelectedFilterItemsRepository: PrimitiveTestSelectedFilterItemsRepository
) {

    suspend fun getSelectedFilterItems(primitiveMathOperationType: PrimitiveMathOperationType): PrimitiveTestResultHistoryFilter {
        return primitiveTestSelectedFilterItemsRepository.getSelectedFilterItems(primitiveMathOperationType)
    }

    suspend fun writeSelectedFilterItems(primitiveTestResultHistoryFilter: PrimitiveTestResultHistoryFilter) {
        primitiveTestSelectedFilterItemsRepository.writeSelectedFilterItems(primitiveTestResultHistoryFilter)
    }

}