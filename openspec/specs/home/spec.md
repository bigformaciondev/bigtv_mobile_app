# Home — Sección "Explora los últimos programas"

## Requirements

### Requirement: Contenido de la página "En directo"

La sección "Explora los últimos programas" SHALL mostrar los **últimos videos subidos a la página "En directo"** (GenreFragment), con la misma cadena de fuentes y prioridad.

Fuentes (en orden):
1. `features_genre_and_movie` (videos) — orden por `release` descendente.
2. Si vacío: `latest_movies` (BiG Orientación) — fallback para compatibilidad.
3. Si vacío: `all_tv_channel_by_category` (canales) — orden por `created_at`/`updated_at` descendente.
4. Si vacío: `featured_tv_channel` de home_content.

El carrusel MAY incluir películas, series y canales (`actionType` movie/tvseries/tv). Límite: máximo 6 items.

### Requirement: Ocultar sección si vacía

Cuando todas las fuentes estén vacías, el sistema MUST ocultar la sección (`sliderLayout.setVisibility(View.GONE)`).
