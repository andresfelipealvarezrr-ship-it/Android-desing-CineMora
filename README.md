# CineMora

Aplicación Android en Jetpack Compose que muestra películas y series reales del endpoint de tendencias de TMDB. La interfaz conserva rutas tipadas de Navigation Compose y organiza el código por capas MVVM.

## Arquitectura aplicada

La fuente del catálogo es exclusivamente TMDB. No hay películas escritas a mano ni enlaces de video de Archive.org.

~~~mermaid
sequenceDiagram
    participant H as HomeScreen
    participant V as HomeViewModel
    participant R as TmdbCatalogoRepository
    participant A as TmdbApi (Retrofit)
    participant T as API TMDB

    H->>V: observa uiState: StateFlow
    V->>R: obtenerCatalogo()
    R->>A: obtenerTendencias()
    A->>T: GET /3/trending/all/day
    T-->>A: JSON
    A-->>R: DTO serializables
    R-->>V: Exito, Vacio o Error
    V-->>H: HomeUiState
~~~

El detalle y los tráileres siguen la misma separación. La pantalla de tráiler solicita a su ViewModel; este pide al repositorio los videos de TMDB. Entre los videos de YouTube devueltos, la aplicación prefiere el primer tráiler oficial; si no hay uno, elige el primer tráiler y, si tampoco hay tráileres, el primer video de YouTube disponible. Si no hay videos de YouTube, muestra que no hay video disponible.

**Mi lista** se guarda localmente con Room. Sus filtros **Todos**, **Películas** y **Series** se calculan sobre el flujo local, por lo que no alteran los datos guardados. La lista nunca escribe en TMDB.

La aplicación no implementa un CRUD remoto propio ni un backend para crear, editar o eliminar contenidos remotos. Las operaciones de consultar, agregar y quitar de Mi lista se realizan sobre la base local de Room; las llamadas a TMDB son de consulta.

Desde cada título guardado se puede abrir **Similares**. La pantalla de recomendaciones consulta uno de estos endpoints reales según el tipo del título:

- `GET /3/movie/{id}/recommendations`
- `GET /3/tv/{id}/recommendations`

Los resultados no se agregan a Mi lista de forma automática; se pueden abrir y guardar manualmente desde su detalle.

## Configuración

1. Abre el proyecto con Android Studio y espera la sincronización de Gradle.
2. En el archivo local local.properties, agrega tu token de lectura de TMDB (v4):

   ~~~properties
   TMDB_ACCESS_TOKEN=pega_aqui_tu_token_v4
   ~~~

3. No subas ese archivo: el repositorio lo ignora con .gitignore.
4. Ejecuta la app y abre **Inicio**. El encabezado “CATÁLOGO EN VIVO · TMDB” y las tarjetas con títulos actuales confirman que la respuesta viene de la API.

El token se transforma en BuildConfig.TMDB_ACCESS_TOKEN durante la compilación. No se deja escrito en Kotlin ni se imprime en logs.

## Estados de Inicio

- **Cargando:** se muestra mientras Retrofit consulta TMDB.
- **Éxito:** se muestran películas y series de la respuesta.
- **Vacío:** se explica que TMDB respondió sin elementos.
- **Error:** se informa una credencial ausente/rechazada, falta de conexión u otro error HTTP, con botón **Reintentar**.

No se presentan elementos de ejemplo como reemplazo de una consulta fallida.

## Estados de recomendaciones

- **Carga:** se indica mientras TMDB consulta títulos similares al contenido guardado seleccionado.
- **Éxito:** se muestran resultados reales de TMDB, que se pueden abrir.
- **Sin recomendaciones:** TMDB respondió correctamente sin títulos para el origen; se puede volver a consultar.
- **Error:** se diferencia una credencial ausente, problemas HTTP o una conexión fallida, y se ofrece **Reintentar**.

## Alcance de las acciones

- **Mi lista:** Room conserva los títulos agregados al cerrar y reabrir la app. La clave compuesta `id + tipo` evita duplicados, incluso si una película y una serie comparten el mismo identificador. No modifica TMDB.
- **Filtros:** Todos, Películas y Series son una vista reactiva de la misma lista local; cambiar de filtro no elimina ni edita elementos.
- **Recomendaciones:** solo se consultan desde un título guardado y proceden de TMDB. No se usan datos de reemplazo ni se agregan automáticamente a Room.
- **Agregar:** permanece como destino de navegación, pero informa que TMDB no permite crear títulos desde esta app.
- **Reproducir película:** se retiró porque TMDB no proporciona enlaces de streaming completos y el antiguo catálogo local ya no existe. **Ver tráiler** permanece cuando TMDB devuelve un video de YouTube.
- **Dónde ver:** abre una búsqueda externa de JustWatch; no representa reproducción dentro de CineMora.

Consulta [docs/arquitectura_y_flujo.md](docs/arquitectura_y_flujo.md) para la estructura y el recorrido técnico completo.
