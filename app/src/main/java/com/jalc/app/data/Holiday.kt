package com.jalc.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "holidays")
data class Holiday(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val day: Int,
    val month: Int,
    val label: String? = null
)
