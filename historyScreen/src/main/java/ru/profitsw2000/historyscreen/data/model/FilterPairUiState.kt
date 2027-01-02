package ru.profitsw2000.historyscreen.data.model

import ru.profitsw2000.core.model.PrimitiveTestSettingsPairModel

sealed interface FilterPairUiState {
    data object Loading: FilterPairUiState
    data class Ready(val filterPair: PrimitiveTestSettingsPairModel): FilterPairUiState
}