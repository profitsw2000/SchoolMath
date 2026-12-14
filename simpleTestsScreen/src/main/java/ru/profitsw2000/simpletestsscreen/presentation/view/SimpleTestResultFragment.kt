package ru.profitsw2000.simpletestsscreen.presentation.view

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.navigation.koinNavGraphViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import ru.profitsw2000.core.utils.GENERAL_TEST_HARD_COMPLEXITY_CODE
import ru.profitsw2000.core.utils.GENERAL_TEST_LIGHT_COMPLEXITY_CODE
import ru.profitsw2000.core.utils.GENERAL_TEST_MIDDLE_COMPLEXITY_CODE
import ru.profitsw2000.core.utils.GENERAL_TEST_NORMAL_COMPLEXITY_CODE
import ru.profitsw2000.navigator.Navigator
import ru.profitsw2000.simpletestsscreen.R
import ru.profitsw2000.simpletestsscreen.data.domain.model.PrimitiveTestResultUiModel
import ru.profitsw2000.simpletestsscreen.databinding.FragmentSimpleTestResultBinding
import ru.profitsw2000.simpletestsscreen.databinding.TaskDetailsItemBinding
import ru.profitsw2000.simpletestsscreen.presentation.viewmodel.SimpleTestViewModel

class SimpleTestResultFragment : Fragment() {

    private var _binding: FragmentSimpleTestResultBinding? = null
    private val binding
        get() = _binding!!
    private val simpleTestViewModel: SimpleTestViewModel by viewModel()
    private val navigator: Navigator by inject()
    private lateinit var backCallback: OnBackPressedCallback

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentSimpleTestResultBinding.bind(inflater.inflate(R.layout.fragment_simple_test_result, container, false))
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?){
        super.onViewCreated(view, savedInstanceState)
        initViews()
        observeFlows()
    }

    private fun initViews() {
        initExpandDetailsImageView()
        initExitButton()
        initNewTestButton()
    }

    private fun observeFlows() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                simpleTestViewModel.primitiveTestResultStateFlow.collect { testResultUiState ->
                    renderData(testResultUiState)
                }
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                simpleTestViewModel.taskDetailsIsExpandedFlow.collect { isExpanded ->
                    renderTaskDetailsData(isExpanded)
                }
            }
        }
    }

    private fun initExpandDetailsImageView() = with(binding) {
        moreDetailsImageView.setOnClickListener {
            simpleTestViewModel.showHideDetails()
        }
    }

    private fun initExitButton() = with(binding) {
        exitTestsButton.setOnClickListener {
            showDialog(
                getString(R.string.exit_dialog_title),
                getString(R.string.exit_dialog_message_text),
                { navigator.returnToCategoryDetails() }
            )
        }
    }

    private fun initNewTestButton() = with(binding) {
        newTestButton.setOnClickListener {
            showDialog(
                getString(R.string.new_test_dialog_title),
                getString(R.string.new_test_dialog_message_text),
                {
                    backCallback.isEnabled = false
                    navigator.navigateUp()
                }
            )
        }
    }

    private fun renderData(result: PrimitiveTestResultUiModel?) {
        result?.let {
            populateMainViews(it)
            populateTaskDetails(it.taskList, it.taskTimeExecutionList)
        }
    }

    private fun renderTaskDetailsData(isExpanded: Boolean) = with(binding) {
        moreDetailsImageView.animate()
                 .rotation(if (isExpanded) 180f else 0f)
                 .setDuration(250)
                 .start()
        taskDetailsLinearLayout.visibility = if (isExpanded) View.VISIBLE else View.GONE
    }

    private fun populateTaskDetails(taskList: List<String>, timeExecList: List<String>) {
        val container = binding.taskDetailsLinearLayout

        // 1. Очищаем старые View, чтобы они не дублировались при перерисовке
        container.removeAllViews()

        val inflater = LayoutInflater.from(requireContext())

        // 2. Проходим по спискам (zip безопасно объединяет два списка по минимальной длине)
        taskList.zip(timeExecList).forEach { (task, time) ->
            // "Надуваем" XML-макет через сгенерированный Binding
            val itemBinding = TaskDetailsItemBinding.inflate(inflater, container, false)

            // Заполняем данными
            itemBinding.taskTextView.text = task
            itemBinding.taskTimeExecTextView.text = time

            // 3. Добавляем готовый LinearLayout в контейнер
            container.addView(itemBinding.root)
        }
    }


    private fun populateMainViews(result: PrimitiveTestResultUiModel) = with(binding) {
        testDateTextView.text = result.testDate
        testTimeTextView.text = result.testTime
        totalTasksNumberTextView.text = result.testTotalTaskNumber
        rightAnswerTasksNumberTextView.text = result.testRightAnswersNumber
        testAssessmentTextView.text = result.testAssessment
        testExecTimeTextView.text = result.testTotalTimeExecution
        testComplexityLevelTextView.text = getTestComplexityString(result.testComplexityLevel)
        result.extraFieldNumber.let {
            extraFieldTitleTextView.text = it.toString()
            extraFieldTitleTextView.visibility = View.VISIBLE
        }
    }

    private fun getTestComplexityString(complexityCode: Int): String {
        return when(complexityCode) {
            GENERAL_TEST_LIGHT_COMPLEXITY_CODE -> resources.getString(ru.profitsw2000.core.R.string.light_complexity_task_settings_text)
            GENERAL_TEST_NORMAL_COMPLEXITY_CODE -> resources.getString(ru.profitsw2000.core.R.string.normal_complexity_task_settings_text)
            GENERAL_TEST_MIDDLE_COMPLEXITY_CODE -> resources.getString(ru.profitsw2000.core.R.string.middle_complexity_task_settings_text)
            GENERAL_TEST_HARD_COMPLEXITY_CODE -> resources.getString(ru.profitsw2000.core.R.string.hard_complexity_task_settings_text)
            else -> resources.getString(ru.profitsw2000.core.R.string.light_complexity_task_settings_text)
        }
    }

    private fun systemBackPressSettings() {
        backCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showDialog(
                    getString(R.string.exit_dialog_title),
                    getString(R.string.exit_dialog_message_text),
                    { navigator.returnToCategoryDetails() }
                )
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            backCallback
        )
    }

    private fun showDialog(
        title: String,
        message: String,
        navigation: () -> Unit
    ) {
        MaterialAlertDialogBuilder(requireActivity())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(getString(R.string.dialog_positive_button_text)) { _, _ ->
                navigation.invoke()
            }
            .setNegativeButton(getString(R.string.dialog_negative_button_text)) { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

}

/**
 * var isExpanded = false
 *
 * headerLayout.setOnClickListener {
 *     isExpanded = !isExpanded
 *
 *     // 1. Плавный поворот иконки на 180 градусов
 *     ivArrow.animate()
 *         .rotation(if (isExpanded) 180f else 0f)
 *         .setDuration(250)
 *         .start()
 *
 *     // 2. Показ или скрытие блока с информацией
 *     contentLayout.visibility = if (isExpanded) View.VISIBLE else View.GONE
 * }
 *
 */