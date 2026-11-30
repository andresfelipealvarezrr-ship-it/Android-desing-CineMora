package com.example.cinemora.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import com.example.cinemora.data.repository.Contenido
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

/** Entidad local; la clave compuesta permite el mismo id para una película y una serie. */
@Entity(tableName = "mi_lista", primaryKeys = ["id", "tipo"])
data class MiListaEntity(
    val id: Int,
    val tipo: String,
    val titulo: String,
    val sinopsis: String,
    @ColumnInfo(name = "fecha_lanzamiento") val fechaLanzamiento: String,
    val puntuacion: Double,
    @ColumnInfo(name = "generos_json") val generosJson: String,
    @ColumnInfo(name = "poster_url") val posterUrl: String?,
    @ColumnInfo(name = "agregado_en") val agregadoEn: Long = System.currentTimeMillis()
)

private val json = Json
private val generosSerializer = ListSerializer(String.serializer())

internal fun Contenido.aEntidadMiLista() = MiListaEntity(
    id = id,
    tipo = tipo,
    titulo = titulo,
    sinopsis = sinopsis,
    fechaLanzamiento = fechaLanzamiento,
    puntuacion = puntuacion,
    generosJson = json.encodeToString(generosSerializer, generos),
    posterUrl = posterUrl
)

internal fun MiListaEntity.aContenido() = Contenido(
    id = id,
    titulo = titulo,
    sinopsis = sinopsis,
    fechaLanzamiento = fechaLanzamiento,
    puntuacion = puntuacion,
    generos = json.decodeFromString(generosSerializer, generosJson),
    tipo = tipo,
    posterUrl = posterUrl
)
