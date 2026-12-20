package ru.profitsw2000.settingsscreen.presentation.view

import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.testing.FragmentScenario
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.lifecycle.Lifecycle
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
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


    @Test
    fun `загрузка данных во вью моделе при старте фрагмента`() {
        launchFragment(categoryId = 42)
        verify(exactly = 1) {
            settingsViewModel.loadSettings(42)
        }
    }

    @Test
    fun `пересоздание фрагмента не запускает загрузку данных с настройками`() {
        val scenario = launchFragment(categoryId = 42)
        verify(exactly = 1) { settingsViewModel.loadSettings(42) }

        scenario.recreate()
        verify(exactly = 1) { settingsViewModel.loadSettings(42) }
    }

    @Test
    fun `видимые по умолчанию чипы с числом отображаются корректно`() {

    }

    @Test
    fun `чипы с уровнем сложности отображаются корректно`() {

    }

    @Test
    fun `чипы с доп числом отображаются если они есть в настройках`() {

    }

    @Test
    fun `карточка с настройками доп числа не отображается если в настройках нет доп числа`() {

    }

    @Test
    fun `нажатие на чипы вызывает соответствующие функции во вью моделе`() {

    }

    @Test
    fun `выбор другого чипа не запускает их пересоздание`() {

    }

    @Test
    fun `нажатие на кнопку ПРИМЕНИТЬ записывает новые настройки и происходит возврат на предыдущий экран`() {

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

/**
 *
 * package ru.profitsw2000.simpletestsscreen // Укажите ваш актуальный пакет
 *
 * import android.os.Bundle
 * import android.view.View
 * import androidx.core.os.bundleOf
 * import androidx.core.view.children
 * import androidx.fragment.app.testing.FragmentScenario
 * import androidx.fragment.app.testing.launchFragmentInContainer
 * import androidx.lifecycle.Lifecycle
 * import androidx.test.espresso.Espresso.onView
 * import androidx.test.espresso.action.ViewActions.click
 * import androidx.test.espresso.assertion.ViewAssertions.matches
 * import androidx.test.espresso.matcher.ViewMatchers.isChecked
 * import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
 * import androidx.test.espresso.matcher.ViewMatchers.isNotChecked
 * import androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility
 * import androidx.test.espresso.matcher.ViewMatchers.withId
 * import androidx.test.espresso.matcher.ViewMatchers.withTagValue
 * import androidx.test.espresso.matcher.ViewMatchers.withText
 * import com.google.android.material.chip.Chip
 * import com.google.android.material.chip.ChipGroup
 * import io.mockk.every
 * import io.mockk.mockk
 * import io.mockk.verify
 * import kotlinx.coroutines.flow.MutableStateFlow
 * import org.hamcrest.Matchers.allOf
 * import org.hamcrest.Matchers.`is`
 * import org.junit.After
 * import org.junit.Assert.assertEquals
 * import org.junit.Before
 * import org.junit.Test
 * import org.junit.runner.RunWith
 * import org.koin.core.context.startKoin
 * import org.koin.core.context.stopKoin
 * import org.koin.core.module.dsl.viewModel
 * import org.koin.dsl.module
 * import org.robolectric.RobolectricTestRunner
 * import org.robolectric.annotation.Config
 *
 * @RunWith(RobolectricTestRunner::class)
 * @Config(sdk =)
 * class SettingsFragmentTest {
 *
 *     private lateinit var viewModel: SettingsViewModel
 *     private lateinit var navigator: Navigator
 *     private lateinit var settingsStateFlow: MutableStateFlow<PrimitiveTestSettingsPairModel?>
 *
 *     @Before
 *     fun setUp() {
 *         stopKoin() // На случай, если Application-класс проекта уже запустил Koin
 *
 *         settingsStateFlow = MutableStateFlow(null)
 *         viewModel = mockk(relaxed = true) {
 *             every { primitiveTestSettingsPairModel } returns settingsStateFlow
 *         }
 *         navigator = mockk(relaxed = true)
 *
 *         val testModule = module {
 *             viewModel { viewModel }
 *             single { navigator }
 *         }
 *
 *         startKoin {
 *             modules(testModule)
 *         }
 *     }
 *
 *     @After
 *     fun tearDown() {
 *         stopKoin()
 *     }
 *
 *     private fun launchFragment(
 *         categoryId: Int = 1,
 *         initialState: Lifecycle.State = Lifecycle.State.RESUMED
 *     ): FragmentScenario<SettingsFragment> {
 *         val args: Bundle = bundleOf("categoryId" to categoryId)
 *         return launchFragmentInContainer<SettingsFragment>(
 *             fragmentArgs = args,
 *             themeResId = com.google.android.material.R.style.Theme_MaterialComponents_DayNight_NoActionBar,
 *             initialState = initialState
 *         )
 *     }
 *
 *     private fun createDefaultModel(
 *         operationType: PrimitiveMathOperationType = PrimitiveMathOperationType.ADDITION,
 *         extraFieldList: List<Pair<Int, Boolean>> = listOf(10 to true, 20 to false)
 *     ): PrimitiveTestSettingsPairModel {
 *         return PrimitiveTestSettingsPairModel(
 *             primitiveMathOperationType = operationType,
 *             testTasksNumberPairList = listOf(5 to false, 10 to true, 15 to false),
 *             testTaskTimePairList = listOf(30 to true, 60 to false),
 *             testTaskComplexityCodesPairList = listOf(
 *                 GENERAL_TEST_LIGHT_COMPLEXITY_CODE to false,
 *                 GENERAL_TEST_NORMAL_COMPLEXITY_CODE to true,
 *                 GENERAL_TEST_MIDDLE_COMPLEXITY_CODE to false,
 *                 GENERAL_TEST_HARD_COMPLEXITY_CODE to false
 *             ),
 *             extraFieldNumbersList = extraFieldList
 *         )
 *     }
 *
 *     @Test
 *     fun `onViewCreated loads settings when savedInstanceState is null`() {
 *         launchFragment(categoryId = 42)
 *
 *         verify(exactly = 1) { viewModel.loadSettings(42) }
 *     }
 *
 *     @Test
 *     fun `recreate fragment does not reload settings`() {
 *         val scenario = launchFragment(categoryId = 42)
 *         verify(exactly = 1) { viewModel.loadSettings(42) }
 *
 *         // Имитация пересоздания при повороте экрана (savedInstanceState != null)
 *         scenario.recreate()
 *
 *         verify(exactly = 1) { viewModel.loadSettings(42) }
 *     }
 *
 *     @Test
 *     fun `renderData populates task number and task time chip groups with correct selection`() {
 *         launchFragment()
 *         settingsStateFlow.value = createDefaultModel()
 *
 *         // Проверка количества задач (5 - не выбран, 10 - выбран)
 *         onView(allOf(withText("5"), withTagValue(`is`(5 as Any)))).check(matches(isNotChecked()))
 *         onView(allOf(withText("10"), withTagValue(`is`(10 as Any)))).check(matches(isChecked()))
 *
 *         // Проверка времени (30 - выбран, 60 - не выбран)
 *         onView(allOf(withText("30"), withTagValue(`is`(30 as Any)))).check(matches(isChecked()))
 *         onView(allOf(withText("60"), withTagValue(`is`(60 as Any)))).check(matches(isNotChecked()))
 *     }
 *
 *     @Test
 *     fun `renderData maps complexity codes to string resources`() {
 *         val scenario = launchFragment()
 *         settingsStateFlow.value = createDefaultModel()
 *
 *         scenario.onFragment { fragment ->
 *             val expectedLight = fragment.getString(ru.profitsw2000.core.R.string.light_complexity_task_settings_text)
 *             val expectedNormal = fragment.getString(ru.profitsw2000.core.R.string.normal_complexity_task_settings_text)
 *
 *             onView(withText(expectedLight)).check(matches(isNotChecked()))
 *             onView(withText(expectedNormal)).check(matches(isChecked()))
 *         }
 *     }
 *
 *     @Test
 *     fun `renderData shows extra field card and sets title for each operation type`() {
 *         launchFragment()
 *
 *         val expectedTitles = mapOf(
 *             PrimitiveMathOperationType.ADDITION to "Сумма до:",
 *             PrimitiveMathOperationType.SUBTRACTION to "Вычитаемое до:",
 *             PrimitiveMathOperationType.MULTIPLICATION to "Произведение до:",
 *             PrimitiveMathOperationType.DIVISION to "Делимое до:"
 *         )
 *
 *         expectedTitles.forEach { (operationType, expectedTitle) ->
 *             settingsStateFlow.value = createDefaultModel(
 *                 operationType = operationType,
 *                 extraFieldList = listOf(10 to true, 20 to false)
 *             )
 *
 *             onView(withId(R.id.primitive_test_extra_field_settings_card))
 *                 .check(matches(isDisplayed()))
 *             onView(withId(R.id.test_extra_field_title_text_view))
 *                 .check(matches(withText(expectedTitle)))
 *         }
 *     }
 *
 *     @Test
 *     fun `renderData keeps extra field card hidden when extraFieldNumbersList is empty`() {
 *         launchFragment()
 *         settingsStateFlow.value = createDefaultModel(extraFieldList = emptyList())
 *
 *         onView(withId(R.id.primitive_test_extra_field_settings_card))
 *             .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)))
 *     }
 *
 *     @Test
 *     fun `clicking chips triggers corresponding viewModel update methods`() {
 *         val scenario = launchFragment()
 *         settingsStateFlow.value = createDefaultModel()
 *
 *         // Клик по чипу количества задач (5)
 *         onView(allOf(withText("5"), withTagValue(`is`(5 as Any)))).perform(click())
 *         verify(exactly = 1) { viewModel.updateTestTasksNumber(5) }
 *
 *         // Клик по чипу времени (60)
 *         onView(allOf(withText("60"), withTagValue(`is`(60 as Any)))).perform(click())
 *         verify(exactly = 1) { viewModel.updateTaskTime(60) }
 *
 *         // Клик по чипу сложности (HARD)
 *         scenario.onFragment { fragment ->
 *             val hardText = fragment.getString(ru.profitsw2000.core.R.string.hard_complexity_task_settings_text)
 *             onView(withText(hardText)).perform(click())
 *         }
 *         verify(exactly = 1) { viewModel.updateTestComplexityCode(GENERAL_TEST_HARD_COMPLEXITY_CODE) }
 *
 *         // Клик по чипу дополнительного поля (20)
 *         onView(allOf(withText("20"), withTagValue(`is`(20 as Any)))).perform(click())
 *         verify(exactly = 1) { viewModel.updateExtraFieldNumber(20) }
 *     }
 *
 *     @Test
 *     fun `updating selection without changing list items updates chip checked state without recreating views`() {
 *         val scenario = launchFragment()
 *         settingsStateFlow.value = createDefaultModel()
 *
 *         var initialFirstChipId = View.NO_ID
 *         scenario.onFragment { fragment ->
 *             val chipGroup = fragment.requireView().findViewById<ChipGroup>(R.id.tasks_number_chip_group)
 *             initialFirstChipId = chipGroup.children.filterIsInstance<Chip>().first().id
 *         }
 *
 *         // Обновляем только состояние выбора (isSelected), не меняя сами числа
 *         settingsStateFlow.value = createDefaultModel().copy(
 *             testTasksNumberPairList = listOf(5 to true, 10 to false, 15 to false)
 *         )
 *
 *         scenario.onFragment { fragment ->
 *             val chipGroup = fragment.requireView().findViewById<ChipGroup>(R.id.tasks_number_chip_group)
 *             val updatedFirstChip = chipGroup.children.filterIsInstance<Chip>().first()
 *             // ID должен остаться прежним (ветка else в populateChipGroup)
 *             assertEquals(initialFirstChipId, updatedFirstChip.id)
 *         }
 *
 *         onView(allOf(withText("5"), withTagValue(`is`(5 as Any)))).check(matches(isChecked()))
 *         onView(allOf(withText("10"), withTagValue(`is`(10 as Any)))).check(matches(isNotChecked()))
 *     }
 *
 *     @Test
 *     fun `clicking applySettingsButton writes settings and navigates up`() {
 *         launchFragment()
 *
 *         onView(withId(R.id.apply_settings_button)).perform(click())
 *
 *         verify(exactly = 1) {
 *             viewModel.writeTestSettings()
 *             navigator.navigateUp()
 *         }
 *     }
 * }
 *
 */