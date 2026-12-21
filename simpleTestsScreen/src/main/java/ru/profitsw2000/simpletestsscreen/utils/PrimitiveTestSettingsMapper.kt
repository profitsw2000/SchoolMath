package ru.profitsw2000.simpletestsscreen.utils

import ru.profitsw2000.core.utils.ADDITION_CATEGORY_CODE
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_HUNDRED_RESULT_COMPLEX
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_HUNDRED_RESULT_HIGH_COMPLEXITY
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_HUNDRED_RESULT_INTERMEDIATE
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_HUNDRED_RESULT_SIMPLE
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_TEN_RESULT_COMPLEX
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_TEN_RESULT_HIGH_COMPLEXITY
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_TEN_RESULT_INTERMEDIATE
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_TEN_RESULT_SIMPLE
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_TWENTY_RESULT_COMPLEX
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_TWENTY_RESULT_HIGH_COMPLEXITY
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_TWENTY_RESULT_INTERMEDIATE
import ru.profitsw2000.core.utils.ADDITION_TEST_UNDER_TWENTY_RESULT_SIMPLE
import ru.profitsw2000.core.utils.DIVISION_CATEGORY_CODE
import ru.profitsw2000.core.utils.GENERAL_TEST_HARD_COMPLEXITY_CODE
import ru.profitsw2000.core.utils.GENERAL_TEST_LIGHT_COMPLEXITY_CODE
import ru.profitsw2000.core.utils.GENERAL_TEST_MIDDLE_COMPLEXITY_CODE
import ru.profitsw2000.core.utils.GENERAL_TEST_NORMAL_COMPLEXITY_CODE
import ru.profitsw2000.core.utils.MULTIPLICATION_CATEGORY_CODE
import ru.profitsw2000.core.utils.PrimitiveMathOperationType
import ru.profitsw2000.core.utils.SUBTRACTION_CATEGORY_CODE

class PrimitiveTestSettingsMapper {

    fun getExtraFieldNumber(
        categoryCode: Int,
        testComplexityLevel: Int
    ): Int? {
        return when(categoryCode) {
            ADDITION_CATEGORY_CODE -> getAdditionExtraFieldNumber(testComplexityLevel)
            SUBTRACTION_CATEGORY_CODE -> null
            MULTIPLICATION_CATEGORY_CODE -> null
            DIVISION_CATEGORY_CODE -> null
            else -> null
        }
    }

    fun getExtraFieldNumber(
        primitiveMathOperationType: PrimitiveMathOperationType,
        testComplexityLevel: Int
    ): Int? {
        return when(primitiveMathOperationType) {
            PrimitiveMathOperationType.ADDITION -> getAdditionExtraFieldNumber(testComplexityLevel)
            PrimitiveMathOperationType.SUBTRACTION -> null
            PrimitiveMathOperationType.MULTIPLICATION -> null
            PrimitiveMathOperationType.DIVISION -> null
        }
    }

    private fun getAdditionExtraFieldNumber(
        testComplexityLevel: Int
    ): Int {
        return when(testComplexityLevel) {
            ADDITION_TEST_UNDER_TEN_RESULT_SIMPLE -> 10
            ADDITION_TEST_UNDER_TEN_RESULT_INTERMEDIATE -> 10
            ADDITION_TEST_UNDER_TEN_RESULT_COMPLEX -> 10
            ADDITION_TEST_UNDER_TEN_RESULT_HIGH_COMPLEXITY -> 10
            ADDITION_TEST_UNDER_TWENTY_RESULT_SIMPLE -> 20
            ADDITION_TEST_UNDER_TWENTY_RESULT_INTERMEDIATE -> 20
            ADDITION_TEST_UNDER_TWENTY_RESULT_COMPLEX -> 20
            ADDITION_TEST_UNDER_TWENTY_RESULT_HIGH_COMPLEXITY -> 20
            ADDITION_TEST_UNDER_HUNDRED_RESULT_SIMPLE -> 100
            ADDITION_TEST_UNDER_HUNDRED_RESULT_INTERMEDIATE -> 100
            ADDITION_TEST_UNDER_HUNDRED_RESULT_COMPLEX -> 100
            ADDITION_TEST_UNDER_HUNDRED_RESULT_HIGH_COMPLEXITY -> 100
            else -> 10
        }
    }

