package com.thivyanstudios.liturgica.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.thivyanstudios.liturgica.data.model.LiturgicalEvent

@Database(entities = [LiturgicalEvent::class], version = 4, exportSchema = false)
abstract class LiturgicaDatabase : RoomDatabase() {
    abstract fun liturgicalEventDao(): LiturgicalEventDao

    companion object {
        @Volatile
        private var INSTANCE: LiturgicaDatabase? = null

        fun getDatabase(context: Context): LiturgicaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LiturgicaDatabase::class.java,
                    "liturgica_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
