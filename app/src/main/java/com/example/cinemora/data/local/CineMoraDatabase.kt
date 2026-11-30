package com.example.cinemora.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [MiListaEntity::class], version = 1, exportSchema = false)
abstract class CineMoraDatabase : RoomDatabase() {
    abstract fun miListaDao(): MiListaDao

    companion object {
        fun crear(context: Context): CineMoraDatabase = Room.databaseBuilder(
            context.applicationContext,
            CineMoraDatabase::class.java,
            "cinemora.db"
        ).build()
    }
}
