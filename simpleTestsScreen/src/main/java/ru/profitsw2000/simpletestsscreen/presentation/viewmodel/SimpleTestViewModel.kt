package ru.profitsw2000.simpletestsscreen.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.profitsw2000.core.domain.time.DateProvider
import ru.profitsw2000.core.model.PrimitiveTestSettingsModel
import ru.profitsw2000.core.utils.PrimitiveMathOperationType
import ru.profitsw2000.core.model.PrimitiveMathTaskModel
import ru.profitsw2000.core.model.PrimitiveTestResultModel
import ru.profitsw2000.simpletestsscreen.data.domain.model.PrimitiveTestUiStateModel
import ru.profitsw2000.simpletestsscreen.data.domain.usecase.PrimitiveTestResultDbWriteUseCase
import ru.profitsw2000.simpletestsscreen.data.domain.usecase.PrimitiveTestResultUseCase
import ru.profitsw2000.core.domain.usecase.PrimitiveTestSettingsUseCase
import ru.profitsw2000.core.mappers.PrimitiveTestSettingsMapper
import ru.profitsw2000.simpletestsscreen.data.domain.model.PrimitiveTestResultUiModel
import ru.profitsw2000.simpletestsscreen.data.domain.usecase.PrimitiveTestTaskGeneratorUseCase
import ru.profitsw2000.simpletestsscreen.utils.FIVE_ASSESSMENT
import ru.profitsw2000.simpletestsscreen.utils.FIVE_ASSESSMENT_RIGHT_ANSWERS_PERCENTAGE
import ru.profitsw2000.simpletestsscreen.utils.FOUR_ASSESSMENT
import ru.profitsw2000.simpletestsscreen.utils.FOUR_ASSESSMENT_RIGHT_ANSWERS_PERCENTAGE
import ru.profitsw2000.simpletestsscreen.utils.THREE_ASSESSMENT
import ru.profitsw2000.simpletestsscreen.utils.THREE_ASSESSMENT_RIGHT_ANSWERS_PERCENTAGE
import ru.profitsw2000.simpletestsscreen.utils.TWO_ASSESSMENT
import ru.profitsw2000.simpletestsscreen.utils.TWO_ASSESSMENT_RIGHT_ANSWERS_PERCENTAGE
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SimpleTestViewModel(
    private val primitiveTestSettingsUseCase: PrimitiveTestSettingsUseCase,
    private val primitiveTestTaskGeneratorUseCase: PrimitiveTestTaskGeneratorUseCase,
    private val primitiveTestResultUseCase: PrimitiveTestResultUseCase,
    private val primitiveTestResultDbWriteUseCase: PrimitiveTestResultDbWriteUseCase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val externalScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    private val dateProvider: DateProvider
): ViewModel() {
    private var primitiveMathTaskModel: PrimitiveMathTaskModel =
        PrimitiveMathTaskModel(0, 0, PrimitiveMathOperationType.ADDITION)
    private var primitiveTestSettingsModel = PrimitiveTestSettingsModel()
    val primitiveTestTaskResultModelList: MutableList<PrimitiveMathTaskModel> = mutableListOf()
    val testResultsList: MutableList<Int> = mutableListOf()
    val taskTimeList: MutableList<Int> = mutableListOf()
    private lateinit var testDate: Date
    private val primitiveTestSettingsMapper = PrimitiveTestSettingsMapper()

    private val _primitiveTestUiStateFlow = MutableStateFlow(PrimitiveTestUiStateModel())
    val primitiveTestUiStateFlow: StateFlow<PrimitiveTestUiStateModel> = _primitiveTestUiStateFlow.asStateFlow()

    private val _primitiveTestResultStateFlow = MutableStateFlow<PrimitiveTestResultUiModel?>(null)
    val primitiveTestResultStateFlow: StateFlow<PrimitiveTestResultUiModel?> = _primitiveTestResultStateFlow.asStateFlow()

    private val _taskDetailsIsExpandedFlow = MutableStateFlow(false)
    val taskDetailsIsExpandedFlow = _taskDetailsIsExpandedFlow.asStateFlow()

    private var testJob: Job? = null

    fun startTest(primitiveMathOperationType: PrimitiveMathOperationType) {
        if (primitiveTestUiStateFlow.value.testIsCompleted) {
            testJob?.cancel()
            testDate = dateProvider.now()

            viewModelScope.launch {
                val testComplexityLevel = primitiveTestSettingsMapper.getTestComplexityLevel(
                    primitiveMathOperationType,
                    primitiveTestSettingsModel.testComplexityCode,
                    primitiveTestSettingsModel.extraFieldNumber
                )
                setInitialState(primitiveMathOperationType)
                updateTask(testComplexityLevel)
                runTimerLoop()
            }
        }
    }

    fun appendAnswerResult(taskResult: Int) {
        testJob?.cancel()

        viewModelScope.launch {
            nextTask(taskResult)
        }
    }

    fun showHideDetails() {
        _taskDetailsIsExpandedFlow.update {
            !it
        }
    }

    fun hideDetails() {
        _taskDetailsIsExpandedFlow.update {
            false
        }
    }

    fun resetUiFlow() {
        _primitiveTestUiStateFlow.update { PrimitiveTestUiStateModel() }
    }

    private suspend fun setInitialState(
        primitiveMathOperationType: PrimitiveMathOperationType
    ) {
        primitiveTestSettingsModel = primitiveTestSettingsUseCase.getTestSettings(primitiveMathOperationType)

        primitiveTestTaskResultModelList.clear()
        testResultsList.clear()
        taskTimeList.clear()

        _primitiveTestUiStateFlow.update {
            PrimitiveTestUiStateModel(
                primitiveMathOperationType = primitiveMathOperationType,
                totalTaskTime = primitiveTestSettingsModel.taskDurationTimeSeconds,
                totalTaskNumber = primitiveTestSettingsModel.testTasksNumber,
                taskTime = 0,
                taskNumber = 1,
                testSettingsIsLoaded = true,
                testIsCompleted = false
            )
        }
    }

    private suspend fun updateTask(testComplexityLevel: Int) {
        primitiveMathTaskModel = primitiveTestTaskGeneratorUseCase.getAdditionTask(testComplexityLevel)
        _primitiveTestUiStateFlow.update {
            it.copy(
                firstOperand = primitiveMathTaskModel.firstOperand,
                secondOperand = primitiveMathTaskModel.secondOperand
            )
        }
    }

    private fun runTimerLoop() {
        testJob?.cancel()

        testJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val currentTaskTime = primitiveTestUiStateFlow.value.taskTime + 1
                val totalTaskTime = primitiveTestUiStateFlow.value.totalTaskTime
                _primitiveTestUiStateFlow.update {
                    it.copy(taskTime = currentTaskTime)
                }
                if (currentTaskTime >= totalTaskTime) {
                    appendAnswerResult(-1)
                    break
                }
            }
        }
    }

    private suspend fun nextTask(taskResult: Int) {
        saveTask(taskResult)

        val currentTaskNumber = primitiveTestUiStateFlow.value.taskNumber + 1
        val totalTaskNumber = primitiveTestUiStateFlow.value.totalTaskNumber

        if (currentTaskNumber > totalTaskNumber) {
            finishTest()
        } else {
            val testComplexityLevel = primitiveTestSettingsMapper.getTestComplexityLevel(
                primitiveTestUiStateFlow.value.primitiveMathOperationType,
                primitiveTestSettingsModel.testComplexityCode,
                primitiveTestSettingsModel.extraFieldNumber
            )
            updateTask(testComplexityLevel)
            _primitiveTestUiStateFlow.update {
                it.copy(
                    taskTime = 0,
                    taskNumber = currentTaskNumber
                )
            }
            runTimerLoop()
        }
    }

    private fun saveTask(taskResult: Int) {
        primitiveTestTaskResultModelList.add(primitiveMathTaskModel)
        testResultsList.add(taskResult)
        taskTimeList.add(primitiveTestUiStateFlow.value.taskTime)
    }

    private suspend fun finishTest() {
        testJob?.cancel()
        _primitiveTestUiStateFlow.update {
            it.copy(
                testSettingsIsLoaded = true,
                testIsCompleted = true
            )
        }
        getPrimitiveTestResultModel()
        saveResultToDatabase()
        resetAll()
    }

    private suspend fun getPrimitiveTestResultModel(): PrimitiveTestResultModel {
        getTestTotalTime()
        val result = PrimitiveTestResultModel(
            settingsModel = primitiveTestSettingsModel,
            correctAnswersNumber = getCorrectAnswersNumber(),
            testAssessment = getTestAssessment(),
            totalTimeSeconds = getTestTotalTime(),
            primitiveMathOperationType = primitiveMathTaskModel.primitiveMathOperationType,
            primitiveMathTaskModelList = primitiveTestTaskResultModelList,
            testResultsList = testResultsList,
            testTasksTimeList = taskTimeList,
            testDate = testDate
        )
        _primitiveTestResultStateFlow.value = PrimitiveTestResultUiModel(
            testDate = result.testDate.toDateString(),
            testTime = result.testDate.toTimeString(),
            testTotalTaskNumber = result.settingsModel.testTasksNumber.toString(),
            testRightAnswersNumber = result.correctAnswersNumber.toString(),
            testAssessment = result.testAssessment.toString(),
            taskTime = intTimeToMinSecFormatString(result.settingsModel.taskDurationTimeSeconds),
            testTotalTimeExecution = intTimeToMinSecFormatString(result.totalTimeSeconds),
            testComplexityCode = result.settingsModel.testComplexityCode,
            extraFieldNumber = result.settingsModel.extraFieldNumber,
            taskList = getTaskListString(
                result.primitiveMathTaskModelList,
                result.testResultsList
            ),
            taskTimeExecutionList = getTaskExecutionTimeStringList(result.testTasksTimeList),
            isCorrectTaskResultList = getTaskCorrectnessList(result.primitiveMathTaskModelList, result.testResultsList)
        )
        return result
    }

    private suspend fun getCorrectAnswersNumber(): Int {
        var correctAnswersNumber = 0
        primitiveTestTaskResultModelList.forEachIndexed { index, model ->
            if (primitiveTestResultUseCase.checkCalculationResult(model, testResultsList[index])) correctAnswersNumber++
        }

        return correctAnswersNumber
    }

    private suspend fun getTestAssessment(): Int {
        if (primitiveTestSettingsModel.testTasksNumber == 0) return TWO_ASSESSMENT
        val correctAnswersPercentage = getCorrectAnswersNumber().toDouble()/primitiveTestSettingsModel.testTasksNumber

        return when {
            correctAnswersPercentage <= TWO_ASSESSMENT_RIGHT_ANSWERS_PERCENTAGE -> TWO_ASSESSMENT
            correctAnswersPercentage <= THREE_ASSESSMENT_RIGHT_ANSWERS_PERCENTAGE -> THREE_ASSESSMENT
            correctAnswersPercentage <= FOUR_ASSESSMENT_RIGHT_ANSWERS_PERCENTAGE -> FOUR_ASSESSMENT
            correctAnswersPercentage <= FIVE_ASSESSMENT_RIGHT_ANSWERS_PERCENTAGE -> FIVE_ASSESSMENT
            else -> TWO_ASSESSMENT
        }
    }

    private fun getTestTotalTime(): Int = taskTimeList.sum()

    private suspend fun saveResultToDatabase() {
        getTestTotalTime()
        withContext(ioDispatcher) {
            getTestTotalTime()
            primitiveTestResultDbWriteUseCase.writeTestResultToDatabase(
                getPrimitiveTestResultModel()
            )
        }
    }

    private fun resetAll() {
        testJob?.cancel()
        testJob = null
    }

    private fun getTaskListString(
        taskList: List<PrimitiveMathTaskModel>,
        taskResulList: List<Int>
    ): List<String> {
        val taskListString = mutableListOf<String>()
        if (taskList.size <= taskResulList.size) {
            taskList.forEachIndexed { index, task ->
                taskListString.add(
                    "${task.firstOperand} " +
                    "${getOperationSign(task.primitiveMathOperationType)} " +
                    "${task.secondOperand} = " +
                    "${taskResulList[index]}"
                )
            }
        } else {
            taskResulList.forEachIndexed { index, result ->
                taskListString.add(
                    "${taskList[index].firstOperand} " +
                    "${getOperationSign(taskList[index].primitiveMathOperationType)} " +
                    "${taskList[index].secondOperand} = " +
                    "$result"
                )
            }
        }
        return taskListString
    }

    private fun getTaskCorrectnessList(
        taskList: List<PrimitiveMathTaskModel>,
        taskResulList: List<Int>
    ): List<Boolean> {
        val taskCorrectnessList = mutableListOf<Boolean>()

        taskList.zip(taskResulList).forEach { (task, result) ->
            taskCorrectnessList.add(
                getPrimitiveMathOperationResult(task.firstOperand, task.secondOperand, task.primitiveMathOperationType) == result
            )
        }
        return taskCorrectnessList
    }

    private fun getPrimitiveMathOperationResult(
        firstOperand: Int,
        secondOperand: Int,
        primitiveMathOperationType: PrimitiveMathOperationType
    ): Int {
        return when(primitiveMathOperationType) {
            PrimitiveMathOperationType.ADDITION -> firstOperand + secondOperand
            PrimitiveMathOperationType.SUBTRACTION -> firstOperand - secondOperand
            PrimitiveMathOperationType.MULTIPLICATION -> firstOperand * secondOperand
            PrimitiveMathOperationType.DIVISION -> firstOperand/secondOperand
        }
    }

    private fun getOperationSign(primitiveMathOperationType: PrimitiveMathOperationType): String {
        return when(primitiveMathOperationType) {
            PrimitiveMathOperationType.ADDITION -> "+"
            PrimitiveMathOperationType.SUBTRACTION -> "-"
            PrimitiveMathOperationType.MULTIPLICATION -> ":"
            PrimitiveMathOperationType.DIVISION -> "x"
        }
    }

    private fun getTaskExecutionTimeStringList(timeList: List<Int>): List<String> {
        val timeListString = mutableListOf<String>()

        timeList.forEach { time ->
            timeListString.add(
                "${time/60}:${time.toSecondString()}"
            )
        }
        return timeListString
    }

    private fun intTimeToMinSecFormatString(time: Int): String {
        return "${time/60}:${time.toSecondString()}"
    }

    override fun onCleared() {
        super.onCleared()
        if (!primitiveTestUiStateFlow.value.testIsCompleted) {
            externalScope.launch(ioDispatcher) {
                withContext(NonCancellable) {
                    saveResultToDatabase()
                }
            }
        }
    }

    private fun Date.toDateString(): String {
        return SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(this)
    }

    private fun Date.toTimeString(): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(this)
    }

    private fun Int.toSecondString(): String {
        return if (this%60 < 10) {
            "0${this%60}"
        } else {
            (this%60).toString()
        }
    }

}
