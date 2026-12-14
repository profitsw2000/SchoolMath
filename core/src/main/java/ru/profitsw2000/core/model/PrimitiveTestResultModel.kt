package ru.profitsw2000.core.model

import ru.profitsw2000.core.utils.PrimitiveMathOperationType
import java.util.Date

data class PrimitiveTestResultModel(
    val settingsModel: PrimitiveTestSettingsModel,
    val correctAnswersNumber: Int,
    val testAssessment: Int,
    val totalTimeSeconds: Int,
    val primitiveMathOperationType: PrimitiveMathOperationType,
    val primitiveMathTaskModelList: List<PrimitiveMathTaskModel>,
    val testResultsList: List<Int>,
    val testTasksTimeList: List<Int>,
    val testDate: Date
)