package com.jalc.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Holiday::class], version = 1)
abstract class HolidayDatabase: RoomDatabase() {
    abstract fun holidayDao(): HolidayDao

    companion object {
        @Volatile private var INSTANCE: HolidayDatabase? = null
        fun getInstance(context: Context): HolidayDatabase {
            return INSTANCE ?: synchronized(this) {
                val inst = Room.databaseBuilder(context.applicationContext,
                    HolidayDatabase::class.java, "holidays.db")
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = inst
                inst
            }
        }
    }
}
