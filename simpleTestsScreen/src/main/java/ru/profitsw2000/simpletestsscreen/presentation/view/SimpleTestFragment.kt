package ru.profitsw2000.simpletestsscreen.presentation.view

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.activity.OnBackPressedCallback
import androidx.core.view.MenuProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.navigation.koinNavGraphViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import ru.profitsw2000.core.utils.ADDITION_CATEGORY_CODE
import ru.profitsw2000.core.utils.DIVISION_CATEGORY_CODE
import ru.profitsw2000.core.utils.MULTIPLICATION_CATEGORY_CODE
import ru.profitsw2000.core.utils.PrimitiveMathOperationType
import ru.profitsw2000.core.utils.SUBTRACTION_CATEGORY_CODE
import ru.profitsw2000.navigator.Navigator
import ru.profitsw2000.simpletestsscreen.R
import ru.profitsw2000.simpletestsscreen.data.domain.model.PrimitiveTestUiStateModel
import ru.profitsw2000.simpletestsscreen.databinding.FragmentSimpleTestBinding
import ru.profitsw2000.simpletestsscreen.presentation.viewmodel.SimpleTestViewModel

class SimpleTestFragment : Fragment() {

    private lateinit var backCallback: OnBackPressedCallback
    private var _binding: FragmentSimpleTestBinding? = null
    private val binding
        get() = _binding!!
    private val simpleTestViewModel: SimpleTestViewModel by koinNavGraphViewModel(R.id.simple_test_graph)
    private val navigator: Navigator by inject()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding =
            FragmentSimpleTestBinding.bind(
                inflater.inflate(R.layout.fragment_simple_test, container, false)
            )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        backPressSettings()
        val categoryId = requireArguments().getInt("categoryId")
        simpleTestViewModel.startTest(
            getOperationTypeFromCategoryId(
                categoryId
            )
        )
        initViews()
        observeFlows()
    }

    private fun backPressSettings() {
        systemBackPressSettings()
        appBarArrowBackPressSettings()
    }

    private fun systemBackPressSettings() {
        backCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showTestInterruptionDialog()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            backCallback
        )
    }

    private fun appBarArrowBackPressSettings() {
        requireActivity().addMenuProvider(object : MenuProvider{
            override fun onCreateMenu(
                menu: Menu,
                menuInflater: MenuInflater
            ) {
                //Пусто, так как меню не меняем
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return if (menuItem.itemId == android.R.id.home) {
                    showTestInterruptionDialog()
                    true
                } else {
                    false
                }
            }

        }, viewLifecycleOwner, Lifecycle.State.RESUMED
        )
    }

    private fun showTestInterruptionDialog() {
        MaterialAlertDialogBuilder(requireActivity())
            .setTitle(getString(R.string.primitive_test_interruption_dialog_title))
            .setMessage(getString(R.string.primitive_test_interruption_dialog_message))
            .setPositiveButton(getString(R.string.dialog_positive_button_text)) { _, _ ->
                stopPrimitiveTestAndExit()
            }
            .setNegativeButton(getString(R.string.dialog_negative_button_text)) { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }

    private fun stopPrimitiveTestAndExit() {
        backCallback.isEnabled = false
        navigator.navigateUp()
    }

    private fun initViews() {
        initButton()
    }

    private fun observeFlows() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                simpleTestViewModel.primitiveTestUiStateFlow.collect { testUiStateModel ->
                    renderUiStateData(testUiStateModel)
                }
            }
        }
    }

    private fun renderUiStateData(state: PrimitiveTestUiStateModel) {
        populateViews(state)
        checkTestCompletion(state)
    }

    private fun checkTestCompletion(state: PrimitiveTestUiStateModel) {
        if (state.testIsCompleted && state.testSettingsIsLoaded) {
            Log.d("VVV", "checkTestCompletion: ")
            navigator.navigateToSimpleTestResultScreen()
        }
    }

    private fun populateViews(state: PrimitiveTestUiStateModel) {
        populateTaskNumber(state)
        populateTaskTime(state)
        populateTaskContent(state)
    }

    private fun populateTaskNumber(state: PrimitiveTestUiStateModel) {
        populateTaskNumberText(state.taskNumber, state.totalTaskNumber)
        populateTaskNumberProgressIndicator(state.taskNumber, state.totalTaskNumber)
    }

    private fun populateTaskNumberText(taskNumber: Int, totalTaskNumber: Int) = with(binding) {
        taskCounterTextView.text = resources.getString(R.string.test_task_counter_text, taskNumber, totalTaskNumber)
    }

    private fun populateTaskNumberProgressIndicator(taskNumber: Int, totalTaskNumber: Int) = with(binding) {
        testNumberLinearProgressIndicator.progress = taskNumber
        testNumberLinearProgressIndicator.max = totalTaskNumber
    }

    private fun populateTaskTime(state: PrimitiveTestUiStateModel) {
        populateTaskTimeText(state.taskTime, state.totalTaskTime)
        populateTaskTimeProgressIndicator(state.taskTime, state.totalTaskTime)
    }

    private fun populateTaskTimeText(taskTime: Int, totalTaskTime: Int) = with(binding) {
        taskTimerTextView.text = resources.getString(
            R.string.test_task_time_text,
            taskTime/60,
            taskTime.toSecondString(),
            totalTaskTime/60,
            totalTaskTime.toSecondString()
        )
    }

    private fun populateTaskTimeProgressIndicator(taskTime: Int, totalTaskTime: Int) = with(binding) {
        taskTimeLinearProgressIndicator.max = totalTaskTime
        taskTimeLinearProgressIndicator.progress = taskTime
    }

    private fun populateTaskContent(state: PrimitiveTestUiStateModel) = with(binding) {
        firstOperandTextView.text = state.firstOperand.toString()
        secondOperatorTextView.text = state.secondOperand.toString()
        primitiveMathOperationSignTextView.text = getOperationSign(state.primitiveMathOperationType)
    }

    private fun getOperationSign(primitiveMathOperationType: PrimitiveMathOperationType): String {
        return when(primitiveMathOperationType) {
            PrimitiveMathOperationType.ADDITION -> "+"
            PrimitiveMathOperationType.SUBTRACTION -> "-"
            PrimitiveMathOperationType.MULTIPLICATION -> "x"
            PrimitiveMathOperationType.DIVISION -> ":"
        }
    }

    private fun initButton() = with(binding) {

        submitAnswerButton.setOnClickListener {
            val answer = try {
                taskAnswerEditText.text.toString().toInt()
            } catch (_: Exception) {
                -1
            }

            if (answer < 0) {
                taskAnswerEditText.background = resources.getDrawable(R.drawable.answer_input_error_background)
            } else {
                clearEditText(taskAnswerEditText)
                simpleTestViewModel.appendAnswerResult(
                    answer
                )
            }
        }
    }

    private fun clearEditText(editText: EditText) {
        editText.background = resources.getDrawable(R.drawable.answer_input_background)
        editText.text.clear()
        editText.clearFocus()
        WindowCompat.getInsetsController(requireActivity().window, editText)
            .hide(WindowInsetsCompat.Type.ime())
    }

    private fun getOperationTypeFromCategoryId(categoryId: Int): PrimitiveMathOperationType {
        return when(categoryId) {
            ADDITION_CATEGORY_CODE -> PrimitiveMathOperationType.ADDITION
            SUBTRACTION_CATEGORY_CODE -> PrimitiveMathOperationType.SUBTRACTION
            MULTIPLICATION_CATEGORY_CODE -> PrimitiveMathOperationType.MULTIPLICATION
            DIVISION_CATEGORY_CODE -> PrimitiveMathOperationType.DIVISION
            else -> PrimitiveMathOperationType.ADDITION
        }
    }

    private fun Int.toSecondString(): String {
        return if (this%60 < 10) {
            "0${this%60}"
        } else {
            (this%60).toString()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}