package com.example.cinemora.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MiListaDaoTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "cinemora-room-test.db"

    @Before
    fun prepararBaseDeDatos() {
        context.deleteDatabase(databaseName)
    }

    @After
    fun limpiarBaseDeDatos() {
        context.deleteDatabase(databaseName)
    }

    @Test
    fun persisteAlReabrirEvitaDuplicadosYPermiteQuitar() = runBlocking {
        val pelicula = contenido(id = 42, tipo = "movie", titulo = "Película")
        val serieConMismoId = contenido(id = 42, tipo = "tv", titulo = "Serie")

        val baseInicial = crearBaseDeDatos()
        try {
            val dao = baseInicial.miListaDao()
            dao.agregar(pelicula)
            dao.agregar(pelicula)
            dao.agregar(serieConMismoId)

            assertEquals(2, dao.observarContenidos().first().size)
        } finally {
            baseInicial.close()
        }

        val baseReabierta = crearBaseDeDatos()
        try {
            val dao = baseReabierta.miListaDao()
            val contenidosPersistidos = dao.observarContenidos().first()

            assertEquals(2, contenidosPersistidos.size)
            assertTrue(contenidosPersistidos.any { it.id == 42 && it.tipo == "movie" })
            assertTrue(contenidosPersistidos.any { it.id == 42 && it.tipo == "tv" })

            dao.quitar(42, "movie")
            assertEquals(1, dao.observarContenidos().first().size)
        } finally {
            baseReabierta.close()
        }
    }

    private fun crearBaseDeDatos(): CineMoraDatabase = Room.databaseBuilder(
        context,
        CineMoraDatabase::class.java,
        databaseName
    ).build()

    private fun contenido(id: Int, tipo: String, titulo: String) = MiListaEntity(
        id = id,
        tipo = tipo,
        titulo = titulo,
        sinopsis = "Sinopsis",
        fechaLanzamiento = "2026-01-01",
        puntuacion = 8.0,
        generosJson = "[\"Drama\"]",
        posterUrl = null,
        agregadoEn = 1L
    )
}
