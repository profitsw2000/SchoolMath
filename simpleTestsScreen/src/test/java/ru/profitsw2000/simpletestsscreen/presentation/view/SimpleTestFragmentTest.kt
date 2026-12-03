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