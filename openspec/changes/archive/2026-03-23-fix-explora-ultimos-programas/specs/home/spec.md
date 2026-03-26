# Delta for Home — Sección "Explora los últimos programas"

## ADDED Requirements

### Requirement: Contenido exclusivo de directos

La sección "Explora los últimos programas" SHALL mostrar únicamente canales de TV en directo. El sistema MUST NOT incluir películas ni series (hilos musicales) en ningún flujo de esta sección.

### Requirement: Origen de datos alineado con "En directo"

La sección SHALL mostrar los últimos 6 directos subidos a la página "En directo". Los datos MUST provenir de la misma API que usa LiveTvFragment (`all_tv_channel_by_category` o `featured_tv`), ordenados por fecha descendente (más recientes primero).

#### Scenario: API responde con canales

- GIVEN el home está cargado y la API `all_tv_channel_by_category` devuelve canales
- WHEN se obtienen los canales ordenados por fecha (updated_at/created_at)
- THEN el carrusel muestra como máximo 6 slides con los directos más recientes
- AND cada slide tiene `actionType="tv"` y `actionId` válido

#### Scenario: API falla, fallback featured_tv

- GIVEN `all_tv_channel_by_category` devuelve vacío o falla
- WHEN se llama a `getFeaturedTV` y devuelve canales
- THEN el carrusel se rellena con hasta 6 canales ordenados por fecha
- AND solo canales tv (no movies/tvseries)

#### Scenario: Fallback slider — solo tv

- GIVEN la API y featured_tv fallan o devuelven vacío
- WHEN se usa el slider de homeContent
- THEN solo se aceptan slides con `actionType="tv"`
- AND se rechazan `actionType="movie"` y `actionType="tvseries"`

#### Scenario: Sin contenido tv disponible

- GIVEN todos los fallbacks no producen slides tv (o producen lista vacía)
- WHEN no hay slides válidos
- THEN el sistema MUST NOT llamar a `applyLatestMoviesAndSeriesToCarousel`
- AND la sección se oculta o se reutiliza `setCarouselFromHomeContent` (featured_tv)

### Requirement: Prohibición de hilos musicales

El flujo MUST NOT invocar `applyLatestMoviesAndSeriesToCarousel` como fallback para esta sección. Ese método convierte películas/series en slides y viola el requisito de contenido exclusivo de directos.

## MODIFIED Requirements

*(Ninguno — este cambio introduce requisitos nuevos y restricciones sobre el flujo existente.)*

## REMOVED Requirements

*(Ninguno — se restringe comportamiento, no se eliminan requisitos previos.)*
