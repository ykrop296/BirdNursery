package com.example.birdnursery.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.birdnursery.data.model.NestingRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface NestingDao {
    @Query("SELECT * FROM nesting_records ORDER BY date DESC, id DESC")
    fun getAll(): Flow<List<NestingRecord>>

    @Insert
    suspend fun insert(record: NestingRecord): Long

    @Update
    suspend fun update(record: NestingRecord)

    @Delete
    suspend fun delete(record: NestingRecord)

    @Query("UPDATE nesting_records SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)
}