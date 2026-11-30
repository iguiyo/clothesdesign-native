package com.clothesdesign.app.data.db

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.clothesdesign.app.App
import com.clothesdesign.app.data.db.dao.ProcessDao
import com.clothesdesign.app.data.db.dao.StyleDao
import com.clothesdesign.app.data.db.dao.StyleProcessDao
import com.clothesdesign.app.data.db.dao.WorkRecordDao
import com.clothesdesign.app.data.model.Process
import com.clothesdesign.app.data.model.Style
import com.clothesdesign.app.data.model.StyleProcess
import com.clothesdesign.app.data.model.WorkRecord

@Database(
    entities = [Style::class, Process::class, StyleProcess::class, WorkRecord::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun styleDao(): StyleDao
    abstract fun processDao(): ProcessDao
    abstract fun styleProcessDao(): StyleProcessDao
    abstract fun workRecordDao(): WorkRecordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun get(): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    App.instance,
                    AppDatabase::class.java,
                    "clothes.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
