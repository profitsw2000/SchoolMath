package ru.profitsw2000.historyscreen.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import ru.profitsw2000.core.mappers.PrimitiveTestSettingsMapper
import ru.profitsw2000.core.model.PrimitiveTestResultModel
import ru.profitsw2000.historyscreen.data.domain.usecase.PrimitiveTestResultsHistoryUseCase
import ru.profitsw2000.historyscreen.data.model.PrimitiveTestResultHistoryExtFilter
import ru.profitsw2000.historyscreen.data.model.PrimitiveTestResultHistoryFilter

class HistoryViewModel(
    private val primitiveTestResultsHistoryUseCase: PrimitiveTestResultsHistoryUseCase
) : ViewModel() {

    private val mapper = PrimitiveTestSettingsMapper()

    private val _historyFilterState = MutableStateFlow(PrimitiveTestResultHistoryFilter())
    val historyFilterState = _historyFilterState.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val pagedPrimitiveTestResultsHistoryFlow: Flow<PagingData<PrimitiveTestResultModel>> = _historyFilterState
        .flatMapLatest { currentFilter ->
            primitiveTestResultsHistoryUseCase(currentFilter)
        }
        .cachedIn(viewModelScope)

    fun updateFilter(extFilter: PrimitiveTestResultHistoryExtFilter) {
        val filter = PrimitiveTestResultHistoryFilter(
            primitiveMathOperationType = extFilter.primitiveMathOperationType,
            tasksNumber = extFilter.tasksNumber,
            complexityLevel = mapper.getTestComplexityLevel(
                extFilter.primitiveMathOperationType,
                extFilter.complexityCode,
                extraFieldNumber = extFilter.extraFieldNumber
            ),
            taskDuration = extFilter.taskDuration
        )
        _historyFilterState.value = filter
    }

}