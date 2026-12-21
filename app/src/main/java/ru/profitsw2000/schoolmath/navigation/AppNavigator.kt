package ru.profitsw2000.schoolmath.navigation

import androidx.core.os.bundleOf
import androidx.navigation.NavController
import ru.profitsw2000.navigator.Navigator
import ru.profitsw2000.schoolmath.R

class AppNavigator : Navigator {

    private var navController: NavController? = null

    fun bind(navController: NavController) {
        this.navController = navController
    }

    fun unbind() {
        this.navController = null
    }

    override fun navigateUp() {
        navController?.popBackStack()
    }

    override fun navigateToCategoryDetails() {
        navController?.navigate(ru.profitsw2000.mainscreen.R.id.action_main_to_category_details)
    }

    override fun navigateToSimpleTestScreen(categoryId: Int) {
        val bundle = bundleOf("categoryId" to categoryId)
        navController?.navigate(R.id.action_category_test_to_simple_test_screen, bundle)
    }

    override fun navigateToSimpleTestResultScreen() {
        navController?.navigate(ru.profitsw2000.simpletestsscreen.R.id.action_test_to_test_result)
    }

    override fun returnToCategoryDetails() {
        navController?.popBackStack(
            destinationId = ru.profitsw2000.mainscreen.R.id.category_details_screen,
            inclusive = false
        )
    }

    override fun navigateToSettingsScreen(categoryId: Int) {
        val bundle = bundleOf("categoryId" to categoryId)
        navController?.navigate(ru.profitsw2000.settingsscreen.R.id.settings_screen, bundle)
    }


}