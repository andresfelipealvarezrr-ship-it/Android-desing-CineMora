package com.example.cinemora.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinemora.data.repository.AppContainer
import com.example.cinemora.data.repository.CatalogoRepository
import com.example.cinemora.data.repository.Contenido
import com.example.cinemora.data.repository.MiListaRepository
import com.example.cinemora.data.repository.ResultadoRecomendaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RecomendacionesUiState {
    data object Cargando : RecomendacionesUiState
    data class Exito(val origen: Contenido, val contenidos: List<Contenido>) : RecomendacionesUiState
    data class SinRecomendaciones(val origen: Contenido) : RecomendacionesUiState
    data class Error(val origen: Contenido?, val mensaje: String) : RecomendacionesUiState
    data object OrigenNoDisponible : RecomendacionesUiState
}

class RecomendacionesViewModel(
    private val catalogoRepository: CatalogoRepository = AppContainer.catalogoRepository,
    private val miListaRepository: MiListaRepository = AppContainer.miListaRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<RecomendacionesUiState>(RecomendacionesUiState.Cargando)
    val uiState: StateFlow<RecomendacionesUiState> = _uiState.asStateFlow()

    private var origenActual: Contenido? = null

    fun cargar(contenidoId: Int, contenidoTipo: String) {
        val origen = miListaRepository.contenidos.value.firstOrNull {
            it.id == contenidoId && it.tipo == contenidoTipo
        }
        if (origen == null) {
            _uiState.value = RecomendacionesUiState.OrigenNoDisponible
            return
        }
        consultar(origen)
    }

    fun reintentar() {
        origenActual?.let(::consultar)
    }

    private fun consultar(origen: Contenido) {
        origenActual = origen
        viewModelScope.launch {
            _uiState.value = RecomendacionesUiState.Cargando
            _uiState.value = when (val resultado = catalogoRepository.obtenerRecomendaciones(origen)) {
                is ResultadoRecomendaciones.Exito -> RecomendacionesUiState.Exito(
                    origen,
                    resultado.contenidos
                )
                ResultadoRecomendaciones.SinRecomendaciones -> {
                    RecomendacionesUiState.SinRecomendaciones(origen)
                }
                is ResultadoRecomendaciones.Error -> RecomendacionesUiState.Error(
                    origen,
                    resultado.mensaje
                )
            }
        }
    }
}
