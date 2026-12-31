package ru.profitsw2000.historyscreen.data.model

sealed interface FilterUiState {
    data object Loading: FilterUiState
    data class Ready(val filter: PrimitiveTestResultHistoryFilter): FilterUiState
}