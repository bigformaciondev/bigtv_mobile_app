# Proposal: Cerrar búsqueda al cambiar de página

## Intent

Cuando el usuario está buscando por palabras clave y cambia de pestaña, la búsqueda debe cerrarse automáticamente (como si pulsara la X). Al volver a esa página, debe mostrarse el contenido normal, no la búsqueda.

**Objetivo**: Cerrar la búsqueda al cambiar de pestaña para que al volver se vea el contenido de la página.

## Scope

### In Scope
- Exponer método para colapsar búsqueda desde fragments (SearchBarHelper.collapseSearchBarInPlace público)
- En cada fragment con búsqueda inline, colapsar la búsqueda al ocultarse (onPause o callback desde MainHomeFragment)
- Efecto: al cambiar de pestaña, la búsqueda se cierra; al volver, se muestra contenido normal

### Out of Scope
- Persistir query entre pestañas (se descarta esa idea)
- SearchActivity / búsqueda avanzada
- setupSearchBar (navegación a SearchResultActivity)

## Approach

1. Hacer público `SearchBarHelper.collapseSearchBarInPlace` (o añadir `collapseSearchIfExpanded` equivalente).
2. En cada fragment con búsqueda (Home, Movies, LiveTv, Genre, Country, Favorite): en `onHiddenChanged(true)`, llamar `collapseSearchBarInPlace`.
3. MainHomeFragment usa `hide()`/`show()` — **onPause NO se llama** al ocultar. Hay que usar `onHiddenChanged(hidden)` que sí se invoca cuando el fragment se oculta.

## Affected Areas

| Área | Impacto | Descripción |
|------|---------|-------------|
| `app/.../utils/SearchBarHelper.java` | Modified | Hacer público collapseSearchBarInPlace |
| `app/.../fragments/HomeFragment.java` | Modified | onHiddenChanged: colapsar búsqueda cuando hidden |
| `app/.../fragments/MoviesFragment.java` | Modified | Idem |
| `app/.../fragments/LiveTvFragment.java` | Modified | Idem |
| `app/.../nav_fragments/GenreFragment.java` | Modified | Idem |
| `app/.../nav_fragments/CountryFragment.java` | Modified | Idem |
| `app/.../nav_fragments/FavoriteFragment.java` | Modified | Idem |

## Risks

| Riesgo | Probabilidad | Mitigación |
|--------|--------------|------------|
| onHiddenChanged se llama en cada hide/show | Baja | Es el callback correcto para hide/show; onPause no se invoca con hide() |

## Rollback Plan

Revertir cambios en SearchBarHelper y fragments. Eliminar llamadas a collapseSearchBarInPlace en onHiddenChanged.

## Dependencies

Ninguna.

## Success Criteria

- [ ] Buscar "avengers" en Inicio, cambiar a A la Carta → búsqueda en Inicio se cierra
- [ ] Volver a Inicio → se muestra contenido normal (no resultados de búsqueda)
- [ ] Búsqueda automática al escribir sigue funcionando
