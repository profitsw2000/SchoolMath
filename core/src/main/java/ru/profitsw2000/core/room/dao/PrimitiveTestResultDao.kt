package ru.profitsw2000.core.room.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ru.profitsw2000.core.room.entity.PrimitiveTestResultEntity
import ru.profitsw2000.core.utils.PrimitiveMathOperationType

@Dao
interface PrimitiveTestResultDao {

    @Query("SELECT * FROM `test results` " +
            "WHERE (:primitiveMathOperationType IS NULL OR primitiveMathOperationType = :primitiveMathOperationType) " +
            "AND (:testTasksNumber IS NULL OR testTasksNumber = :testTasksNumber) " +
            "AND (:testComplexityCode IS NULL OR testComplexityCode = :testComplexityCode) " +
            "AND (:extraFieldNumber IS NULL OR extraFieldNumber = :extraFieldNumber) " +
            "AND (:testDurationTime IS NULL OR taskDurationTimeSeconds = :testDurationTime) " +
            "ORDER BY id DESC")
    fun getPagedTestResults(
        primitiveMathOperationType: PrimitiveMathOperationType? = null,
        testTasksNumber: Int? = null,
        testComplexityCode: Int? = null,
        extraFieldNumber: Int? = null,
        testDurationTime: Int? = null
    ): PagingSource<Int, PrimitiveTestResultEntity>

    @Query("SELECT * FROM `test results` " +
            "WHERE (:primitiveMathOperationType IS NULL OR primitiveMathOperationType = :primitiveMathOperationType) " +
            "ORDER BY id DESC LIMIT :number")
    suspend fun getLastDatabaseEntriesWithGivenOperationType(
        primitiveMathOperationType: PrimitiveMathOperationType? = null,
        number: Int
    ): List<PrimitiveTestResultEntity>

    @Query("SELECT DISTINCT testTasksNumber FROM `test results` ORDER BY testTasksNumber ASC")
    suspend fun getDistinctTasksNumbers(): List<Int>

    @Query("SELECT DISTINCT taskDurationTimeSeconds FROM `test results` ORDER BY taskDurationTimeSeconds ASC")
    suspend fun getDistinctDurationTimes(): List<Int>

    @Query("SELECT DISTINCT testComplexityCode FROM `test results` ORDER BY testComplexityCode ASC")
    suspend fun getDistinctComplexityCodes(): List<Int>

    @Query("SELECT DISTINCT extraFieldNumber FROM `test results` WHERE extraFieldNumber IS NOT NULL ORDER BY extraFieldNumber ASC")
    suspend fun getDistinctExtraFieldNumbers(): List<Int>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(primitiveTestResultEntity: PrimitiveTestResultEntity)

}