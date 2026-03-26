# Tasks: Explora los últimos programas = Últimos videos de En directo

## Phase 1: HomeFragment carousel logic

- [x] 1.1 Reemplazar `applyUltimasPeliculasToCarousel` por `applyUltimosEnDirectoToCarousel` con cadena de fuentes: features_genre_and_movie → canales API → featured_tv_channel
- [x] 1.2 Prioridad 1: extraer videos de features_genre_and_movie, ordenar por release desc, máx. 6 slides
- [x] 1.3 Prioridad 2: si vacío, llamar LiveTvApi.getLiveTvCategories, aplanar canales, sortChannelsByDateDesc, máx. 6 slides (actionType="tv")
- [x] 1.4 Prioridad 3: si vacío, usar featured_tv_channel de home_content
- [x] 1.5 Ocultar sliderLayout si todas las fuentes vacías

## Phase 2: Spec

- [x] 2.1 Actualizar openspec/specs/home/spec.md: fuentes = features_genre_and_movie → canales → featured_tv; permitir tv
