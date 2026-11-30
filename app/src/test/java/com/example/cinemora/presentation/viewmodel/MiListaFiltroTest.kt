package com.example.cinemora.presentation.viewmodel

import com.example.cinemora.data.repository.Contenido
import org.junit.Assert.assertEquals
import org.junit.Test

class MiListaFiltroTest {
    private val pelicula = contenido(id = 1, tipo = "movie")
    private val serie = contenido(id = 2, tipo = "tv")

    @Test
    fun todosConservaLosContenidosSinModificarlos() {
        val contenidos = listOf(pelicula, serie)

        assertEquals(contenidos, MiListaFiltro.TODOS.filtrar(contenidos))
    }

    @Test
    fun peliculasIncluyeSoloElTipoMovie() {
        assertEquals(listOf(pelicula), MiListaFiltro.PELICULAS.filtrar(listOf(pelicula, serie)))
    }

    @Test
    fun seriesIncluyeSoloElTipoTv() {
        assertEquals(listOf(serie), MiListaFiltro.SERIES.filtrar(listOf(pelicula, serie)))
    }

    private fun contenido(id: Int, tipo: String) = Contenido(
        id = id,
        titulo = "Contenido $id",
        sinopsis = "Sinopsis",
        fechaLanzamiento = "2026-01-01",
        puntuacion = 8.0,
        generos = emptyList(),
        tipo = tipo
    )
}
