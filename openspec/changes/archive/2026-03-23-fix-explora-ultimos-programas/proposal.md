# Proposal: Explora los últimos programas = Últimas películas

## Intent

La sección "Explora los últimos programas" debe mostrar **las últimas películas** (BiG Orientación 23/03/26, 22/03/26...) alineadas con el backend, del más reciente al más antiguo. Actualmente intenta mostrar directos primero; el usuario quiere que muestre lo mismo que "Últimas películas".

## Scope

### In Scope
- Usar **solo** `latest_movies` como fuente del carrusel (NO `latest_tvseries` — evitar hilos musicales/series)
- Ordenar por fecha descendente antes de mostrar (máx. 6)
- Eliminar `fetchUltimosDirectosFromApi` y lógica featured_tv/slider para este carrusel
- Si no hay datos: ocultar sección (`sliderLayout.setVisibility(GONE)`)

### Out of Scope
- Cambiar copy de la sección
- Modificar la sección "Hilos musicales" (que también usa latest_movies)
- Nuevos endpoints o backend

## Approach

1. Quitar `setCarouselFromHomeContent` y `fetchUltimosDirectosFromApi` del flujo.
2. Construir slides desde `latest_movies` únicamente (excluir `latest_tvseries`).
3. Ordenar por `release` descendente (`HelperUtils.sortCommonModelsByReleaseDateDesc` o equivalente para LatestMovie). Si `release` es año, usar orden por título como fallback.
4. Tomar los 6 primeros y asignar al `SliderAdapter`.
5. Si vacío: `sliderLayout.setVisibility(View.GONE)`.

## Affected Areas

| Area | Impact |
|------|--------|
| `app/.../fragments/HomeFragment.java` | Modified — populateViews, eliminar fetchUltimosDirectosFromApi, setCarouselFromHomeContent para carrusel; nueva función aplicada a latest_movies |
| `carouselLoadedFromApi`, `fetchUltimosDirectosInProgress` | Removed |
| `applyChannelsToCarousel`, `applySliderToCarouselFromHomeContent` | Removed (solo usados por fetchUltimosDirectosFromApi) |

## Risks

| Risk | Likelihood | Mitigation |
|------|------------|------------|
| `release` viene como año (no DD/MM/YY) | Med | Ordenar por título si la fecha está en él; o asumir orden de API |
| Sección vacía si no hay latest_movies | Low | Comportamiento esperado; ocultar |

## Rollback Plan

Revertir commits en HomeFragment: restaurar `setCarouselFromHomeContent`, `fetchUltimosDirectosFromApi`, variables y métodos eliminados.

## Dependencies

Ninguna. `home_content_for_android` ya devuelve `latest_movies`.

## Success Criteria

- [ ] "Explora los últimos programas" muestra solo latest_movies (sin series/hilos musicales)
- [ ] Orden: más reciente primero (23/03/26 antes de 22/03/26)
- [ ] Máximo 6 items en el carrusel
- [ ] Build pasa: `./gradlew assembleDebug`
