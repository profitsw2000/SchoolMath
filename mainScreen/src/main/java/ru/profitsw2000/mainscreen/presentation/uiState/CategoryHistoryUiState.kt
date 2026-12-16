package ru.profitsw2000.mainscreen.presentation.uiState

import ru.profitsw2000.core.model.PrimitiveTestResultModel
import ru.profitsw2000.mainscreen.data.model.PrimitiveTestHistoryCardModel

sealed class CategoryHistoryUiState {
    data object Loading: CategoryHistoryUiState()
    data class Success(val primitiveTestHistoryCardModelList: List<PrimitiveTestHistoryCardModel>): CategoryHistoryUiState()
    data object Error: CategoryHistoryUiState()
}