package com.tecsup.neuromove.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.tecsup.neuromove.data.model.Usuario

@Database(entities = [Usuario::class], version = 1, exportSchema = false)
abstract class NeuroMoveDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao

    companion object {
        // Singleton — solo se crea una instancia en toda la app
        @Volatile
        private var INSTANCE: NeuroMoveDatabase? = null

        fun getInstance(context: Context): NeuroMoveDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NeuroMoveDatabase::class.java,
                    "neuromove_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
