package com.example.practica2_apis.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [FavoritoEntity::class, DisneyCacheEntity::class],
    version = 2,
    exportSchema = false
)
abstract class DisneyDatabase : RoomDatabase() {
    abstract fun favoritoDao(): FavoritoDao
    abstract fun DisneyCacheDao(): DisneyCacheDao
    companion object {
        @Volatile
        private var instancia: DisneyDatabase? = null
        // Singleton: una sola instancia de la base de datos en toda la app.
        private val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `disneylist_cache` (" +
                            "`id` INTEGER NOT NULL, " +
                            "`nombre` TEXT NOT NULL, " +
                            "`imagenUrl` TEXT, " +
                            "PRIMARY KEY(`id`))"
                )
            }
        }
        fun obtener(context: Context): DisneyDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    DisneyDatabase::class.java,
                    "Disneylist.db"
                ).addMigrations(MIGRACION_1_2).build().also { instancia = it }
            }
    }
}
