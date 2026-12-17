package ru.profitsw2000.simpletestsscreen.data.domain.model

data class PrimitiveTestResultUiModel(
    val testDate: String,
    val testTime: String,
    val testTotalTaskNumber: String,
    val testRightAnswersNumber: String,
    val testAssessment: String,
    val taskTime: String,
    val testTotalTimeExecution: String,
    val testComplexityLevel: Int,
    val extraFieldNumber: Int?,
    val taskList: List<String>,
    val taskTimeExecutionList: List<String>,
    val isCorrectTaskResultList: List<Boolean>
)
