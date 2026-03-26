# Archive Report: fix-explora-ultimos-programas

**Archived**: 2026-03-23  
**Mode**: hybrid (openspec + Engram)

## Summary

La sección "Explora los últimos programas" muestra exclusivamente las **últimas películas** (BiG Orientación por fecha), sin hilos musicales ni series. Fuente única: `latest_movies` de `home_content_for_android`. Orden descendente por fecha, máximo 6 items.

## Specs Synced

| Domain | Action | Details |
|--------|--------|---------|
| home | Created | Main spec `openspec/specs/home/spec.md` creado (la delta original describía directos; la implementación usa latest_movies — spec alineada con implementación) |

## Archive Contents

- proposal.md ✅
- specs/home/spec.md ✅ (delta obsoleta; spec principal creada desde proposal implementado)
- exploration.md ✅
- tasks.md ✅ (7/7 tasks complete)
- verify-report.md ✅ (obsoleto respecto a implementación actual)

## Source of Truth Updated

- `openspec/specs/home/spec.md` — requisitos para "Explora los últimos programas" = últimas películas (latest_movies únicamente)

## Implementation

- **File modified**: `app/src/main/java/com/code/files/fragments/HomeFragment.java`
- **Change**: `applyUltimasPeliculasToCarousel` usa solo `latest_movies`; eliminados `fetchUltimosDirectosFromApi`, `setCarouselFromHomeContent`, `applyChannelsToCarousel`, etc.

## SDD Cycle Complete

Propuesta → Tasks → Apply → Archive ✅
