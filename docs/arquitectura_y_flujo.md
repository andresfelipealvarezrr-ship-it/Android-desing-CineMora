# Arquitectura y flujo de CineMora

## Estructura real

~~~text
com.example.cinemora/
├── data/
│   ├── api/
│   │   └── TmdbApi.kt
│   ├── dto/
│   │   └── TmdbDtos.kt
│   ├── local/
│   │   ├── CineMoraDatabase.kt
│   │   ├── MiListaDao.kt
│   │   └── MiListaEntity.kt
│   ├── network/
│   │   └── TmdbNetwork.kt
│   └── repository/
│       ├── AppContainer.kt
│       ├── CatalogoRepository.kt
│       ├── TmdbCatalogoRepository.kt
│       ├── MiListaRepository.kt
│       └── Contenido.kt
├── presentation/
│   ├── components/
│   │   └── CineComponents.kt
│   ├── navigation/
│   │   └── CineMoraDestination.kt
│   ├── screens/
│   │   ├── CineMoraApp.kt
│   │   ├── HomeScreen.kt
│   │   ├── DetalleScreen.kt
│   │   ├── MiListaScreen.kt
│   │   ├── RecomendacionesScreen.kt
│   │   ├── AgregarContenidoScreen.kt
│   │   ├── TrailerPlayerScreen.kt
│   │   └── ProfileScreen.kt
│   └── viewmodel/
│       ├── HomeViewModel.kt
│       ├── DetalleViewModel.kt
│       ├── MiListaViewModel.kt
│       ├── RecomendacionesViewModel.kt
│       ├── AgregarContenidoViewModel.kt
│       └── TrailerPlayerViewModel.kt
├── ui/theme/
│   ├── Color.kt
│   ├── Theme.kt
│   └── Type.kt
├── CineMoraApplication.kt
└── MainActivity.kt
~~~

## Responsabilidades

| Capa | Responsabilidad |
| --- | --- |
| presentation/screens | Dibuja Compose y reacciona a estados, sin llamar HTTP. |
| presentation/viewmodel | Inicia casos de uso con viewModelScope y expone StateFlow. |
| data/repository | Define contratos, traduce DTO a Contenido, conserva en memoria de sesión los resultados remotos que se pueden abrir y modela errores. |
| data/api | Declara los endpoints Retrofit de TMDB. |
| data/network | Configura base URL, Json de Kotlinx Serialization, OkHttp y el encabezado Bearer. |
| data/dto | Representa JSON real de TMDB con Serializable y SerialName. |
| data/local | Room define la entidad de Mi lista, su DAO y la base SQLite privada del dispositivo. |

AppContainer realiza la inyección manual. CineMoraApplication lo inicializa con el contexto de aplicación para crear Room, mientras que las pantallas solo reciben ViewModels y nunca acceden a Retrofit o Room directamente.

## Recorrido de Inicio

~~~mermaid
flowchart LR
    HS[HomeScreen] -->|observa uiState| HVM[HomeViewModel]
    HVM -->|viewModelScope| CR[CatalogoRepository]
    CR -->|implementación| TR[TmdbCatalogoRepository]
    TR --> API[TmdbApi Retrofit]
    API --> NET[TmdbNetwork + OkHttp]
    NET --> TMDB[TMDB /3/trending/all/day]
    TMDB -->|JSON| DTO[TmdbTrendingResponseDto]
    DTO -->|mapeo| TR
    TR -->|Exito / Vacio / Error| HVM
    HVM -->|StateFlow HomeUiState| HS
~~~

1. HomeViewModel inicia cargarCatalogo() al crearse y publica Cargando.
2. TmdbCatalogoRepository comprueba que exista el token y llama al endpoint Retrofit.
3. Retrofit usa OkHttp para enviar el Bearer y Kotlinx Serialization para deserializar los DTO.
4. El repositorio mapea películas y series a Contenido, sin mezclar títulos locales.
5. El ViewModel publica Exito, Vacio o Error. HomeScreen compone el estado correspondiente y permite reintentar los dos últimos casos.

Los mensajes HTTP distinguen, entre otros, 401/403 (credencial), 429 (límite de TMDB) y problemas de conexión. El interceptor no registra la cabecera ni el token.

## Mi lista local y filtros

MiListaRepository está implementado por RoomMiListaRepository. Expone un StateFlow de Contenido mapeado desde MiListaEntity y ejecuta las escrituras mediante MiListaDao. La tabla `mi_lista` usa la clave primaria compuesta `(id, tipo)` y `OnConflictStrategy.IGNORE`; por eso no duplica un título guardado y permite que coincidan los identificadores de una película y una serie.

