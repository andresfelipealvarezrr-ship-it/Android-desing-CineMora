package com.example.cinemora.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import com.example.cinemora.presentation.components.*
import com.example.cinemora.presentation.viewmodel.MiListaFiltro
import com.example.cinemora.presentation.viewmodel.MiListaViewModel

@Composable
fun MiListaScreen(
    viewModel: MiListaViewModel,
    onAbrir: (Contenido) -> Unit,
    onRecomendar: (Contenido) -> Unit,
    onExplorar: () -> Unit
) {
    val contenidos by viewModel.contenidos.collectAsStateWithLifecycle()
    val filtroSeleccionado by viewModel.filtroSeleccionado.collectAsStateWithLifecycle()
    val lista by viewModel.contenidosFiltrados.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        BrandHeader()
        Column(Modifier.padding(horizontal = 14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column { Text("Mi lista", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 25.sp); Text("Guardado en este dispositivo", color = Color(0xFFE1B8FA), fontSize = 12.sp) }
                Spacer(Modifier.weight(1f)); Surface(color = Tarjeta, shape = CircleShape) { Icon(Icons.Default.FilterList, "Filtrar", tint = TextoSecundario, modifier = Modifier.padding(10.dp)) }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                FilterChip(
                    selected = filtroSeleccionado == MiListaFiltro.TODOS,
                    onClick = { viewModel.seleccionarFiltro(MiListaFiltro.TODOS) },
                    label = { Text("Todos (${contenidos.size})", fontSize = 10.sp) }
                )
                FilterChip(
                    selected = filtroSeleccionado == MiListaFiltro.PELICULAS,
                    onClick = { viewModel.seleccionarFiltro(MiListaFiltro.PELICULAS) },
                    label = { Text("Películas", fontSize = 10.sp) }
                )
                FilterChip(
                    selected = filtroSeleccionado == MiListaFiltro.SERIES,
                    onClick = { viewModel.seleccionarFiltro(MiListaFiltro.SERIES) },
                    label = { Text("Series", fontSize = 10.sp) }
                )
            }
            Spacer(Modifier.height(12.dp))
        }
        if (contenidos.isEmpty()) {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)) {
                item {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(top = 18.dp)) {
                        Box(Modifier.size(104.dp).background(Color(0xFF39234A), CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.VideoLibrary, null, tint = Color(0xFFE2B6FF), modifier = Modifier.size(50.dp)) }
                        Spacer(Modifier.height(22.dp)); Text("Todavía no has guardado\ncontenidos", color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, fontSize = 17.sp)
                        Spacer(Modifier.height(9.dp)); Text("Explora el catálogo de TMDB y guarda títulos en este dispositivo. Mi lista no modifica la información de TMDB.", color = TextoSecundario, textAlign = TextAlign.Center, fontSize = 12.sp, lineHeight = 17.sp)
                        Spacer(Modifier.height(22.dp)); Button(onClick = onExplorar, modifier = Modifier.fillMaxWidth().height(48.dp), colors = ButtonDefaults.buttonColors(Morado), shape = RoundedCornerShape(24.dp)) { Icon(Icons.Default.Explore, null); Spacer(Modifier.width(7.dp)); Text("Explorar catálogo", fontWeight = FontWeight.Bold) }
                        Spacer(Modifier.height(24.dp))
                    }
                }
                item { RecommendationCard() }
            }
        } else if (lista.isEmpty()) {
            ListaSinResultados(filtroSeleccionado)
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(lista, key = { "${it.tipo}-${it.id}" }) { item ->
                    Card(Modifier.fillMaxWidth().clickable { onAbrir(item) }, colors = CardDefaults.cardColors(Tarjeta), shape = RoundedCornerShape(12.dp)) {
                        Column(Modifier.fillMaxWidth()) {
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 108.dp).padding(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Poster(
                                    item,
                                    Modifier.width(72.dp).height(108.dp)
                                        .background(Color(0xFF2B2838), RoundedCornerShape(8.dp))
                                )
                                Spacer(Modifier.width(11.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("${item.fechaLanzamiento.take(4)} · ${item.tipo}", color = TextoSecundario, fontSize = 9.sp)
                                    Text(
                                        item.titulo,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        item.sinopsis,
                                        color = Color(0xFFCCC5D1),
                                        fontSize = 10.sp,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text("Ver detalle ›", color = Color(0xFFE3B8FF), fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                }
                            }
                            HorizontalDivider(color = Color(0xFF302D37))
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = { onRecomendar(item) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp)
                                ) {
                                    Icon(Icons.Default.AutoAwesome, "Ver similares", modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Similares", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                TextButton(
                                    onClick = { viewModel.quitar(item) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp)
                                ) {
                                    Icon(Icons.Default.BookmarkRemove, "Quitar de Mi lista", modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Quitar", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
                item { RecommendationCard() }
            }
        }
    }
}

@Composable
private fun ListaSinResultados(filtro: MiListaFiltro) {
    val tipo = if (filtro == MiListaFiltro.PELICULAS) "películas" else "series"

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(88.dp).background(Color(0xFF39234A), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.FilterList, null, tint = Color(0xFFE2B6FF), modifier = Modifier.size(42.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "No hay $tipo en Mi lista",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            fontSize = 17.sp
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Prueba con otro filtro para ver los contenidos guardados.",
            color = TextoSecundario,
            textAlign = TextAlign.Center,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
    }
}

@Composable
private fun RecommendationCard() {
    Card(colors = CardDefaults.cardColors(Tarjeta), shape = RoundedCornerShape(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Color(0xFF3B2450), shape = CircleShape) { Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFFE1B5FF), modifier = Modifier.padding(10.dp)) }
            Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Text("Recomendaciones de TMDB", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp); Text("En un título guardado, pulsa Similares para consultar recomendaciones reales.", color = TextoSecundario, fontSize = 10.sp) }
            Text("Local", color = Color(0xFFE1B5FF), fontSize = 10.sp)
        }
    }
}
