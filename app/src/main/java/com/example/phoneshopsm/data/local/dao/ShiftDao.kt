package com.example.phoneshopsm.data.local.dao

import androidx.room.*
import com.example.phoneshopsm.data.local.entity.Shift
import kotlinx.coroutines.flow.Flow

@Dao
interface ShiftDao {
    @Query("SELECT * FROM shifts ORDER BY startTime DESC")
    fun getAllShifts(): Flow<List<Shift>>

    @Query("SELECT * FROM shifts WHERE status = 'OPEN' AND userId = :userId LIMIT 1")
    suspend fun getOpenShiftForUser(userId: Int): Shift?

    @Insert
    suspend fun insertShift(shift: Shift): Long

    @Update
    suspend fun updateShift(shift: Shift)

    @Query("SELECT * FROM shifts WHERE id = :id")
    suspend fun getShiftById(id: Int): Shift?
}