MiListaViewModel combina ese StateFlow con el filtro seleccionado. Todos devuelve la lista completa, Películas compara `tipo == "movie"` y Series compara `tipo == "tv"`. Estas operaciones son vistas derivadas: no cambian Room.

~~~mermaid
flowchart LR
    MLS[MiListaScreen] --> MVM[MiListaViewModel]
    MVM --> MLR[MiListaRepository]
    MLR --> DAO[MiListaDao]
    DAO --> DB[(Room / SQLite)]
    DB -->|Flow| DAO
    DAO -->|StateFlow de Contenido| MVM
~~~

## Recomendaciones y navegación

Las rutas de CineMoraDestination.kt se mantienen tipadas con Serializable. Inicio y Mi lista navegan con Detalle(id, tipo), y Detalle abre Trailer(id, tipo). Desde Mi lista, el botón **Similares** abre Recomendaciones(id, tipo).

Al regresar desde Detalle se llama a `navigateUp()`: se vuelve a la pantalla anterior de la pila, que puede ser Inicio, Mi lista o Recomendaciones según el recorrido realizado.

RecomendacionesViewModel recupera el origen desde MiListaRepository y pide `obtenerRecomendaciones` a CatalogoRepository. TmdbCatalogoRepository selecciona `GET /3/movie/{id}/recommendations` o `GET /3/tv/{id}/recommendations`, mapea la respuesta real y guarda sus resultados solo en la caché remota de la sesión para que DetalleViewModel pueda abrirlos. No inserta recomendaciones en Room.

~~~mermaid
flowchart TD
    I[Inicio] -->|Detalle id/tipo| D[Detalle]
    L[Mi lista] -->|Detalle id/tipo| D
    L -->|Similares id/tipo| R[Recomendaciones]
    R -->|Detalle id/tipo| D
    D -->|Trailer id/tipo| T[Tráiler]
    D -->|navigateUp| A{Pantalla anterior según el recorrido}
    A -->|Abierto desde Inicio| I
    A -->|Abierto desde Mi lista| L
    A -->|Abierto desde Recomendaciones| R
    T -->|navigateUp| D
~~~

TrailerPlayerViewModel solicita al repositorio los videos de movie/{id}/videos o tv/{id}/videos y comunica Cargando, Disponible, NoDisponible o Error. El repositorio filtra los videos de YouTube y selecciona, en este orden: el primer tráiler oficial, el primer tráiler o el primer video disponible de YouTube. Si no hay ninguno, devuelve NoDisponible. La pantalla no inventa identificadores de video.

RecomendacionesScreen comunica Cargando, Éxito, Sin recomendaciones, Error u Origen no disponible. Los estados Sin recomendaciones y Error permiten volver a consultar; Error también muestra el mensaje de conexión o HTTP entregado por el repositorio.

## Credencial y demostración en clase

1. Mantén TMDB_ACCESS_TOKEN en local.properties, nunca en Kotlin.
2. Sincroniza, ejecuta y activa conexión.
3. En Inicio observa el indicador de carga y luego tarjetas que cambian al consultar tendencias de TMDB.
4. Abre un detalle: título, póster, sinopsis, género y puntuación proceden del DTO remoto.
5. Guarda un título, entra en **Mi lista** y pulsa **Similares** para demostrar los endpoints de recomendaciones.
6. Pulsa una recomendación para abrir su detalle y vuelve; no aparecerá en Mi lista hasta que la agregues manualmente.
7. Pulsa **Ver tráiler** para demostrar el endpoint de videos.
8. Desactiva la red o reemplaza temporalmente el token local por un valor inválido: Inicio o Recomendaciones debe mostrar un error y **Reintentar**, sin títulos de ejemplo.

No copies una credencial al README, capturas ni consola.

## Límites deliberados

TMDB es una fuente de metadatos y no da una URL de reproducción completa. Por eso se eliminó el reproductor de archivos Archive.org y se conserva la reproducción del video de YouTube seleccionado entre los resultados de TMDB según la prioridad descrita arriba.

Room persiste únicamente Mi lista en el dispositivo. Borrar los datos de la aplicación o desinstalarla elimina esa base local; ni Room ni los filtros modifican la información de TMDB.

La aplicación no implementa un CRUD remoto propio ni un backend para crear, editar o eliminar contenidos remotos. MiListaDao permite consultar, agregar y quitar contenidos en Room; TmdbApi declara únicamente endpoints GET de consulta.
