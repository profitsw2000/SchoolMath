package ru.profitsw2000.simpletestsscreen.presentation.view

import android.content.res.Resources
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
import java.util.TimerTask

class SimpleTestResultFragment : Fragment() {

    private var _binding: FragmentSimpleTestResultBinding? = null
    private val binding
        get() = _binding!!
    private val simpleTestViewModel: SimpleTestViewModel by koinNavGraphViewModel(R.id.simple_test_graph)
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
        systemBackPressSettings()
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
                    //backCallback.isEnabled = false
                    navigator.navigateUp()
                }
            )
        }
    }

    private fun renderData(result: PrimitiveTestResultUiModel?) {
        result?.let {
            populateMainViews(it)
            populateTaskDetails(it.taskList, it.taskTimeExecutionList, it.isCorrectTaskResultList)
        }
    }

    private fun renderTaskDetailsData(isExpanded: Boolean) = with(binding) {
        moreDetailsImageView.animate()
                 .rotation(if (isExpanded) 180f else 0f)
                 .setDuration(250)
                 .start()
        taskDetailsLinearLayout.visibility = if (isExpanded) View.VISIBLE else View.GONE
    }

    private fun populateTaskDetails(
        taskList: List<String>,
        timeExecList: List<String>,
        taskCorrectnessList: List<Boolean>
    ) {
        val container = binding.taskDetailsLinearLayout

        // 1. Очищаем старые View, чтобы они не дублировались при перерисовке
        container.removeAllViews()

        val inflater = LayoutInflater.from(requireContext())

        // 2. Проходим по спискам (zip безопасно объединяет два списка по минимальной длине)
        taskList.forEachIndexed { index, task ->
            // "Надуваем" XML-макет через сгенерированный Binding
            val itemBinding = TaskDetailsItemBinding.inflate(inflater, container, false)

            // Заполняем данными
            itemBinding.taskTextView.text = task
            itemBinding.taskTimeExecTextView.text = timeExecList[index]
            if (!taskCorrectnessList[index]) {
                itemBinding.taskTextView.setTextColor(resources.getColor(ru.profitsw2000.core.R.color.red))
                itemBinding.taskTimeExecTextView.setTextColor(resources.getColor(ru.profitsw2000.core.R.color.red))
            }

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
        testAssessmentTitleTextView.setTextColor(getAssessmentTextColor(result.testAssessment))
        testAssessmentTextView.setTextColor(getAssessmentTextColor(result.testAssessment))
        testExecTimeTextView.text = result.testTotalTimeExecution
        testComplexityLevelTextView.text = getTestComplexityString(result.testComplexityLevel)
        testComplexityLevelTextView.setTextColor(resources.getColor(ru.profitsw2000.core.R.color.emerald_green))
        result.extraFieldNumber?.let {
            extraFieldTitleTextView.text = resources.getString(ru.profitsw2000.core.R.string.primitive_test_extra_settings_limit_number, it)
            extraFieldTitleTextView.visibility = View.VISIBLE
        } ?: run { extraFieldTitleTextView.visibility = View.GONE }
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

    private fun getAssessmentTextColor(assessmentText: String): Int {
        return when(assessmentText) {
            "2" -> resources.getColor(ru.profitsw2000.core.R.color.red)
            "3" -> resources.getColor(ru.profitsw2000.core.R.color.royal_blue)
            "4" -> resources.getColor(ru.profitsw2000.core.R.color.yellow)
            "5" -> resources.getColor(ru.profitsw2000.core.R.color.emerald_green)
            else -> resources.getColor(ru.profitsw2000.core.R.color.red)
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
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(getString(R.string.dialog_positive_button_text)) { dialog, _ ->
                dialog.dismiss()
                view?.post {
                    navigation.invoke()
                }
            }
            .setNegativeButton(getString(R.string.dialog_negative_button_text)) { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}
