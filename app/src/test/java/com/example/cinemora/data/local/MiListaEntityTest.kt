package com.example.cinemora.data.local

import com.example.cinemora.data.repository.Contenido
import org.junit.Assert.assertEquals
import org.junit.Test

class MiListaEntityTest {
    @Test
    fun conservaTodosLosDatosAlConvertirEntreDominioYEntidad() {
        val contenido = Contenido(
            id = 42,
            titulo = "Título de prueba",
            sinopsis = "Sinopsis",
            fechaLanzamiento = "2026-01-01",
            puntuacion = 8.0,
            generos = listOf("Drama", "Ciencia ficción"),
            tipo = "movie",
            posterUrl = "https://example.com/poster.jpg"
        )

        assertEquals(contenido, contenido.aEntidadMiLista().aContenido())
    }
}
