package ru.profitsw2000.historyscreen.data.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import ru.profitsw2000.core.utils.PrimitiveMathOperationType
import ru.profitsw2000.historyscreen.data.domain.repository.PrimitiveTestSelectedFilterItemsRepository
import ru.profitsw2000.historyscreen.data.model.PrimitiveTestResultHistoryFilter
import java.io.IOException

class PrimitiveTestSelectedFilterItemsRepositoryImpl(
    private val dataStore: DataStore<Preferences>
): PrimitiveTestSelectedFilterItemsRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun getSelectedFilterItems(primitiveMathOperationType: PrimitiveMathOperationType?): PrimitiveTestResultHistoryFilter {
        return when(primitiveMathOperationType) {
            PrimitiveMathOperationType.ADDITION -> getAdditionSelectedFilterItems()
            PrimitiveMathOperationType.SUBTRACTION -> getSubtractionSelectedFilterItems()
            PrimitiveMathOperationType.MULTIPLICATION -> getMultiplicationSelectedFilterItems()
            PrimitiveMathOperationType.DIVISION -> getDivisionSelectedFilterItems()
            null -> getGeneralSelectedFilterItems()
        }
    }

    override suspend fun writeSelectedFilterItems(primitiveTestResultHistoryFilter: PrimitiveTestResultHistoryFilter) {
        when(primitiveTestResultHistoryFilter.primitiveMathOperationType) {
            PrimitiveMathOperationType.ADDITION -> TODO()
            PrimitiveMathOperationType.SUBTRACTION -> TODO()
            PrimitiveMathOperationType.MULTIPLICATION -> TODO()
            PrimitiveMathOperationType.DIVISION -> TODO()
            null -> TODO()
        }
    }

    private suspend fun getSelectedFilterItemsByKey(key: Preferences.Key<String>): PrimitiveTestResultHistoryFilter {
        return dataStore.data
            .catch { exception ->
                if (exception is IOException) emit(emptyPreferences())
                else throw exception
            }
            .map { preferences ->
                val jsonString = preferences[key] ?: return@map PrimitiveTestResultHistoryFilter()
                try {
                    json.decodeFromString<PrimitiveTestResultHistoryFilter>(jsonString)
                } catch (e: Exception) {
                    PrimitiveTestResultHistoryFilter()
                }
            }
            .first()
    }

    private suspend fun getAdditionSelectedFilterItems(): PrimitiveTestResultHistoryFilter =
        getSelectedFilterItemsByKey(ADDITION_ITEMS_KEY)

    private suspend fun getSubtractionSelectedFilterItems(): PrimitiveTestResultHistoryFilter =
        getSelectedFilterItemsByKey(SUBTRACTION_ITEMS_KEY)

    private suspend fun getMultiplicationSelectedFilterItems(): PrimitiveTestResultHistoryFilter =
        getSelectedFilterItemsByKey(MULTIPLICATION_ITEMS_KEY)

    private suspend fun getDivisionSelectedFilterItems(): PrimitiveTestResultHistoryFilter =
        getSelectedFilterItemsByKey(DIVISION_ITEMS_KEY)

    private suspend fun getGeneralSelectedFilterItems(): PrimitiveTestResultHistoryFilter =
        getSelectedFilterItemsByKey(GENERAL_ITEMS_KEY)

    private suspend fun writeSelectedFilterItems(key: Preferences.Key<String>, filter: PrimitiveTestResultHistoryFilter) {
        dataStore.edit { preferences ->
            preferences[key] = json.encodeToString(filter)
        }
    }

    private suspend fun writeAdditionSelectedFilterItems(primitiveTestResultHistoryFilter: PrimitiveTestResultHistoryFilter) =
        writeSelectedFilterItems(ADDITION_ITEMS_KEY, primitiveTestResultHistoryFilter)

    private suspend fun writeSubtractionSelectedFilterItems(primitiveTestResultHistoryFilter: PrimitiveTestResultHistoryFilter) =
        writeSelectedFilterItems(SUBTRACTION_ITEMS_KEY, primitiveTestResultHistoryFilter)

    private suspend fun writeMultiplicationSelectedFilterItems(primitiveTestResultHistoryFilter: PrimitiveTestResultHistoryFilter) =
        writeSelectedFilterItems(MULTIPLICATION_ITEMS_KEY, primitiveTestResultHistoryFilter)

    private suspend fun writeDivisionSelectedFilterItems(primitiveTestResultHistoryFilter: PrimitiveTestResultHistoryFilter) =
        writeSelectedFilterItems(DIVISION_ITEMS_KEY, primitiveTestResultHistoryFilter)

    private suspend fun writeGeneralSelectedFilterItems(primitiveTestResultHistoryFilter: PrimitiveTestResultHistoryFilter) =
        writeSelectedFilterItems(GENERAL_ITEMS_KEY, primitiveTestResultHistoryFilter)


    companion object {
        private val ADDITION_ITEMS_KEY = stringPreferencesKey("addition_selected_items_filter_json")
        private val SUBTRACTION_ITEMS_KEY = stringPreferencesKey("subtraction_selected_items_filter_json")
        private val MULTIPLICATION_ITEMS_KEY = stringPreferencesKey("multiplication_selected_items_filter_json")
        private val DIVISION_ITEMS_KEY = stringPreferencesKey("division_selected_items_filter_json")
        private val GENERAL_ITEMS_KEY = stringPreferencesKey("general_selected_items_filter_json")
    }

}