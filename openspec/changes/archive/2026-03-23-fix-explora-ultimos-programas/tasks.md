# Tasks: Explora los últimos programas = Últimas películas

## Phase 1: Core implementation (HomeFragment.java)

- [x] 1.1 Reemplazar `setCarouselFromHomeContent` + `fetchUltimosDirectosFromApi` por llamada a `applyUltimasPeliculasToCarousel(homeContent)` en populateViews
- [x] 1.2 Crear `applyUltimasPeliculasToCarousel`: build CommonModels solo desde latest_movies (sin latest_tvseries), ordenar por release desc, tomar 6, construir slides, set adapter o GONE
- [x] 1.3 Eliminar `fetchUltimosDirectosFromApi`, `setCarouselFromHomeContent`, `applySliderToCarouselFromHomeContent`, `applyLatestMoviesAndSeriesToCarousel`, `applyChannelsToCarousel`
- [x] 1.4 Eliminar `carouselLoadedFromApi`, `fetchUltimosDirectosInProgress` y sus resets en onRefresh
- [x] 1.5 Eliminar imports no usados: LiveTvApi, Channel, LiveTvCategory

## Phase 2: Verificación

- [x] 2.1 Ejecutar `./gradlew assembleDebug` y confirmar build exitoso
