package ru.profitsw2000.historyscreen.data.model

import ru.profitsw2000.core.utils.PrimitiveMathOperationType

data class PrimitiveTestResultHistoryFilter(
    val primitiveMathOperationType: PrimitiveMathOperationType? = null,
    val tasksNumber: Int? = null,
    val complexityLevel: Int? = null,
    val taskDuration: Int? = null
)
