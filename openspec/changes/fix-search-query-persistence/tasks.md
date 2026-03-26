# Tasks: Cerrar búsqueda al cambiar de página

## Phase 1: SearchBarHelper

- [x] **1.1** Hacer público el método `collapseSearchBarInPlace` en SearchBarHelper (o crear alias público `collapseSearchIfExpanded` que delegue)
- [x] **1.2** Añadir método helper para detectar si la búsqueda está expandida (opcional: si search_mode_layout visible) para evitar colapsar cuando ya está colapsada — omitido: collapseSearchBarInPlace es idempotente

## Phase 2: Fragments con búsqueda

- [x] **2.1** HomeFragment: en onPause, llamar SearchBarHelper.collapseSearchBarInPlace si la búsqueda está expandida (searchBar, activity, mainContentContainer, searchResultsInclude)
- [x] **2.2** MoviesFragment: mismo patrón
- [x] **2.3** LiveTvFragment: mismo patrón
- [x] **2.4** GenreFragment: mismo patrón
- [x] **2.5** CountryFragment: mismo patrón
- [x] **2.6** FavoriteFragment: mismo patrón

## Phase 3: Verificación

- [ ] **3.1** Probar: buscar en Inicio → cambiar a A la Carta → búsqueda se cierra
- [ ] **3.2** Probar: volver a Inicio → se ve contenido normal, barra colapsada
- [ ] **3.3** Verificar: búsqueda automática al escribir sigue funcionando
