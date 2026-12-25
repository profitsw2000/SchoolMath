package ru.profitsw2000.historyscreen.data.data.repository

import ru.profitsw2000.core.utils.PrimitiveMathOperationType
import ru.profitsw2000.historyscreen.data.domain.repository.PrimitiveTestSelectedFilterItemsRepository
import ru.profitsw2000.historyscreen.data.model.PrimitiveTestResultHistoryFilter

class PrimitiveTestSelectedFilterItemsRepositoryImpl(): PrimitiveTestSelectedFilterItemsRepository {
    override suspend fun getSelectedFilterItems(primitiveMathOperationType: PrimitiveMathOperationType?): PrimitiveTestResultHistoryFilter {
        return when(primitiveMathOperationType) {
            PrimitiveMathOperationType.ADDITION -> TODO()
            PrimitiveMathOperationType.SUBTRACTION -> TODO()
            PrimitiveMathOperationType.MULTIPLICATION -> TODO()
            PrimitiveMathOperationType.DIVISION -> TODO()
            null -> TODO()
        }
    }

    override suspend fun writeSelectedFilterItems(primitiveTestResultHistoryFilter: PrimitiveTestResultHistoryFilter) {
        TODO("Not yet implemented")
    }
}