# Proposal: Explora los últimos programas = Últimos videos de En directo

## Intent

La sección "Explora los últimos programas" muestra hoy solo `latest_movies` (BiG Orientación). El usuario necesita que muestre **los últimos videos subidos a la página "En directo"** (GenreFragment), alineado con el backend. Esto implica cambiar la fuente de datos para espejar el contenido de la pestaña "BiGtv en Directo".

## Scope

### In Scope
- Reemplazar `applyUltimasPeliculasToCarousel` por lógica que use las mismas fuentes que GenreFragment.
- Prioridad 1: videos de `features_genre_and_movie` (home_content), orden por `release` desc, máx. 6.
- Prioridad 2 (si vacío): canales de `all_tv_channel_by_category`, orden por `created_at`/`updated_at` desc, máx. 6.
- Prioridad 3 (si vacío): `featured_tv_channel` de home_content.
- Ocultar sección si todas las fuentes están vacías.

### Out of Scope
- Cambios en GenreFragment o en la API del backend.
- Mezclar videos y canales en un solo carrusel ordenado por fecha unificada.

## Approach

Espejar la cadena de fuentes de GenreFragment (exploration.md, Enfoque 1):

1. Extraer videos de `homeContent.getFeaturesGenreAndMovie()` → flat → `HelperUtils.sortCommonModelsByReleaseDateDesc` → tomar 6.
2. Si vacío: llamar `LiveTvApi.getLiveTvCategories` → aplanar canales → `HelperUtils.sortChannelsByDateDesc` → tomar 6. Crear slides con `actionType="tv"`.
3. Si vacío: usar `homeContent.getFeaturedTvChannel()` → tomar 6.
4. Construir slides para SliderAdapter (ya soporta movie/tvseries/tv). Clic abre DetailsActivity con `vType` e `id` correctos.

## Affected Areas

| Area | Impact | Description |
|------|--------|-------------|
| `app/.../fragments/HomeFragment.java` | Modified | Reemplazar `applyUltimasPeliculasToCarousel` por `applyUltimosEnDirectoToCarousel` con cadena de fallbacks |
| `openspec/specs/home/spec.md` | Modified | Actualizar requisitos: fuentes = features_genre_and_movie → canales → featured_tv; permitir tv |
| `app/.../utils/HelperUtils.java` | Unchanged | Reutilizar `sortChannelsByDateDesc`, `sortCommonModelsByReleaseDateDesc` |

## Risks

| Risk | Likelihood | Mitigation |
|------|------------|------------|
| API extra si no hay videos | Medium | Solo si features_genre_and_movie vacío; la mayoría de casos usan home_content |
| FeaturedTvChannel sin fecha | Low | Orden del backend; fallback último |
| Latencia ~1–2 s en fallback canales | Low | Aceptable; raro si hay contenido en En directo |

## Rollback Plan

- Revertir commits en HomeFragment: restaurar `applyUltimasPeliculasToCarousel(homeContent)` con solo `latest_movies`.
- Revertir `openspec/specs/home/spec.md` al requisito de películas exclusivas.
- Git: `git checkout -- app/.../HomeFragment.java openspec/specs/home/spec.md` si necesario.

## Dependencies

- `home_content_for_android` (ya cargado en HomeFragment).
- `LiveTvApi.getLiveTvCategories` (Retrofit existente).

## Success Criteria

- [ ] El carrusel muestra videos de features_genre_and_movie cuando hay datos.
- [ ] Si no hay videos, muestra canales de all_tv_channel_by_category ordenados por fecha.
- [ ] Si todo vacío, usa featured_tv_channel o oculta la sección.
- [ ] Clic en slide abre el detalle correcto (movie/tvseries/tv).
- [ ] Máximo 6 items siempre.
