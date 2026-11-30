package com.example.practica2_apis.ui.disney

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica2_apis.data.DisneyRepository
import com.example.practica2_apis.data.FavoritosRepository
import com.example.practica2_apis.data.local.DisneyDatabase
import com.example.practica2_apis.modelDisney.DisneyCharacter
import com.example.practica2_apis.modelDisney.DisneyResumen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DisneyState {
    data object Loading : DisneyState
    data class Content(
        val page: Int,
        val response: DisneyCharacter,
        val favoritosIds: Set<Int> = emptySet()
    ) : DisneyState
    data class Error(val page: Int) : DisneyState
}

class DisneyViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DisneyRepository.instance
    private val favoritosRepository =
        FavoritosRepository(DisneyDatabase.obtener(application).favoritoDao())

    private val apiState = MutableStateFlow<DisneyState>(DisneyState.Loading)

    val state: StateFlow<DisneyState> = combine(
        apiState,
        favoritosRepository.observarIds()
    ) { estadoApi, ids ->
        if (estadoApi is DisneyState.Content) {
            estadoApi.copy(favoritosIds = ids)
        } else {
            estadoApi
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DisneyState.Loading
    )

    init {
        load(1)
    }

    fun load(page: Int) {
        apiState.value = DisneyState.Loading
        viewModelScope.launch {
            apiState.value = try {
                DisneyState.Content(page, repository.characters(page))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DisneyState.Error(page)
            }
        }
    }

    fun alternarFavorito(personaje: DisneyResumen) {
        val current = state.value
        val esFavorito = current is DisneyState.Content && personaje.id in current.favoritosIds
        viewModelScope.launch {
            if (esFavorito) {
                favoritosRepository.quitar(personaje.id)
            } else {
                favoritosRepository.agregar(personaje)
            }
        }
    }
}
