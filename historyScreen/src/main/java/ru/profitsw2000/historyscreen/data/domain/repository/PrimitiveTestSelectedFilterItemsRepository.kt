package ru.profitsw2000.historyscreen.data.domain.repository

import ru.profitsw2000.core.utils.PrimitiveMathOperationType
import ru.profitsw2000.historyscreen.data.model.PrimitiveTestResultHistoryFilter

interface PrimitiveTestSelectedFilterItemsRepository {

    suspend fun getSelectedFilterItems(primitiveMathOperationType: PrimitiveMathOperationType?): PrimitiveTestResultHistoryFilter

    suspend fun writeSelectedFilterItems(primitiveTestResultHistoryFilter: PrimitiveTestResultHistoryFilter)

}