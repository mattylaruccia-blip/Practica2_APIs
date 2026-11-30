package com.example.practica2_apis.data

import com.example.practica2_apis.data.local.FavoritoDao
import com.example.practica2_apis.data.mapper.aEntidad
import com.example.practica2_apis.data.mapper.aResumen
import com.example.practica2_apis.modelDisney.DisneyResumen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


class FavoritosRepository(private val dao: FavoritoDao) {
    fun observarFavoritos(): Flow<List<DisneyResumen>> =
        dao.observarFavoritos().map { entidades -> entidades.map { it.aResumen() } }
    fun observarIds(): Flow<Set<Int>> =
        dao.observarIdsFavoritos().map { ids -> ids.toSet() }
    suspend fun agregar(disney: DisneyResumen) = dao.insertar(disney.aEntidad())
    suspend fun quitar(id: Int) = dao.eliminarPorId(id)
}
