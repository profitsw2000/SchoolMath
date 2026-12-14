package ru.profitsw2000.simpletestsscreen.presentation.view

import android.app.Application
import android.view.View
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.ViewAssertion
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.hamcrest.Matcher
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import ru.profitsw2000.navigator.Navigator
import ru.profitsw2000.simpletestsscreen.R
import ru.profitsw2000.simpletestsscreen.data.domain.model.PrimitiveTestResultUiModel
import ru.profitsw2000.simpletestsscreen.presentation.viewmodel.SimpleTestViewModel
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class SimpleTestResultFragmentTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var simpleTestViewModel: SimpleTestViewModel
    private lateinit var navigator: Navigator

    private val resultStateFlow = MutableStateFlow<PrimitiveTestResultUiModel?>(null)
    private val isExpandedFlow = MutableStateFlow(false)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        simpleTestViewModel = mockk()
        navigator = mockk()

        every { simpleTestViewModel.primitiveTestResultStateFlow } returns resultStateFlow
        every { simpleTestViewModel.taskDetailsIsExpandedFlow } returns isExpandedFlow

        stopKoin()
        startKoin {
            modules(
                module {
                    viewModel { simpleTestViewModel }
                    single { navigator }
                }
            )
        }
    }

    @After
    fun tearDown() {
        stopKoin()
        Dispatchers.resetMain()
    }

    @Test
    fun `корректное отображение данных с результатом`() {
        val taskList = listOf(
            "2 + 2 = 5",
            "1 + 2 = 5",
            "2 + 4 = 5",
            "5 + 5 = 10",
            "1 + 2 = 3"
        )
        val taskTimeList = listOf(
            "0:05",
            "0:09",
            "0:12",
            "1:03",
            "0:34"
        )
        val mockResult = PrimitiveTestResultUiModel(
            testDate = "14.12.2026",
            testTime = "15:29",
            testTotalTaskNumber = "10",
            testRightAnswersNumber = "9",
            testAssessment = "4",
            testTotalTimeExecution = "3:05",
            testComplexityLevel = 3,
            taskTime = "0:10",
            extraFieldNumber = 10,
            taskList = taskList,
            taskTimeExecutionList = taskTimeList
        )
        resultStateFlow.value = mockResult

        launchFragmentInContainer<SimpleTestResultFragment>(
            themeResId = ru.profitsw2000.core.R.style.Theme_SchoolMath
        )

        onView(withId(R.id.test_date_text_view)).check(matches(withText("14.12.2026")))
        onView(withId(R.id.test_time_text_view)).check(matches(withText("15:29")))
        onView(withId(R.id.total_tasks_number_text_view)).check(matches(withText("10")))
        onView(withId(R.id.right_answer_tasks_number_text_view)).check(matches(withText("9")))
        onView(withId(R.id.test_assessment_text_view)).check(matches(withText("4")))
        onView(withId(R.id.test_exec_time_text_view)).check(matches(withText("3:05")))
        onView(withId(R.id.test_complexity_level_text_view)).check(matches(withText("Средний")))
        onView(withId(R.id.extra_field_title_text_view)).check(matches(withText("До 10")))

        isExpandedFlow.value = true

        onView(withText("2 + 2 = 5"))
            .check(matches(isDisplayed()))
        onView(withText("0:05"))
            .check(matches(isDisplayed()))
        onView(withText("1 + 2 = 5"))
            .perform(scrollTo())
            .check(matches(isDisplayed()))
        onView(withText("0:09"))
            .perform(scrollTo())
            .check(matches(isDisplayed()))
        onView(withText("2 + 4 = 5"))
            .perform(scrollTo())
            .check(matches(isDisplayed()))
        onView(withText("0:12"))
            .perform(scrollTo())
            .check(matches(isDisplayed()))
        onView(withText("5 + 5 = 10"))
            .perform(scrollTo())
            .check(matches(isDisplayed()))
        onView(withText("1:03"))
            .perform(scrollTo())
            .check(matches(isDisplayed()))
        onView(withText("1 + 2 = 3"))
            .perform(scrollTo())
            .check(matches(isDisplayed()))
        onView(withText("0:34"))
            .perform(scrollTo())
            .check(matches(isDisplayed()))
    }

    @Test
    fun `нажатие на иконку со стрелкой меняет видимость и вызывает соответствующую функцию во вью модели`() {
        every { simpleTestViewModel.showHideDetails() } answers {
            isExpandedFlow.value = !isExpandedFlow.value
        }

        launchFragmentInContainer<SimpleTestResultFragment>(
            themeResId = ru.profitsw2000.core.R.style.Theme_SchoolMath
        )

        // Изначально детали скрыты (isExpandedFlow = false)
        onView(withId(R.id.more_details_image_view))
            .check(withRotation(0f))
        onView(withId(R.id.task_details_linear_layout))
            .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)))

        // Нажимаем на иконку раскрытия
        onView(withId(R.id.more_details_image_view))
            .perform(scrollTo(), clickDirectly())
        // Даем анимации поворота завершиться в Robolectric
        ShadowLooper.idleMainLooper(300, TimeUnit.MILLISECONDS)

        verify(exactly = 1) { simpleTestViewModel.showHideDetails() }
        onView(withId(R.id.more_details_image_view))
            .check(withRotation(180f))
        onView(withId(R.id.task_details_linear_layout))
            .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)))

        // Нажимаем повторно, чтобы скрыть
        onView(withId(R.id.more_details_image_view))
            .perform(scrollTo(), clickDirectly())
        onView(withId(R.id.more_details_image_view))
            .check(withRotation(0f))
        ShadowLooper.idleMainLooper(300, TimeUnit.MILLISECONDS)

        verify(exactly = 2) { simpleTestViewModel.showHideDetails() }
        onView(withId(R.id.task_details_linear_layout))
            .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)))
    }

    @Test
    fun `нажатие кнопки выйти вызывает диалог и происходит вызов соответствующей функции в навигаторе`() {
        every { navigator.returnToCategoryDetails() } just Runs

        launchFragmentInContainer<SimpleTestResultFragment>(
            themeResId = ru.profitsw2000.core.R.style.Theme_SchoolMath
        )

        onView(withId(R.id.exit_tests_button))
            .perform(scrollTo(), click())

        // Проверяем отображение заголовка и текста диалога
        onView(withText(R.string.exit_dialog_title))
            .inRoot(isDialog())
            .check(matches(isDisplayed()))
        onView(withText(R.string.exit_dialog_message_text))
            .inRoot(isDialog())
            .check(matches(isDisplayed()))

        // Подтверждаем выход
        onView(withText(R.string.dialog_positive_button_text))
            .inRoot(isDialog())
            .perform(click())

        verify(exactly = 1) { navigator.returnToCategoryDetails() }
    }

    @Test
    fun `нажатие кнопки НОВЫЙ ТЕСТ вызывает диалог и происходит вызов соответствующей функции в навигаторе`() {
        every { navigator.navigateUp() } just Runs

        launchFragmentInContainer<SimpleTestResultFragment>(
            themeResId = ru.profitsw2000.core.R.style.Theme_SchoolMath
        )

        onView(withId(R.id.new_test_button))
            .perform(scrollTo(), click())

        // Проверяем отображение заголовка и текста диалога
        onView(withText(R.string.new_test_dialog_title))
            .inRoot(isDialog())
            .check(matches(isDisplayed()))
        onView(withText(R.string.new_test_dialog_message_text))
            .inRoot(isDialog())
            .check(matches(isDisplayed()))

        // Подтверждаем запуск нового теста
        onView(withText(R.string.dialog_positive_button_text))
            .inRoot(isDialog())
            .perform(click())

        verify(exactly = 1) { navigator.navigateUp() }
    }

    @Test
    fun `нажатие кнопки НАЗАД вызывает диалог и происходит вызов соответствующей функции в навигаторе`() {
        every { navigator.returnToCategoryDetails() } just Runs

        val scenario = launchFragmentInContainer<SimpleTestResultFragment>(
            themeResId = ru.profitsw2000.core.R.style.Theme_SchoolMath
        )

        scenario.onFragment { fragment ->
            fragment.requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        onView(withText(R.string.exit_dialog_title))
            .inRoot(isDialog())
            .check(matches(isDisplayed()))

        onView(withText(R.string.dialog_positive_button_text))
            .inRoot(isDialog())
            .perform(click())

        verify(exactly = 1) { navigator.returnToCategoryDetails() }
    }

    @Test
    fun `нажатие кнопки НЕТ в диалоге оставляет пользователя на том же экране`() {
        launchFragmentInContainer<SimpleTestResultFragment>(
            themeResId = ru.profitsw2000.core.R.style.Theme_SchoolMath
        )

        onView(withId(R.id.exit_tests_button))
            .perform(scrollTo(), click())

        onView(withText(R.string.dialog_negative_button_text))
            .inRoot(isDialog())
            .perform(click())

        // Диалог закрылся, элементы фрагмента по-прежнему отображаются, навигация не вызывалась
        onView(withText(R.string.exit_dialog_title)).check(doesNotExist())
        onView(withId(R.id.exit_tests_button)).check(matches(isDisplayed()))
        verify(exactly = 0) { navigator.returnToCategoryDetails() }
        verify(exactly = 0) { navigator.navigateUp() }
    }

    private fun clickDirectly(): ViewAction = object : ViewAction {
        override fun getConstraints(): Matcher<View> = isDisplayed()
        override fun getDescription(): String = "perform direct click"
        override fun perform(uiController: UiController, view: View) {
            view.performClick()
        }
    }

    private fun withRotation(expectedRotation: Float): ViewAssertion {
        return ViewAssertion { view, noViewFoundException ->
            if (noViewFoundException != null) throw noViewFoundException
            assertEquals(expectedRotation, view.rotation, 0.01f)
        }
    }



}