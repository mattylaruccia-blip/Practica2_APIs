package com.example.practica2_apis.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
@Database(entities = [FavoritoEntity::class], version = 1, exportSchema = false)
abstract class DisneyDatabase : RoomDatabase() {
    abstract fun favoritoDao(): FavoritoDao
    companion object {
        @Volatile
        private var instancia: DisneyDatabase? = null
        // Singleton: una sola instancia de la base de datos en toda la app.
        fun obtener(context: Context): DisneyDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    DisneyDatabase::class.java,
                    "Disneylist.db"
                ).build().also { instancia = it }
            }
    }
}
