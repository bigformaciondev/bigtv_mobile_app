# Exploration: Cerrar búsqueda al cambiar de página

## Current State

- Cada pestaña (Inicio, Hilo Musical, En Directo, A la Carta, Favorito) tiene su propia barra de búsqueda (incluye `toolbar.xml`).
- MainHomeFragment usa hide/show de fragments: al cambiar de pestaña, el fragment activo se oculta (hide) y el nuevo se muestra (show).
- Cuando un fragment se oculta, su vista se mantiene en memoria con el estado actual (búsqueda expandida o no, query, resultados).
- Al volver a ese fragment, se muestra la misma vista: si la búsqueda estaba expandida, sigue expandida.
- El usuario quiere: al cambiar de pestaña, la búsqueda se cierre (como X). Al volver, ver contenido normal.

## Affected Areas

- `app/.../utils/SearchBarHelper.java` — collapseSearchBarInPlace es privado; hay que exponerlo
- `app/.../fragments/HomeFragment.java` — añadir onPause para colapsar
- `app/.../fragments/MoviesFragment.java`, `LiveTvFragment.java`, `nav_fragments/GenreFragment.java`, `CountryFragment.java`, `FavoriteFragment.java` — idem

## Approach

MainHomeFragment usa `hide()`/`show()`. Con hide(), **onPause no se llama** — el fragment sigue en estado RESUMED. El callback correcto es `onHiddenChanged(boolean hidden)`: cuando hidden==true, llamar `SearchBarHelper.collapseSearchBarInPlace(...)`.

## Ready for Proposal

Sí.
