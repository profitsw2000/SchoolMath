package ru.profitsw2000.historyscreen.data.model

import ru.profitsw2000.core.utils.PrimitiveMathOperationType

data class PrimitiveTestResultHistoryFilter(
    val primitiveMathOperationType: PrimitiveMathOperationType? = null,
    val tasksNumber: List<Int>? = null,
    val complexityCode: List<Int>? = null,
    val extraFieldNumber: List<Int>? = null,
    val taskDuration: List<Int>? = null
)
