# Tasks: Fix de rendimiento de la app

## Phase 1: Baseline + Instrumentación (debug)
- [ ] 1.1 Identificar pasos reproducibles de jank (Home, En Directo, A la Carta, Favorito, Search) y capturar “antes/después”
- [ ] 1.2 Añadir mediciones debug (timings) para: primer contenido visible, cantidad de notifies, picos de sort/mapping (`DebugLog`)
- [ ] 1.3 Verificar que logs/mediciones queden detrás de flag/condición debug para no ensuciar release

## Phase 2: RecyclerView + Adapters (core)
- [x] 2.1 `app/src/main/java/com/code/files/MainActivity.java`: evitar `notifyDataSetChanged()` total del drawer al cambiar selección (usar update mínimo por índice lógico)
- [x] 2.2 `app/src/main/java/com/code/files/adapters/GenreHomeAdapter.java`: no crear `HomePageAdapter` interno en cada `onBindViewHolder` (reusar y actualizar datos)
- [x] 2.3 `app/src/main/java/com/code/files/fragments/HomeFragment.java`: ContinueWatching — no recrear adapter/layoutManager en cada emisión de LiveData (reusar + actualizar lista)
- [ ] 2.4 Habilitar IDs estables / updates por rango donde aplique para preservar foco (Android TV) y reducir rebinds

## Phase 3: Search inline (wiring)
- [x] 3.1 `app/src/main/java/com/code/files/fragments/HomeFragment.java`: búsqueda inline — evitar clear+notify inmediato; actualizar UI en un solo paso cuando haya resultado final
- [x] 3.2 Mover sort/mapping de resultados (p. ej. `HelperUtils.sortNetworkCommonModelByTitleAsc`) fuera del UI thread (publicar al main sólo la lista final)
- [ ] 3.3 Validar navegación/foco: Enter/DPAD_CENTER siguen consumiéndose como indica `openspec/specs/search-bar/spec.md`

## Phase 4: Imágenes (Picasso)
- [x] 4.1 `app/src/main/java/com/code/files/adapters/SearchAdapter.java`: usar tamaño objetivo (`fit`/`resize` + `centerCrop/Inside`) acorde al layout para evitar decodes grandes
- [ ] 4.2 Normalizar tamaños objetivo de imágenes por card/carrusel (evitar layout shifts)
- [ ] 4.3 Validar en TV y móvil: calidad aceptable y scroll más fluido

## Phase 5: Verificación
- [ ] 5.1 Verificar escenarios de `specs/performance/spec.md` (render inicial, scroll, updates parciales, escritura rápida, no recreación de adapters)
- [ ] 5.2 Ejecutar `./gradlew assembleDebug` y smoke test manual de navegación principal
- [ ] 5.3 Documentar resultados (qué mejoró, qué quedó igual) en el change para cierre/archivo

