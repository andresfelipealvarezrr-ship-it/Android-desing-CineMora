package com.example.cinemora.data.repository

import com.example.cinemora.data.api.TmdbApi
import com.example.cinemora.data.dto.TmdbTrendingResponseDto
import com.example.cinemora.data.dto.TmdbContenidoDto
import com.example.cinemora.data.dto.TmdbVideosResponseDto
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class TmdbCatalogoRepositoryTest {
    @Test
    fun publicaErrorCuandoFallaLaConexion() = runBlocking {
        val repository = TmdbCatalogoRepository(
            api = ApiSinConexion,
            tokenConfigurado = { true }
        )

        val resultado = repository.obtenerCatalogo()

        assertTrue(resultado is ResultadoCatalogo.Error)
        assertTrue((resultado as ResultadoCatalogo.Error).mensaje.contains("conectar"))
    }

    @Test
    fun obtieneRecomendacionesDePeliculaYLasDejaDisponiblesParaDetalle() = runBlocking {
        val repository = TmdbCatalogoRepository(
            api = ApiConRecomendacion,
            tokenConfigurado = { true }
        )
        val origen = Contenido(1, "Origen", "Sinopsis", "2026-01-01", 7.0, emptyList(), "movie")

        val resultado = repository.obtenerRecomendaciones(origen)

        assertTrue(resultado is ResultadoRecomendaciones.Exito)
        val recomendacion = (resultado as ResultadoRecomendaciones.Exito).contenidos.single()
        assertEquals("movie", recomendacion.tipo)
        assertEquals(recomendacion, repository.buscarContenido(recomendacion.id, recomendacion.tipo))
    }

    @Test
    fun comunicaCuandoTmdbNoTieneRecomendacionesParaUnaSerie() = runBlocking {
        val repository = TmdbCatalogoRepository(
            api = ApiConRecomendacion,
            tokenConfigurado = { true }
        )
        val origen = Contenido(3, "Serie origen", "Sinopsis", "2026-01-01", 7.0, emptyList(), "tv")

        val resultado = repository.obtenerRecomendaciones(origen)

        assertEquals(ResultadoRecomendaciones.SinRecomendaciones, resultado)
    }

    private object ApiSinConexion : TmdbApi {
        override suspend fun obtenerTendencias(language: String): Response<TmdbTrendingResponseDto> =
            throw IOException("Sin red")

        override suspend fun obtenerVideosDePelicula(
            id: Int,
            language: String
        ): Response<TmdbVideosResponseDto> = throw IOException("Sin red")

        override suspend fun obtenerVideosDeSerie(
            id: Int,
            language: String
        ): Response<TmdbVideosResponseDto> = throw IOException("Sin red")

        override suspend fun obtenerRecomendacionesDePelicula(
            id: Int,
            language: String
        ): Response<TmdbTrendingResponseDto> = throw IOException("Sin red")

        override suspend fun obtenerRecomendacionesDeSerie(
            id: Int,
            language: String
        ): Response<TmdbTrendingResponseDto> = throw IOException("Sin red")
    }

    private object ApiConRecomendacion : TmdbApi {
        override suspend fun obtenerTendencias(language: String): Response<TmdbTrendingResponseDto> =
            Response.success(TmdbTrendingResponseDto())

        override suspend fun obtenerVideosDePelicula(id: Int, language: String): Response<TmdbVideosResponseDto> =
            Response.success(TmdbVideosResponseDto(id))

        override suspend fun obtenerVideosDeSerie(id: Int, language: String): Response<TmdbVideosResponseDto> =
            Response.success(TmdbVideosResponseDto(id))

        override suspend fun obtenerRecomendacionesDePelicula(
            id: Int,
            language: String
        ): Response<TmdbTrendingResponseDto> = Response.success(
            TmdbTrendingResponseDto(
                results = listOf(
                    TmdbContenidoDto(
                        id = 2,
                        title = "Recomendada",
                        overview = "Sinopsis recomendada",
                        releaseDate = "2025-02-02",
                        voteAverage = 8.0
                    )
                )
            )
        )

        override suspend fun obtenerRecomendacionesDeSerie(
            id: Int,
            language: String
        ): Response<TmdbTrendingResponseDto> = Response.success(TmdbTrendingResponseDto())
    }
}
