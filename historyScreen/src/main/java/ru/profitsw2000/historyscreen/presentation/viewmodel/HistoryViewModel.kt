package ru.profitsw2000.historyscreen.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import ru.profitsw2000.core.mappers.PrimitiveTestSettingsMapper
import ru.profitsw2000.core.model.PrimitiveTestResultModel
import ru.profitsw2000.historyscreen.data.domain.usecase.PrimitiveTestResultsHistoryUseCase
import ru.profitsw2000.historyscreen.data.domain.usecase.PrimitiveTestSelectedFilterItemsUseCase
import ru.profitsw2000.historyscreen.data.model.FilterUiState
import ru.profitsw2000.historyscreen.data.model.PrimitiveTestResultHistoryFilter

class HistoryViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val primitiveTestResultsHistoryUseCase: PrimitiveTestResultsHistoryUseCase,
    private val primitiveTestSelectedFilterItemsUseCase: PrimitiveTestSelectedFilterItemsUseCase
) : ViewModel() {

    private val mapper = PrimitiveTestSettingsMapper()
    private val categoryId: Int = checkNotNull(savedStateHandle[CATEGORY_ID_KEY])

    private val _historyFilterState = MutableStateFlow<FilterUiState>(FilterUiState.Loading)
    val historyFilterState = _historyFilterState.asStateFlow()

    init {
        if (_historyFilterState.value is FilterUiState.Loading) loadFilters(categoryId)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val pagedPrimitiveTestResultsHistoryFlow: Flow<PagingData<PrimitiveTestResultModel>> = _historyFilterState
        .flatMapLatest { state ->
            when(state) {
                is FilterUiState.Loading -> flowOf(PagingData.empty())
                is FilterUiState.Ready -> primitiveTestResultsHistoryUseCase(state.filter)
            }
        }
        .cachedIn(viewModelScope)

    fun updateFilter(filter: PrimitiveTestResultHistoryFilter) {
        _historyFilterState.value = FilterUiState.Ready(filter)
    }

    private fun loadFilters(categoryId: Int) {
        viewModelScope.launch {
            val loadedFilters = primitiveTestSelectedFilterItemsUseCase.getSelectedFilterItems(
                mapper.getPrimitiveMathOperationTypeFromCode(categoryId)
            )
            updateFilter(loadedFilters)
        }
    }

    companion object {
        private const val CATEGORY_ID_KEY = "category_id"
    }

}