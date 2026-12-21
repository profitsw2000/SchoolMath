package ru.profitsw2000.settingsscreen.presentation.view

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.children
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import ru.profitsw2000.core.utils.GENERAL_TEST_HARD_COMPLEXITY_CODE
import ru.profitsw2000.core.utils.GENERAL_TEST_LIGHT_COMPLEXITY_CODE
import ru.profitsw2000.core.utils.GENERAL_TEST_MIDDLE_COMPLEXITY_CODE
import ru.profitsw2000.core.utils.GENERAL_TEST_NORMAL_COMPLEXITY_CODE
import ru.profitsw2000.core.utils.PrimitiveMathOperationType
import ru.profitsw2000.navigator.Navigator
import ru.profitsw2000.settingsscreen.R
import ru.profitsw2000.settingsscreen.data.domain.model.PrimitiveTestSettingsPairModel
import ru.profitsw2000.settingsscreen.databinding.FragmentSettingsBinding
import ru.profitsw2000.settingsscreen.presentation.viewmodel.SettingsViewModel


class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding
        get() = _binding!!
    private val settingsViewModel: SettingsViewModel by viewModel()
    private val navigator: Navigator by inject()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentSettingsBinding.bind(inflater.inflate(R.layout.fragment_settings, container, false))
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (savedInstanceState == null) {
            val categoryId = requireArguments().getInt("categoryId")
            settingsViewModel.loadSettings(categoryId)
        }
        observeFlows()
        initViews()
    }

    private fun observeFlows() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                settingsViewModel.primitiveTestSettingsPairModel.collect {
                    renderData(it)
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                settingsViewModel.navigateBackEvent.collect {
                    navigator.navigateUp()
                }
            }
        }
    }

    private fun initViews() = with(binding) {
        applySettingsButton.setOnClickListener {
            settingsViewModel.writeTestSettings()
            //navigator.navigateUp()
        }
    }

    private fun renderData(primitiveTestSettingsPairModel: PrimitiveTestSettingsPairModel?) {
        primitiveTestSettingsPairModel?.let {
            populateTaskNumberChipGroup(it.testTasksNumberPairList)
            populateTaskTimeChipGroup(it.testTaskTimePairList)
            populateTestComplexityChipGroup(it.testTaskComplexityCodesPairList)
            populateExtraFieldChipGroup(it.primitiveMathOperationType, it.extraFieldNumbersList)
        }
    }

    private fun populateTaskNumberChipGroup(
        testTasksNumberPairList: List<Pair<Int, Boolean>>
    ) = with(binding) {
        populateChipGroup(
            tasksNumberChipGroup,
            testTasksNumberPairList,
            { selectedTag ->
                selectedTag?.let {
                    settingsViewModel.updateTestTasksNumber(it)
                }
            }
        )
    }

    private fun populateTaskTimeChipGroup(
        testTaskTimePairList: List<Pair<Int, Boolean>>
    ) = with(binding) {
        populateChipGroup(
            tasksTimeChipGroup,
            testTaskTimePairList,
            { selectedTag ->
                selectedTag?.let {
                    settingsViewModel.updateTaskTime(it)
                }
            }
        )
    }

    private fun populateTestComplexityChipGroup(
        testTaskComplexityCodesPairList: List<Pair<Int, Boolean>>
    ) = with(binding) {
        populateChipGroup(
            testComplexityLevelChipGroup,
            testTaskComplexityCodesPairList,
            { selectedTag ->
                selectedTag?.let {
                    settingsViewModel.updateTestComplexityCode(it)
                }
            },
            { selectedTag ->
                complexityMapper(selectedTag)
            }
        )
    }

    private fun populateExtraFieldChipGroup(
        primitiveMathOperationType: PrimitiveMathOperationType,
        extraFieldNumbersList: List<Pair<Int, Boolean>>
    ) = with(binding) {
        if (extraFieldNumbersList.isNotEmpty()) {
            primitiveTestExtraFieldSettingsCard.visibility = View.VISIBLE
            testExtraFieldTitleTextView.text = getExtraFieldTitleText(primitiveMathOperationType)
            populateChipGroup(
                testExtraFieldChipGroup,
                extraFieldNumbersList,
                { selectedTag ->
                    selectedTag?.let {
                        settingsViewModel.updateExtraFieldNumber(it)
                    }
                }
            )
        }
    }

    private fun populateChipGroup(
        chipGroup: ChipGroup,
        pairList: List<Pair<Int, Boolean>>,
        onChipSelected: (Int?) -> Unit,
        labelMapper: (Int) -> String = { it.toString() }
    ) {
        chipGroup.setOnCheckedStateChangeListener(null)

        val existingNumbers = chipGroup.children
            .filterIsInstance<Chip>()
            .mapNotNull { it.tag as? Int }
            .toList()
        val newNumbers = pairList.map { it.first }

        if (existingNumbers != newNumbers) {
            chipGroup.removeAllViews()
            pairList.forEach { (number, isSelected) ->
                val chip = Chip(chipGroup.context).apply {
                    id = View.generateViewId()
                    text = labelMapper(number)
                    tag = number
                    isCheckable = true
                    isChecked = isSelected
                }
                chipGroup.addView(chip)
            }
        } else {
            chipGroup.children.filterIsInstance<Chip>().forEachIndexed { index, chip ->
                val shouldBeChecked = pairList[index].second
                if (chip.isChecked != shouldBeChecked) {
                    chip.isChecked = shouldBeChecked
                }
            }
        }

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val selectedChipId = checkedIds.firstOrNull()
            val selectedTag = selectedChipId?.let { id ->
                group.findViewById<Chip>(id)?.tag as? Int
            }
            onChipSelected(selectedTag)
        }
    }

    private fun complexityMapper(number: Int): String {
        return when(number) {
            GENERAL_TEST_LIGHT_COMPLEXITY_CODE -> resources.getString(ru.profitsw2000.core.R.string.light_complexity_task_settings_text)
            GENERAL_TEST_NORMAL_COMPLEXITY_CODE -> resources.getString(ru.profitsw2000.core.R.string.normal_complexity_task_settings_text)
            GENERAL_TEST_MIDDLE_COMPLEXITY_CODE -> resources.getString(ru.profitsw2000.core.R.string.middle_complexity_task_settings_text)
            GENERAL_TEST_HARD_COMPLEXITY_CODE -> resources.getString(ru.profitsw2000.core.R.string.hard_complexity_task_settings_text)
            else -> resources.getString(ru.profitsw2000.core.R.string.light_complexity_task_settings_text)
        }
    }

    private fun getExtraFieldTitleText(primitiveMathOperationType: PrimitiveMathOperationType): String {
        return when(primitiveMathOperationType) {
            PrimitiveMathOperationType.ADDITION -> resources.getString(ru.profitsw2000.core.R.string.addition_sum_under_text)
            PrimitiveMathOperationType.SUBTRACTION -> resources.getString(ru.profitsw2000.core.R.string.subtracted_number_under)
            PrimitiveMathOperationType.MULTIPLICATION -> resources.getString(ru.profitsw2000.core.R.string.multiplication_result_under_text)
            PrimitiveMathOperationType.DIVISION -> resources.getString(ru.profitsw2000.core.R.string.divided_number_under_text)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


}