package ru.profitsw2000.core.model

import kotlinx.serialization.Serializable

@Serializable
data class PrimitiveTestSettingsModel(
    val testTasksNumber: Int = 10,
    //val testComplexityLevel: Int = 0,
    val testComplexityCode: Int = 1,
    val extraFieldNumber: Int? = 10,
    val taskDurationTimeSeconds: Int = 10
)
