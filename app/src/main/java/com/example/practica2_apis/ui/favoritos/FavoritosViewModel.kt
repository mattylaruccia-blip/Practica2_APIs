package com.example.practica2_apis.ui.favoritos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica2_apis.data.FavoritosRepository
import com.example.practica2_apis.data.local.DisneyDatabase
import com.example.practica2_apis.modelDisney.DisneyResumen
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritosUiState(
    val favoritos: List<DisneyResumen> = emptyList(),
    val cargando: Boolean = true
)

class FavoritosViewModel(application: Application) : AndroidViewModel(application) {
    private val favoritosRepositorio =
        FavoritosRepository(DisneyDatabase.obtener(application).favoritoDao())

    val uiState: StateFlow<FavoritosUiState> = favoritosRepositorio.observarFavoritos()
        .map { lista -> FavoritosUiState(favoritos = lista, cargando = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FavoritosUiState()
        )

    fun quitar(personaje: DisneyResumen) {
        viewModelScope.launch {
            favoritosRepositorio.quitar(personaje.id)
        }
    }
}
