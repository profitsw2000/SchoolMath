package ru.profitsw2000.mainscreen.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.profitsw2000.core.domain.usecase.PrimitiveTestSettingsUseCase
import ru.profitsw2000.core.model.PrimitiveTestResultModel
import ru.profitsw2000.core.model.PrimitiveTestSettingsModel
import ru.profitsw2000.core.utils.PrimitiveMathOperationType
import ru.profitsw2000.mainscreen.data.domain.usecase.TestCategoryUseCase
import ru.profitsw2000.mainscreen.data.domain.usecase.TestHistoryUseCase
import ru.profitsw2000.core.utils.ADDITION_CATEGORY_CODE
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_HUNDRED_RESULT_COMPLEX
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_HUNDRED_RESULT_HIGH_COMPLEXITY
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_HUNDRED_RESULT_INTERMEDIATE
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_HUNDRED_RESULT_SIMPLE
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_TEN_RESULT_COMPLEX
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_TEN_RESULT_HIGH_COMPLEXITY
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_TEN_RESULT_INTERMEDIATE
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_TEN_RESULT_SIMPLE
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_TWENTY_RESULT_COMPLEX
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_TWENTY_RESULT_HIGH_COMPLEXITY
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_TWENTY_RESULT_INTERMEDIATE
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_TWENTY_RESULT_SIMPLE
import ru.profitsw2000.core.utils.DIVISION_CATEGORY_CODE
import ru.profitsw2000.mainscreen.data.utils.LOADED_TEST_RESULTS_NUMBER
import ru.profitsw2000.core.utils.MULTIPLICATION_CATEGORY_CODE
import ru.profitsw2000.core.utils.SUBTRACTION_CATEGORY_CODE
import ru.profitsw2000.core.utils.formatSeconds
import ru.profitsw2000.mainscreen.data.model.PrimitiveTestHistoryCardModel
import ru.profitsw2000.mainscreen.data.model.PrimitiveTestSettingsCardModel
import ru.profitsw2000.mainscreen.presentation.uiState.CategoryHistoryUiState
import ru.profitsw2000.mainscreen.presentation.uiState.CategorySettingsUiState
import ru.profitsw2000.mainscreen.presentation.uiState.MainUiState
import ru.profitsw2000.mainscreen.presentation.utils.PrimitiveTestSettingsMapper

class MainViewModel(
    private val testCategoryUseCase: TestCategoryUseCase,
    private val testHistoryUseCase: TestHistoryUseCase,
    private val primitiveTestSettingsUseCase: PrimitiveTestSettingsUseCase
) : ViewModel() {

    private val primitiveTestSettingsMapper = PrimitiveTestSettingsMapper()

    var selectedPrimitiveMathOperationTypeCode = 0
        private set
    private val _categoryUiState = MutableStateFlow<MainUiState>(MainUiState.Loading)
    val categoryUiState: StateFlow<MainUiState> = _categoryUiState.asStateFlow()
    private val _settingsUiState = MutableStateFlow<CategorySettingsUiState>(CategorySettingsUiState.Loading)
    val settingsUiState: StateFlow<CategorySettingsUiState> = _settingsUiState.asStateFlow()
    private val _historyUiState = MutableStateFlow<CategoryHistoryUiState>(CategoryHistoryUiState.Loading)
    val historyUiState: StateFlow<CategoryHistoryUiState> = _historyUiState.asStateFlow()

    fun loadCategories() {
        _categoryUiState.value = MainUiState.Loading
        viewModelScope.launch {
            val categoriesList = testCategoryUseCase.getTestCategoriesCodesList()
            _categoryUiState.value = MainUiState.Success(categoriesList)
        }
    }

    fun loadCategorySettings() {
        _settingsUiState.value = CategorySettingsUiState.Loading
        viewModelScope.launch {
            try {
                val categorySettings = primitiveTestSettingsUseCase.getTestSettings(
                    getOperationTypeFromCategoryCode(selectedPrimitiveMathOperationTypeCode)
                )
                _settingsUiState.value = CategorySettingsUiState.Success(
                    categorySettings.map()
                )
            } catch (exc: Exception) {
                _settingsUiState.value = CategorySettingsUiState.Error
            }
        }
    }

    fun loadCategoryHistory() {
        _historyUiState.value = CategoryHistoryUiState.Loading
        viewModelScope.launch {
            try {
                val testResultHistory = testHistoryUseCase.getLastTestsResults(
                    getOperationTypeFromCategoryCode(
                        selectedPrimitiveMathOperationTypeCode
                    ),
                    LOADED_TEST_RESULTS_NUMBER
                )
                _historyUiState.value = CategoryHistoryUiState.Success(
                    testResultHistory.map()
                )
            } catch (exc: Exception) {
                _historyUiState.value = CategoryHistoryUiState.Error
            }
        }
    }

    fun setCategory(categoryCode: Int) {
        selectedPrimitiveMathOperationTypeCode = categoryCode
    }

    private fun getOperationTypeFromCategoryCode(categoryCode: Int): PrimitiveMathOperationType {
        return when(categoryCode) {
            ADDITION_CATEGORY_CODE -> PrimitiveMathOperationType.ADDITION
            SUBTRACTION_CATEGORY_CODE -> PrimitiveMathOperationType.SUBTRACTION
            MULTIPLICATION_CATEGORY_CODE -> PrimitiveMathOperationType.MULTIPLICATION
            DIVISION_CATEGORY_CODE -> PrimitiveMathOperationType.DIVISION
            else -> PrimitiveMathOperationType.ADDITION
        }
    }

    private fun PrimitiveTestSettingsModel.map(): PrimitiveTestSettingsCardModel {
        return PrimitiveTestSettingsCardModel(
            this.testTasksNumber,
            this.taskDurationTimeSeconds.formatSeconds(),
            primitiveTestSettingsMapper.getExtraFieldNumber(selectedPrimitiveMathOperationTypeCode, this.testComplexityLevel),
            primitiveTestSettingsMapper.getTestComplexityCode(selectedPrimitiveMathOperationTypeCode, this.testComplexityLevel)
        )
    }

    private fun PrimitiveTestResultModel.map(): PrimitiveTestHistoryCardModel {
        return PrimitiveTestHistoryCardModel(
            assessment = "${this.testAssessment} (${this.correctAnswersNumber}/${this.settingsModel.testTasksNumber})",
            totalTimeExecution = this.totalTimeSeconds.formatSeconds()
        )
    }

    private fun List<PrimitiveTestResultModel>.map(): List<PrimitiveTestHistoryCardModel> {
        return this.map { resultModel ->
            resultModel.map()
        }
    }

}