package com.example.birdnursery.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

object NestingStatus {
    const val PENDING = "PENDING"
    const val HATCHED = "HATCHED"
    const val NOT_HATCHED = "NOT_HATCHED"
}

@Entity(tableName = "nesting_records")
data class NestingRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val motherId: Long? = null,
    val fatherId: Long? = null,
    val motherManual: String = "",
    val fatherManual: String = "",
    val date: Long = System.currentTimeMillis(),
    val eggsCount: Int = 0,
    val hatchedCount: Int = 0,
    val expectedHatchDate: Long? = null,
    val status: String = NestingStatus.PENDING,
    val notes: String = ""
)