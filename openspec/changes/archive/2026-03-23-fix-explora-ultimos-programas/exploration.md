# Exploration: Explora los últimos programas = Últimas películas (BiG Orientación)

## Objetivo clarificado

"Explora los últimos programas" debe mostrar **los mismos programas que "Últimas películas"** en [backend.bigtv.gal](https://backend.bigtv.gal/): BiG Orientación 23/03/26, 22/03/26, 21/03/26... ordenados del **más reciente al más antiguo**.

Referencia: captura "Últimas películas" — grid de BiG Orientación por fecha, 23/03 primero.

## Estado actual del backend

- **Últimas películas** = programas tipo "BiG Orientación DD/MM/YY" (VOD, no canales live)
- Orden: descendente por fecha (23/03/26 → 22/03/26 → …)
- Fuente API: `latest_movies` en `home_content_for_android`

## Estado actual en la app

| Paso | Qué hace |
|------|----------|
| 1 | `setCarouselFromHomeContent` → featured_tv + slider tv (directos) |
| 2 | `fetchUltimosDirectosFromApi` → all_tv_channel_by_category, ordena por fecha, 6 canales live |
| 3 | Fallbacks → featured_tv API → slider (tv\|movie\|tvseries) → **applyLatestMoviesAndSeriesToCarousel** (latest_movies + latest_tvseries) |

El contenido deseado (latest_movies) solo se usa como **fallback final** cuando no hay directos. El usuario quiere que sea la **fuente principal**.

## Áreas afectadas

- `app/.../fragments/HomeFragment.java` — flujo del carrusel, `populateViews`, `setCarouselFromHomeContent`, `applyLatestMoviesAndSeriesToCarousel`, `fetchUltimosDirectosFromApi`
- `app/.../utils/HelperUtils.java` — ya existe `sortCommonModelsByReleaseDateDesc` (DD/MM/YY)
- `app/.../models/home_content/LatestMovie.java` — campo `release` (verificar formato: DD/MM/YY vs año)

## Enfoques

### 1. Usar latest_movies como fuente principal (recomendado)

- Quitar `fetchUltimosDirectosFromApi` y `setCarouselFromHomeContent` (featured_tv/slider tv).
- Nueva lógica: aplicar `applyLatestMoviesAndSeriesToCarousel` directamente (o equivalente) como **única** fuente.
- Ordenar por `release` descendente antes de tomar 6 (usar `sortCommonModelsByReleaseDateDesc` si `release` es DD/MM/YY).
- Si no hay latest_movies ni latest_tvseries: ocultar sección (`sliderLayout.setVisibility(GONE)`).

**Pros**: Alineado con backend; una sola fuente; sin APIs extra.  
**Contras**: Ninguna relevante.  
**Esfuerzo**: Bajo.

### 2. Prioridad: latest_movies, fallback a featured_tv

- Mantener featured_tv como fallback cuando latest_movies esté vacío.
- Orden: primero latest_movies (ordenado por fecha); si vacío, featured_tv.

**Pros**: Siempre hay algo que mostrar.  
**Contras**: Mezcla "últimos programas" con "canales destacados" en el fallback.  
**Esfuerzo**: Medio.

### 3. Solo latest_movies, sin fallbacks

- Mostrar solo latest_movies + latest_tvseries.
- Si vacío → ocultar sección. Sin featured_tv ni slider.

**Pros**: Muy coherente con "últimos programas".  
**Contras**: Sección vacía si no hay datos.  
**Esfuerzo**: Bajo.

## Recomendación

**Enfoque 1/3** (equivalentes en la práctica): usar **solo** `latest_movies` (+ `latest_tvseries` si aplica) como fuente, ordenados por fecha descendente, hasta 6 items. Ocultar la sección si no hay datos.

- Eliminar `fetchUltimosDirectosFromApi` y la lógica de featured_tv/slider en este carrusel.
- Construir slides desde `latest_movies` (y `latest_tvseries`), ordenar por `release` desc (o por título si la fecha está en el título, ej. "BiG Orientación 23/03/26").
- Verificar formato de `LatestMovie.release` en la API BiGtv (DD/MM/YY vs año).

## Riesgos

- Si `release` viene como año (ej. "2019"), no sirve para ordenar por día. Alternativa: ordenar por título si incluye la fecha, o solicitar al backend un campo de fecha.
- Posible duplicación con la sección "Hilos musicales", que también usa latest_movies. Ajustar copy o comportamiento si hace falta.

## Listo para proposal

Sí. El objetivo está claro: mostrar "Últimas películas" (BiG Orientación por fecha) como contenido principal de "Explora los últimos programas", ordenado del más reciente al más antiguo.
