package ru.profitsw2000.navigator

import android.os.Bundle

interface Navigator {

    fun navigateUp()

    fun navigateToCategoryDetails()

    fun navigateToSimpleTestScreen(categoryId: Int)

    fun navigateToSimpleTestResultScreen()

    fun returnToCategoryDetails()

    fun navigateToSettingsScreen(categoryId: Int)
}