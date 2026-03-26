# Exploration: Explora los últimos programas = Últimos videos de "En directo"

## Objetivo

La sección "Explora los últimos programas" debe mostrar **los últimos videos subidos a la página "En directo"** de la aplicación, alineada con el backend [backend.bigtv.gal](https://backend.bigtv.gal/).

## Estado actual del backend

- **TV Live / BiGTv directos**: Canales de streaming en directo (HLS, DASH, RTMP).
- **Genre (por fecha)**: Contenido tipo "BiG Orientación DD/MM/YY" — cada fecha es un género.
- **En directo en la app** = `GenreFragment` (bottom nav "EN DIRECTO") = "BiGtv en Directo".
- El contenido de "En directo" viene de varias fuentes según prioridad (ver abajo).

## Estado actual en la app

### Navegación

| Tab bottom nav | Fragment       | Título           |
|----------------|----------------|------------------|
| 0 Inicio       | HomeFragment   | —                |
| 1 Hilo Musical | MoviesFragment | —                |
| 2 **EN DIRECTO** | **GenreFragment** | BiGtv en Directo |
| 3 A la Carta   | CountryFragment| —                |
| 4 Favorito     | FavoriteFragment| —               |

### Fuentes de "En directo" (GenreFragment)

GenreFragment obtiene su contenido en este orden:

1. **features_genre_and_movie** (de `home_content_for_android`) — videos por género (fechas BiG Orientación). Se hace flat, se ordena por `release` desc.
2. Si vacío: **content_by_genre_id** (40 géneros en paralelo) — videos por género.
3. Si vacío: **all_tv_channel_by_category** — canales live, luego `featured_tv_channel` API.
4. Si hay canales: `applyChannelsToList` ordena por `created_at`/`updated_at` via `HelperUtils.sortCommonModelsByReleaseDateDesc` (usa `model.setReleaseDate(ch.getCreatedAt())`).

### "Explora los últimos programas" actual

- **Implementación actual**: `applyUltimasPeliculasToCarousel(homeContent)` — usa **solo** `latest_movies`.
- **Spec actual** (`openspec/specs/home/spec.md`): contenido exclusivo de últimas películas (BiG Orientación), sin series ni hilos.
- **Change archivado** (`2026-03-23-fix-explora-ultimos-programas`): se pasó de mostrar directos a mostrar latest_movies.

## Áreas afectadas

- `app/.../fragments/HomeFragment.java` — `populateViews`, `applyUltimasPeliculasToCarousel`, posible nueva lógica o llamada API.
- `app/.../utils/HelperUtils.java` — `sortChannelsByDateDesc` ya existe; `sortCommonModelsByReleaseDateDesc` para videos.
- `app/.../models/home_content/HomeContent.java` — `featuredTvChannel`, `featuresGenreAndMovie`.
- `app/.../network/apis/LiveTvApi.java` — `getLiveTvCategories`, `getFeaturedTV`.
- `app/.../nav_fragments/GenreFragment.java` — referencia de lógica de extracción (no modificar directamente).

## Interpretación de "últimos videos subidos a En directo"

Hay dos fuentes distintas:

| Fuente                            | Tipo     | Campo orden | API                                         |
|-----------------------------------|----------|-------------|---------------------------------------------|
| features_genre_and_movie (videos)  | VOD      | `release`   | home_content_for_android (ya cargado)       |
| all_tv_channel / featured_tv      | Canales  | `created_at`/`updated_at` | all_tv_channel_by_category, featured_tv_channel |

## Enfoques

### 1. Espejar fuentes de GenreFragment (recomendado)

Usar la misma prioridad que "En directo":

1. Extraer videos de `features_genre_and_movie` (home_content ya cargado).
2. Ordenar por `release` desc, tomar 6.
3. Si vacío: llamar `all_tv_channel_by_category`, aplanar canales, `HelperUtils.sortChannelsByDateDesc`, tomar 6.
4. Si sigue vacío: `featured_tv_channel` (de home_content o API), tomar 6.
5. Construir slides con `actionType="movie"|"tvseries"|"tv"` según corresponda.

**Pros**: Coherente con la página "En directo". Usa home_content si hay datos (sin API extra).  
**Contras**: Llamada API extra si no hay videos en features_genre_and_movie.  
**Esfuerzo**: Medio.

### 2. Solo videos de features_genre_and_movie

- Extraer de `features_genre_and_movie`, ordenar por `release` desc, máx. 6.
- Sin canales. Si vacío → ocultar sección.

**Pros**: Sin APIs extra. Mismo origen principal que En directo.  
**Contras**: No incluye canales cuando En directo los muestra por fallback.  
**Esfuerzo**: Bajo.

### 3. Solo canales live (all_tv_channel_by_category)

- Llamar `getLiveTvCategories`, aplanar canales, `sortChannelsByDateDesc`, 6 items.
- Fallback a `getFeaturedTV` si vacío.

**Pros**: Muestra solo "directos" (canales).  
**Contras**: No muestra videos BiG Orientación; En directo prioriza videos sobre canales.  
**Esfuerzo**: Medio (igual que el change archivado que se revirtió conceptualmente).

### 4. Mezcla: videos + canales con prioridad

- features_genre_and_movie (6) como principal.
- Si < 6: completar con canales (ordenados por created_at) hasta 6.
- Requiere definir orden unificado (release vs created_at son formatos distintos).

**Pros**: Siempre hay contenido variado.  
**Contras**: Complejidad de ordenación y posible mezcla confusa de tipos.  
**Esfuerzo**: Alto.

## Recomendación

**Enfoque 1** (espejar GenreFragment): usar las mismas fuentes y prioridad que la página "En directo", limitando a 6 ítems:

1. **Primero**: videos de `features_genre_and_movie` (orden por `release` desc).
2. **Si vacío**: canales de `all_tv_channel_by_category` (orden por `created_at`/`updated_at` desc).
3. **Si vacío**: `featured_tv_channel` de home_content.

Ventajas: alineación con En directo, reutiliza home_content cuando hay datos, y `HelperUtils.sortChannelsByDateDesc` ya existe para canales.

## Riesgos

- `FeaturedTvChannel` no tiene `created_at`; si se usa como fallback, el orden depende del backend.
- `features_genre_and_movie` puede coincidir parcialmente con `latest_movies`; si el usuario espera un contenido distinto, habría que validar con datos reales.
- Una API extra (`all_tv_channel_by_category`) cuando no hay videos puede añadir ~1–2 s de carga.

## Listo para proposal

Sí. Objetivo claro: mostrar los últimos 6 ítems del contenido de "En directo" (GenreFragment), priorizando videos y usando canales como fallback.
