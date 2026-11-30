package com.example.cinemora.data.repository

import com.example.cinemora.data.local.MiListaDao
import com.example.cinemora.data.local.aContenido
import com.example.cinemora.data.local.aEntidadMiLista
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

interface MiListaRepository {
    val contenidos: StateFlow<List<Contenido>>
    suspend fun agregar(contenido: Contenido)
    suspend fun quitar(contenido: Contenido)
}

/** Fuente local de Mi lista. No realiza escrituras ni cambios sobre TMDB. */
class RoomMiListaRepository(
    private val miListaDao: MiListaDao,
    scope: CoroutineScope
) : MiListaRepository {
    override val contenidos: StateFlow<List<Contenido>> = miListaDao.observarContenidos()
        .map { contenidos -> contenidos.map { it.aContenido() } }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    override suspend fun agregar(contenido: Contenido) {
        miListaDao.agregar(contenido.aEntidadMiLista())
    }

    override suspend fun quitar(contenido: Contenido) {
        miListaDao.quitar(contenido.id, contenido.tipo)
    }
}
