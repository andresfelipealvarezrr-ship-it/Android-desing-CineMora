package com.example.cinemora.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinemora.data.repository.AppContainer
import com.example.cinemora.data.repository.Contenido
import com.example.cinemora.data.repository.MiListaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Filtros de Mi lista sobre los tipos que TMDB expone: `movie` y `tv`. */
enum class MiListaFiltro {
    TODOS,
    PELICULAS,
    SERIES;

    fun filtrar(contenidos: List<Contenido>): List<Contenido> = when (this) {
        TODOS -> contenidos
        PELICULAS -> contenidos.filter { it.tipo == "movie" }
        SERIES -> contenidos.filter { it.tipo == "tv" }
    }
}

class MiListaViewModel(
    private val miListaRepository: MiListaRepository = AppContainer.miListaRepository
) : ViewModel() {
    val contenidos = miListaRepository.contenidos

    private val _filtroSeleccionado = MutableStateFlow(MiListaFiltro.TODOS)
    val filtroSeleccionado: StateFlow<MiListaFiltro> = _filtroSeleccionado.asStateFlow()

    val contenidosFiltrados: StateFlow<List<Contenido>> = combine(
        contenidos,
        filtroSeleccionado
    ) { contenidos, filtro ->
        filtro.filtrar(contenidos)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MiListaFiltro.TODOS.filtrar(contenidos.value)
    )

    fun seleccionarFiltro(filtro: MiListaFiltro) {
        _filtroSeleccionado.value = filtro
    }

    fun quitar(contenido: Contenido) {
        viewModelScope.launch {
            miListaRepository.quitar(contenido)
        }
    }
}
