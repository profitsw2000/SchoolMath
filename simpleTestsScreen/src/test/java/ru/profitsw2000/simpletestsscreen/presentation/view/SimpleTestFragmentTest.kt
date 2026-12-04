package ru.profitsw2000.simpletestsscreen.presentation.view

import android.content.Context
import android.os.Bundle
import android.os.Looper
import android.view.inputmethod.InputMethodManager
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.hasFocus
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ibm.icu.impl.locale.KeyTypeData
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.not
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext.startKoin
import org.koin.core.context.GlobalContext.stopKoin
import org.koin.dsl.module
import org.robolectric.Shadows
import org.robolectric.Shadows.shadowOf
import ru.profitsw2000.core.R
import ru.profitsw2000.core.utils.ADDITION_CATEGORY_CODE
import ru.profitsw2000.core.utils.PrimitiveMathOperationType
import ru.profitsw2000.navigator.Navigator
import ru.profitsw2000.simpletestsscreen.data.domain.model.PrimitiveTestUiStateModel
import ru.profitsw2000.simpletestsscreen.presentation.viewmodel.SimpleTestViewModel
import ru.profitsw2000.simpletestsscreen.utils.CustomMatcher

@RunWith(AndroidJUnit4::class)
class SimpleTestFragmentTest {

    private lateinit var uiStateFlow: MutableStateFlow<PrimitiveTestUiStateModel>
    private val mockViewModel: SimpleTestViewModel = mockk(relaxed = true)
    private val mockNavigator: Navigator = mockk(relaxed = true)

    @Before
    fun setUp() {
        uiStateFlow = MutableStateFlow(PrimitiveTestUiStateModel())
        every { mockViewModel.primitiveTestUiStateFlow } returns uiStateFlow

        stopKoin()
        startKoin {
            modules(
                module {
                    single { mockViewModel }
                    single { mockNavigator }
                }
            )
        }
    }

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun ` в onViewCreated запускается тест с выбранной категорией`() {
        val args = Bundle().apply { putInt("categoryId", ADDITION_CATEGORY_CODE) }

        launchFragmentInContainer<SimpleTestFragment>(
            fragmentArgs = args,
            themeResId = R.style.Theme_SchoolMath
        )

        verify(exactly = 1) {
            mockViewModel.startTest(PrimitiveMathOperationType.ADDITION)
        }
    }

