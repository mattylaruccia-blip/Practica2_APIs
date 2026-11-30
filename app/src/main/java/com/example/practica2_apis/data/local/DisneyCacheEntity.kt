package com.example.practica2_apis.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "disneylist_cache")
data class DisneyCacheEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val imagenUrl: String?
)