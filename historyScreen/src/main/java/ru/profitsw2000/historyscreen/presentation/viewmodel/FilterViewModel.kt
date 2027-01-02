package ru.profitsw2000.historyscreen.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.profitsw2000.historyscreen.data.domain.usecase.PrimitiveTestSelectedFilterItemsUseCase
import ru.profitsw2000.historyscreen.data.model.FilterPairUiState
import ru.profitsw2000.core.domain.usecase.PrimitiveTestSettingsItemsUseCase
import ru.profitsw2000.core.mappers.PrimitiveTestSettingsMapper
import ru.profitsw2000.core.model.PrimitiveTestSettingsItemsModel
import ru.profitsw2000.core.model.PrimitiveTestSettingsPairModel
import ru.profitsw2000.historyscreen.data.model.PrimitiveTestResultHistoryFilter

class FilterViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val primitiveTestSettingsItemsUseCase: PrimitiveTestSettingsItemsUseCase,
    private val primitiveTestSelectedFilterItemsUseCase: PrimitiveTestSelectedFilterItemsUseCase
) : ViewModel() {

    private val mapper = PrimitiveTestSettingsMapper()
    private val categoryId: Int = checkNotNull(savedStateHandle[CATEGORY_ID_KEY])

    private val _filterPairUiStateFlow = MutableStateFlow<FilterPairUiState>(FilterPairUiState.Loading)
    val filterPairUiStateFlow = _filterPairUiStateFlow.asStateFlow()

    private val _navigateBackEvent = Channel<Unit>(Channel.BUFFERED)
    val navigateBackEvent = _navigateBackEvent.receiveAsFlow()

    init {
        loadFilters()
    }

    fun updateTaskTimeFilters(time: Int) = updateFilterPair { model ->
        model.copy(testTaskTimePairList = mapper.toggleSelectedPairList(model.testTaskTimePairList, time))
    }

    fun updateTestTasksNumberFilters(tasksNumber: Int) = updateFilterPair { model ->
        model.copy(testTasksNumberPairList = mapper.toggleSelectedPairList(model.testTasksNumberPairList, tasksNumber))
    }

    fun updateTestComplexityCodeFilters(complexityCode: Int) = updateFilterPair { model ->
        model.copy(testTaskComplexityCodesPairList = mapper.toggleSelectedPairList(model.testTaskComplexityCodesPairList, complexityCode))
    }

    fun updateExtraFieldNumberFilters(extraFieldNumber: Int) = updateFilterPair { model ->
        model.copy(extraFieldNumbersList = mapper.toggleSelectedPairList(model.extraFieldNumbersList, extraFieldNumber))
    }

    fun writeFilters() {
        viewModelScope.launch {
            primitiveTestSelectedFilterItemsUseCase.writeSelectedFilterItems(
                getPrimitiveTestResultHistoryFilter()
            )
            _navigateBackEvent.send(Unit)
        }
    }

    private fun loadFilters() {
        viewModelScope.launch {
            val filterItemsDeferred = async {
                loadFilterItems()
            }
            val selectedItemsDeferred = async {
                loadSelectedFilterItems()
            }
            val filterItems = filterItemsDeferred.await()
            val selectedItems = selectedItemsDeferred.await()

            _filterPairUiStateFlow.value = FilterPairUiState.Ready(
                getFilterPairs(
                    filterItems,
                    selectedItems
                )
            )
        }
    }

    private suspend fun loadFilterItems(): PrimitiveTestSettingsItemsModel {
        return primitiveTestSettingsItemsUseCase.getPrimitiveTestSettingsItems(
            mapper.getPrimitiveMathOperationTypeFromCode(categoryId)
        )
    }

    private suspend fun loadSelectedFilterItems(): PrimitiveTestResultHistoryFilter {
        return primitiveTestSelectedFilterItemsUseCase.getSelectedFilterItems(
            mapper.getPrimitiveMathOperationTypeFromCode(categoryId)
        )
    }

    private fun getFilterPairs(
        primitiveTestSettingsItemsModel: PrimitiveTestSettingsItemsModel,
        primitiveTestResultHistoryFilter: PrimitiveTestResultHistoryFilter
    ): PrimitiveTestSettingsPairModel {
        return PrimitiveTestSettingsPairModel(
            testTaskTimePairList = mapper.setSelectedPairList(
                primitiveTestSettingsItemsModel.taskTimesList.toPairList(),
                primitiveTestResultHistoryFilter.taskDuration
            ),
            primitiveMathOperationType = mapper.getPrimitiveMathOperationTypeFromCode(
                categoryId
            ),
            extraFieldNumbersList = mapper.setSelectedPairList(
                primitiveTestSettingsItemsModel.extraFieldNumbersList.toPairList(),
                primitiveTestResultHistoryFilter.extraFieldNumber
            ),
            testTaskComplexityCodesPairList = mapper.setSelectedPairList(
                primitiveTestSettingsItemsModel.taskComplexityCodesList.toPairList(),
                primitiveTestResultHistoryFilter.complexityCode
            ),
            testTasksNumberPairList = mapper.setSelectedPairList(
                primitiveTestSettingsItemsModel.taskNumberList.toPairList(),
                primitiveTestResultHistoryFilter.tasksNumber
            )
        )
    }

    private fun getPrimitiveTestResultHistoryFilter(): PrimitiveTestResultHistoryFilter {
        return when(val state = filterPairUiStateFlow.value) {
            FilterPairUiState.Loading -> PrimitiveTestResultHistoryFilter()
            is FilterPairUiState.Ready -> PrimitiveTestResultHistoryFilter(
                primitiveMathOperationType = state.filterPair.primitiveMathOperationType,
                tasksNumber = mapper.getSelectedListFromPairList(state.filterPair.testTasksNumberPairList),
                complexityCode = mapper.getSelectedListFromPairList(state.filterPair.testTaskComplexityCodesPairList),
                extraFieldNumber = mapper.getSelectedListFromPairList(state.filterPair.extraFieldNumbersList),
                taskDuration = mapper.getSelectedListFromPairList(state.filterPair.testTaskTimePairList)
            )
        }
    }

    private inline fun updateFilterPair(
        transform: (PrimitiveTestSettingsPairModel) -> PrimitiveTestSettingsPairModel
    ) {
        _filterPairUiStateFlow.update { state ->
            when(state) {
                FilterPairUiState.Loading -> state
                is FilterPairUiState.Ready -> state.copy(
                    filterPair = transform(state.filterPair)
                )
            }
        }
    }

    companion object {
        private const val CATEGORY_ID_KEY = "category_id"
    }

    private fun List<Int>.toPairList(): List<Pair<Int, Boolean>> {
        val pairList = mutableListOf<Pair<Int, Boolean>>()
        this.forEach { item ->
            pairList.add(Pair(item, false))
        }
        return pairList
    }
}