    @Test
    fun `отображение данных теста с количеством секунд менее 10`() {
        val customMatcher = CustomMatcher()
        val args = Bundle().apply { putInt("categoryId", ADDITION_CATEGORY_CODE) }
        launchFragmentInContainer<SimpleTestFragment>(
            fragmentArgs = args,
            themeResId = R.style.Theme_SchoolMath
        )

        uiStateFlow.value = PrimitiveTestUiStateModel(
            taskNumber = 5,
            totalTaskNumber = 20,
            taskTime = 65, // 1 мин 5 сек
            totalTaskTime = 120, // 2 мин 0 сек
            firstOperand = 15,
            secondOperand = 27,
            primitiveMathOperationType = PrimitiveMathOperationType.MULTIPLICATION,
            testIsCompleted = false,
            testSettingsIsLoaded = true
        )

// Проверяем отображение операндов и знака
        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.test_number_linear_progress_indicator))
            .check(
                matches(
                    allOf(
                        customMatcher.withMax(20),
                        customMatcher.withProgress(5)
                    )
                )
            )
        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.task_counter_text_view))
            .check(matches(withText("5/20")))
        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.task_time_linear_progress_indicator))
            .check(
                matches(
                    allOf(
                        customMatcher.withMax(120),
                        customMatcher.withProgress(65)
                    )
                )
            )
        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.task_timer_text_view))
            .check(
                matches(withText("1:05/2:00"))
            )
        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.first_operand_text_view))
            .check(matches(withText("15")))
        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.second_operator_text_view))
            .check(matches(withText("27")))
        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.primitive_math_operation_sign_text_view))
            .check(matches(withText("x")))
    }

    @Test
    fun `отображение данных теста с количеством секунд более 10`() {
        val customMatcher = CustomMatcher()
        val args = Bundle().apply { putInt("categoryId", ADDITION_CATEGORY_CODE) }
        launchFragmentInContainer<SimpleTestFragment>(
            fragmentArgs = args,
            themeResId = R.style.Theme_SchoolMath
        )

        uiStateFlow.value = PrimitiveTestUiStateModel(
            taskNumber = 5,
            totalTaskNumber = 20,
            taskTime = 11, // 1 мин 5 сек
            totalTaskTime = 20, // 2 мин 0 сек
            firstOperand = 15,
            secondOperand = 27,
            primitiveMathOperationType = PrimitiveMathOperationType.MULTIPLICATION,
            testIsCompleted = false,
            testSettingsIsLoaded = true
        )

// Проверяем отображение операндов и знака
        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.test_number_linear_progress_indicator))
            .check(
                matches(
                    allOf(
                        customMatcher.withMax(20),
                        customMatcher.withProgress(5)
                    )
                )
            )
        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.task_counter_text_view))
            .check(matches(withText("5/20")))
        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.task_time_linear_progress_indicator))
            .check(
                matches(
                    allOf(
                        customMatcher.withMax(20),
                        customMatcher.withProgress(11)
                    )
                )
            )
        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.task_timer_text_view))
            .check(
                matches(withText("0:11/0:20"))
            )
        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.first_operand_text_view))
            .check(matches(withText("15")))
        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.second_operator_text_view))
            .check(matches(withText("27")))
        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.primitive_math_operation_sign_text_view))
            .check(matches(withText("x")))
    }

    @Test
    fun `вью модель принимает введённый в поле ответ и поле очищается, а клава убирается`() {
        val customMatcher = CustomMatcher()
        val args = Bundle().apply { putInt("categoryId", ADDITION_CATEGORY_CODE) }
        val scenario = launchFragmentInContainer<SimpleTestFragment>(
            fragmentArgs = args,
            themeResId = R.style.Theme_SchoolMath
        )
        val context = ApplicationProvider.getApplicationContext<Context>()
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val shadowImm = shadowOf(imm)

        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.task_answer_edit_text))
            .perform(typeText("42"), closeSoftKeyboard())
        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.submit_answer_button))
            .perform(click())

        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.task_answer_edit_text))
            .check(matches(withText("")))
            .check(matches(not(hasFocus())))
        assertFalse("Keyboard should be hidden after clearing", shadowImm.isSoftInputVisible)

        verify(exactly = 1) { mockViewModel.appendAnswerResult(42) }
        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.task_answer_edit_text))
            .check(matches(customMatcher.withBackgroundDrawable(ru.profitsw2000.simpletestsscreen.R.drawable.answer_input_background)))

        scenario.onFragment { fragment ->
            val insets = ViewCompat.getRootWindowInsets(fragment.requireActivity().window.decorView)
            val isImeVisible = insets?.isVisible(WindowInsetsCompat.Type.ime()) ?: false
            assertFalse("WindowInsets IME visibility should be false", isImeVisible)
        }
        scenario.close()
    }

    @Test
    fun `ответ с пустым полем ввода`() {
        val customMatcher = CustomMatcher()
        val args = Bundle().apply { putInt("categoryId", ADDITION_CATEGORY_CODE) }
        launchFragmentInContainer<SimpleTestFragment>(
            fragmentArgs = args,
            themeResId = R.style.Theme_SchoolMath
        )

// Нажимаем кнопку при пустом поле ввода
        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.submit_answer_button))
            .perform(click())
        onView(withId(ru.profitsw2000.simpletestsscreen.R.id.task_answer_edit_text))
            .check(matches(customMatcher.withBackgroundDrawable(ru.profitsw2000.simpletestsscreen.R.drawable.answer_input_error_background)))


        verify(exactly = 0) { mockViewModel.appendAnswerResult(any()) }
    }

    @Test
    fun `при завершении теста переход на другой фрагмент`() {
        val args = Bundle().apply { putInt("categoryId", ADDITION_CATEGORY_CODE) }
        launchFragmentInContainer<SimpleTestFragment>(
            fragmentArgs = args,
            themeResId = R.style.Theme_SchoolMath
        )

        uiStateFlow.value = PrimitiveTestUiStateModel(
            testIsCompleted = true,
            testSettingsIsLoaded = true
        )

        verify(exactly = 1) { mockNavigator.navigateUp() }
    }

    @Test
    fun `реакция на нажатие кнопки назад`() {
        val args = Bundle().apply { putInt("categoryId", ADDITION_CATEGORY_CODE) }
        val scenario = launchFragmentInContainer<SimpleTestFragment>(
            fragmentArgs = args,
            themeResId = R.style.Theme_SchoolMath
        )
        scenario.onFragment { fragment ->
            fragment.requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle()

/*        pressBack()
        shadowOf(Looper.getMainLooper()).idle()*/

// Проверяем наличие диалога и нажимаем "Да"
        onView(withText(ru.profitsw2000.simpletestsscreen.R.string.primitive_test_interruption_dialog_title))
            .inRoot(isDialog())
            .check(matches(isDisplayed()))

        onView(withText(ru.profitsw2000.simpletestsscreen.R.string.dialog_positive_button_text))
            .inRoot(isDialog())
            .perform(click())

        verify(exactly = 1) { mockNavigator.navigateUp() }
    }

}

