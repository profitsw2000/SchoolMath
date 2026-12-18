package ru.profitsw2000.settingsscreen.presentation.view

import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.testing.FragmentScenario
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.lifecycle.Lifecycle
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.koin.plugin.module.dsl.viewModel
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ru.profitsw2000.core.utils.GENERAL_TEST_HARD_COMPLEXITY_CODE
import ru.profitsw2000.core.utils.GENERAL_TEST_LIGHT_COMPLEXITY_CODE
import ru.profitsw2000.core.utils.GENERAL_TEST_MIDDLE_COMPLEXITY_CODE
import ru.profitsw2000.core.utils.GENERAL_TEST_NORMAL_COMPLEXITY_CODE
import ru.profitsw2000.core.utils.PrimitiveMathOperationType
import ru.profitsw2000.navigator.Navigator
import ru.profitsw2000.settingsscreen.data.domain.model.PrimitiveTestSettingsPairModel
import ru.profitsw2000.settingsscreen.presentation.viewmodel.SettingsViewModel

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SettingsFragmentTest {

    private lateinit var settingsViewModel: SettingsViewModel
    private lateinit var navigator: Navigator
    private lateinit var settingsStateFlow: MutableStateFlow<PrimitiveTestSettingsPairModel?>

    @Before
    fun setUp() {
        stopKoin() // На случай, если Application-класс проекта уже запустил Koin

        settingsStateFlow = MutableStateFlow(null)
        settingsViewModel = mockk(relaxed = true) {
            every { primitiveTestSettingsPairModel } returns settingsStateFlow
        }
        navigator = mockk(relaxed = true)

        val testModule = module {
            viewModel { settingsViewModel }
            single { navigator }
        }

        startKoin {
            modules(testModule)
        }
    }

    @After
    fun tearDown() {
        stopKoin()
    }




    private fun launchFragment(
        categoryId: Int = 1,
        initialState: Lifecycle.State = Lifecycle.State.RESUMED
    ): FragmentScenario<SettingsFragment> {
        val args: Bundle = bundleOf("categoryId" to categoryId)
        return launchFragmentInContainer<SettingsFragment>(
            fragmentArgs = args,
            themeResId = ru.profitsw2000.core.R.style.Theme_SchoolMath,
            initialState = initialState
        )
    }

    private fun createDefaultModel(
        primitiveMathOperationType: PrimitiveMathOperationType = PrimitiveMathOperationType.ADDITION,
        extraFieldList: List<Pair<Int, Boolean>> = listOf(10 to false, 20 to true, 100 to false)
    ): PrimitiveTestSettingsPairModel {
        return PrimitiveTestSettingsPairModel(
            primitiveMathOperationType = primitiveMathOperationType,
            testTasksNumberPairList = listOf(
                5 to false,
                10 to false,
                15 to false,
                20 to true,
                30 to false,
                40 to false
            ),
            testTaskTimePairList = listOf(
                10 to false,
                20 to false,
                30 to true,
                60 to false
            ),
            testTaskComplexityCodesPairList = listOf(
                GENERAL_TEST_LIGHT_COMPLEXITY_CODE to false,
                GENERAL_TEST_NORMAL_COMPLEXITY_CODE to true,
                GENERAL_TEST_MIDDLE_COMPLEXITY_CODE to false,
                GENERAL_TEST_HARD_COMPLEXITY_CODE to false
            ),
            extraFieldNumbersList = extraFieldList
        )
    }
}