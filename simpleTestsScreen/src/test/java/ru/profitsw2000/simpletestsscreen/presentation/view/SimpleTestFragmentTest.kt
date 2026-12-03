package ru.profitsw2000.simpletestsscreen.presentation.view

import android.os.Bundle
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ibm.icu.impl.locale.KeyTypeData
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext.startKoin
import org.koin.core.context.GlobalContext.stopKoin
import org.koin.dsl.module
import ru.profitsw2000.core.R
import ru.profitsw2000.core.utils.ADDITION_CATEGORY_CODE
import ru.profitsw2000.core.utils.PrimitiveMathOperationType
import ru.profitsw2000.navigator.Navigator
import ru.profitsw2000.simpletestsscreen.data.domain.model.PrimitiveTestUiStateModel
import ru.profitsw2000.simpletestsscreen.presentation.viewmodel.SimpleTestViewModel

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