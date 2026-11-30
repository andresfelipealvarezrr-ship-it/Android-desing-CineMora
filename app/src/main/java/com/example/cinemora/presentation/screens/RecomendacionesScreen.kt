package com.example.cinemora.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cinemora.data.repository.Contenido
import com.example.cinemora.presentation.components.Fondo
import com.example.cinemora.presentation.components.Morado
import com.example.cinemora.presentation.components.Poster
import com.example.cinemora.presentation.components.Tarjeta
import com.example.cinemora.presentation.components.TextoSecundario
import com.example.cinemora.presentation.viewmodel.RecomendacionesUiState
import com.example.cinemora.presentation.viewmodel.RecomendacionesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecomendacionesScreen(
    viewModel: RecomendacionesViewModel,
    contenidoId: Int,
    contenidoTipo: String,
    onAbrir: (Contenido) -> Unit,
    onVolver: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(contenidoId, contenidoTipo) {
        viewModel.cargar(contenidoId, contenidoTipo)
    }

    Scaffold(
        containerColor = Fondo,
        topBar = {
            TopAppBar(
                title = { Text("Recomendaciones TMDB", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Fondo)
            )
        }
    ) { padding ->
        when (val estado = uiState) {
            RecomendacionesUiState.Cargando -> EstadoCargandoRecomendaciones(Modifier.padding(padding))
            is RecomendacionesUiState.Exito -> ListaRecomendaciones(
                origen = estado.origen,
                recomendaciones = estado.contenidos,
                onAbrir = onAbrir,
                modifier = Modifier.padding(padding)
            )
            is RecomendacionesUiState.SinRecomendaciones -> EstadoRecomendaciones(
                modifier = Modifier.padding(padding),
                icono = Icons.Default.VideoLibrary,
                titulo = "Sin recomendaciones disponibles",
                mensaje = "TMDB no devolvió recomendaciones para ${estado.origen.titulo}.",
                etiquetaBoton = "Volver a consultar",
                onAccion = viewModel::reintentar
            )
            is RecomendacionesUiState.Error -> EstadoRecomendaciones(
                modifier = Modifier.padding(padding),
                icono = Icons.Default.ErrorOutline,
                titulo = "No pudimos cargar recomendaciones",
                mensaje = estado.mensaje,
                etiquetaBoton = "Reintentar",
                onAccion = viewModel::reintentar
            )
            RecomendacionesUiState.OrigenNoDisponible -> EstadoRecomendaciones(
                modifier = Modifier.padding(padding),
                icono = Icons.Default.ErrorOutline,
                titulo = "Título no disponible",
                mensaje = "El contenido ya no está guardado en Mi lista.",
                etiquetaBoton = "Volver a Mi lista",
                onAccion = onVolver
            )
        }
    }
}

@Composable
private fun EstadoCargandoRecomendaciones(modifier: Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Morado)
            Spacer(Modifier.height(14.dp))
            Text("Consultando recomendaciones reales de TMDB…", color = Color.White)
        }
    }
}

@Composable
private fun ListaRecomendaciones(
    origen: Contenido,
    recomendaciones: List<Contenido>,
    onAbrir: (Contenido) -> Unit,
    modifier: Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(Tarjeta), shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFFE1B5FF))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Porque guardaste ${origen.titulo}", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Resultados reales de TMDB; no se agregan a Mi lista automáticamente.", color = TextoSecundario, fontSize = 11.sp)
                    }
                }
            }
        }
        items(recomendaciones, key = { "${it.tipo}-${it.id}" }) { recomendacion ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onAbrir(recomendacion) },
                colors = CardDefaults.cardColors(Tarjeta),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(Modifier.fillMaxWidth().height(122.dp).padding(10.dp)) {
                    Poster(
                        recomendacion,
                        Modifier.width(72.dp).fillMaxSize().background(Color(0xFF2B2838), RoundedCornerShape(8.dp))
                    )
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${recomendacion.fechaLanzamiento.take(4)} · ${if (recomendacion.tipo == "tv") "Serie" else "Película"}",
                            color = TextoSecundario,
                            fontSize = 10.sp
                        )
                        Text(recomendacion.titulo, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(recomendacion.sinopsis, color = Color(0xFFCCC5D1), fontSize = 11.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.weight(1f))
                        Text("Ver detalle ›", color = Color(0xFFE3B8FF), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun EstadoRecomendaciones(
    modifier: Modifier,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    titulo: String,
    mensaje: String,
    etiquetaBoton: String,
    onAccion: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(Modifier.size(88.dp).background(Color(0xFF39234A), CircleShape), contentAlignment = Alignment.Center) {
            Icon(icono, null, tint = Color(0xFFE2B6FF), modifier = Modifier.size(42.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text(titulo, color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, fontSize = 17.sp)
        Spacer(Modifier.height(8.dp))
        Text(mensaje, color = TextoSecundario, textAlign = TextAlign.Center, fontSize = 12.sp)
        Spacer(Modifier.height(20.dp))
        Button(onClick = onAccion, colors = ButtonDefaults.buttonColors(Morado)) {
            Icon(Icons.Default.Refresh, null)
            Spacer(Modifier.width(7.dp))
            Text(etiquetaBoton)
        }
    }
}
