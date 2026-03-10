package com.example.campingscv

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Camps::class], version = 1)
abstract class CampsDatabase : RoomDatabase() {
    abstract fun campDao(): CampsDao

    companion object {
        @Volatile
        private var INSTANCE: CampsDatabase? = null
        fun getInstance(context: Context): CampsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CampsDatabase::class.java, "camp_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }

        }
    }
}