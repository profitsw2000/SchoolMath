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
import ru.profitsw2000.historyscreen.data.model.PrimitiveTestResultHistoryFilter

class HistoryViewModel(
    private val primitiveTestResultsHistoryUseCase: PrimitiveTestResultsHistoryUseCase
) : ViewModel() {

    private val _historyFilterState = MutableStateFlow(PrimitiveTestResultHistoryFilter())
    val historyFilterState = _historyFilterState.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val pagedPrimitiveTestResultsHistoryFlow: Flow<PagingData<PrimitiveTestResultModel>> = _historyFilterState
        .flatMapLatest { currentFilter ->
            primitiveTestResultsHistoryUseCase(currentFilter)
        }
        .cachedIn(viewModelScope)

    fun updateFilter(filter: PrimitiveTestResultHistoryFilter) {
        _historyFilterState.value = filter
    }

}