/**
package your.package.name

import android.os.Bundle
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

@RunWith(AndroidJUnit4::class)
class SimpleTestFragmentTest {

private lateinit var uiStateFlow: MutableStateFlow<PrimitiveTestUiStateModel>
private val mockViewModel: SimpleTestViewModel = mockk(relaxed = true)
private val mockNavigator: Navigator = mockk(relaxed = true)

@Before
fun setUp() {
uiStateFlow = MutableStateFlow(PrimitiveTestUiStateModel()) // Укажите дефолтные параметры модели
every { mockViewModel.primitiveTestUiStateFlow } returns uiStateFlow

stopKoin()
startKoin {
modules(
module {
single { mockViewModel }
single { mockNavigator }
}
)
}
}

@After
fun tearDown() {
stopKoin()
}

@Test
fun `onViewCreated starts test with mapped operation type`() {
val args = Bundle().apply { putInt("categoryId", SUBTRACTION_CATEGORY_CODE) }

launchFragmentInContainer<SimpleTestFragment>(
fragmentArgs = args,
themeResId = R.style.Theme_YourApp
)

verify(exactly = 1) {
mockViewModel.startTest(PrimitiveMathOperationType.SUBTRACTION)
}
}

@Test
fun `uiState updates render task data and progress correctly`() {
val args = Bundle().apply { putInt("categoryId", ADDITION_CATEGORY_CODE) }
launchFragmentInContainer<SimpleTestFragment>(
fragmentArgs = args,
themeResId = R.style.Theme_YourApp
)

// Эмитим новое состояние из ViewModel
uiStateFlow.value = PrimitiveTestUiStateModel(
taskNumber = 3,
totalTaskNumber = 10,
taskTime = 65, // 1 мин 5 сек
totalTaskTime = 120, // 2 мин 0 сек
firstOperand = 15,
secondOperand = 27,
primitiveMathOperationType = PrimitiveMathOperationType.MULTIPLICATION,
testIsCompleted = false,
testSettingsIsLoaded = true
)

// Проверяем отображение операндов и знака
onView(withId(R.id.firstOperandTextView)).check(matches(withText("15")))
onView(withId(R.id.secondOperatorTextView)).check(matches(withText("27")))
onView(withId(R.id.primitiveMathOperationSignTextView)).check(matches(withText("x")))
}

@Test
fun `submit valid answer calls appendAnswerResult on ViewModel`() {
val args = Bundle().apply { putInt("categoryId", ADDITION_CATEGORY_CODE) }
launchFragmentInContainer<SimpleTestFragment>(
fragmentArgs = args,
themeResId = R.style.Theme_YourApp
)

// Вводим корректный ответ и жмем кнопку
onView(withId(R.id.taskAnswerEditText)).perform(typeText("42"), closeSoftKeyboard())
onView(withId(R.id.submitAnswerButton)).perform(click())

verify(exactly = 1) { mockViewModel.appendAnswerResult(42) }
}

@Test
fun `submit empty or invalid answer does not call ViewModel`() {
val args = Bundle().apply { putInt("categoryId", ADDITION_CATEGORY_CODE) }
launchFragmentInContainer<SimpleTestFragment>(
fragmentArgs = args,
themeResId = R.style.Theme_YourApp
)

// Нажимаем кнопку при пустом поле ввода
onView(withId(R.id.submitAnswerButton)).perform(click())

verify(exactly = 0) { mockViewModel.appendAnswerResult(any()) }
}

@Test
fun `when testIsCompleted and settingsLoaded navigates up`() {
val args = Bundle().apply { putInt("categoryId", ADDITION_CATEGORY_CODE) }
launchFragmentInContainer<SimpleTestFragment>(
fragmentArgs = args,
themeResId = R.style.Theme_YourApp
)

uiStateFlow.value = PrimitiveTestUiStateModel(
testIsCompleted = true,
testSettingsIsLoaded = true
)

verify(exactly = 1) { mockNavigator.navigateUp() }
}

@Test
fun `system back press shows dialog and positive button navigates up`() {
val args = Bundle().apply { putInt("categoryId", ADDITION_CATEGORY_CODE) }
launchFragmentInContainer<SimpleTestFragment>(
fragmentArgs = args,
themeResId = R.style.Theme_YourApp
)

pressBack()

// Проверяем наличие диалога и нажимаем "Да"
onView(withText(R.string.primitive_test_interruption_dialog_title))
.inRoot(isDialog())
.check(matches(isDisplayed()))

onView(withText(R.string.dialog_positive_button_text))
.inRoot(isDialog())
.perform(click())

verify(exactly = 1) { mockNavigator.navigateUp() }
}
}

 */