    fun getTestComplexityCode(
        categoryCode: Int,
        testComplexityLevel: Int
    ): Int {
        return when(categoryCode) {
            ADDITION_CATEGORY_CODE -> getAdditionComplexityCode(testComplexityLevel)
            SUBTRACTION_CATEGORY_CODE -> GENERAL_TEST_LIGHT_COMPLEXITY_CODE
            MULTIPLICATION_CATEGORY_CODE -> GENERAL_TEST_LIGHT_COMPLEXITY_CODE
            DIVISION_CATEGORY_CODE -> GENERAL_TEST_LIGHT_COMPLEXITY_CODE
            else -> GENERAL_TEST_LIGHT_COMPLEXITY_CODE
        }
    }

    fun getTestComplexityCode(
        primitiveMathOperationType: PrimitiveMathOperationType,
        testComplexityLevel: Int
    ): Int {
        return when(primitiveMathOperationType) {
            PrimitiveMathOperationType.ADDITION -> getAdditionComplexityCode(testComplexityLevel)
            PrimitiveMathOperationType.SUBTRACTION -> GENERAL_TEST_LIGHT_COMPLEXITY_CODE
            PrimitiveMathOperationType.MULTIPLICATION -> GENERAL_TEST_LIGHT_COMPLEXITY_CODE
            PrimitiveMathOperationType.DIVISION -> GENERAL_TEST_LIGHT_COMPLEXITY_CODE
        }
    }

    private fun getAdditionComplexityCode(testComplexityLevel: Int): Int {
        return when(testComplexityLevel) {
            ADDITION_TEST_UNDER_TEN_RESULT_SIMPLE -> GENERAL_TEST_LIGHT_COMPLEXITY_CODE
            ADDITION_TEST_UNDER_TEN_RESULT_INTERMEDIATE -> GENERAL_TEST_NORMAL_COMPLEXITY_CODE
            ADDITION_TEST_UNDER_TEN_RESULT_COMPLEX -> GENERAL_TEST_MIDDLE_COMPLEXITY_CODE
            ADDITION_TEST_UNDER_TEN_RESULT_HIGH_COMPLEXITY -> GENERAL_TEST_HARD_COMPLEXITY_CODE
            ADDITION_TEST_UNDER_TWENTY_RESULT_SIMPLE -> GENERAL_TEST_LIGHT_COMPLEXITY_CODE
            ADDITION_TEST_UNDER_TWENTY_RESULT_INTERMEDIATE -> GENERAL_TEST_NORMAL_COMPLEXITY_CODE
            ADDITION_TEST_UNDER_TWENTY_RESULT_COMPLEX -> GENERAL_TEST_MIDDLE_COMPLEXITY_CODE
            ADDITION_TEST_UNDER_TWENTY_RESULT_HIGH_COMPLEXITY -> GENERAL_TEST_HARD_COMPLEXITY_CODE
            ADDITION_TEST_UNDER_HUNDRED_RESULT_SIMPLE -> GENERAL_TEST_LIGHT_COMPLEXITY_CODE
            ADDITION_TEST_UNDER_HUNDRED_RESULT_INTERMEDIATE -> GENERAL_TEST_NORMAL_COMPLEXITY_CODE
            ADDITION_TEST_UNDER_HUNDRED_RESULT_COMPLEX -> GENERAL_TEST_MIDDLE_COMPLEXITY_CODE
            ADDITION_TEST_UNDER_HUNDRED_RESULT_HIGH_COMPLEXITY -> GENERAL_TEST_HARD_COMPLEXITY_CODE
            else -> GENERAL_TEST_LIGHT_COMPLEXITY_CODE
        }
    }
}