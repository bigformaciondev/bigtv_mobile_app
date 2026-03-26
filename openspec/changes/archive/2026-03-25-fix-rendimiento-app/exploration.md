## Exploration: Optimización completa de rendimiento (fluidez, congelamientos, caché, async, backend)

### Current State
- **“Cachear páginas” ya existe parcialmente**: `MainHomeFragment` mantiene instancias de fragments y hace `hide/show` (no recrea). Eso reduce coste de navegación, pero **no evita recomputaciones** dentro de cada fragment cuando llegan/actualizan datos.
- **Home usa Room como caché de contenido**: `HomeContentViewModel.getAllContents()` (LiveData) + `HomeContentRepository` guarda `HomeContent` en DB y además cachea en memoria (`volatile HomeContent homeContent`).
- **Hay “jank” inducido por UI updates masivos**:
  - `MainActivity`: al cambiar selección en el drawer ejecuta `mAdapter.notifyDataSetChanged()` para pintar estado (rebind completo de la lista).
  - `HomeFragment`: múltiples `notifyDataSetChanged()` tras construir listas y tras ordenar; en búsqueda inline hace clear+notify, luego sort+notify (dos pasos).
  - `GenreHomeAdapter`: en `onBindViewHolder` crea **un `HomePageAdapter` nuevo por fila** y re-setea `LayoutManager`+adapter del RecyclerView interno cada bind (coste alto en scroll).
  - `HomeFragment` (continue watching): en cada cambio de LiveData crea adapter+layoutManager y setAdapter de nuevo.
- **Trabajo “pesado” ocurre en el main thread**:
  - Mapping de modelos + `HelperUtils.sort*()` sobre listas potencialmente grandes se ejecuta en UI thread (ej. búsqueda inline ordena resultados y notifica).
  - Nested layout complejo: `NestedScrollView` conteniendo múltiples RecyclerViews horizontales + vertical (patrón típico de jank por medición/layout y overdraw).
- **Backend/peticiones**:
  - `HomeFragment.getHomeContentDataFromServer()` hace una llamada y persiste en Room.
  - `GenreFragment` ya implementa estrategia de reducción de llamadas: intenta `HomeContent` cacheado y si no usa endpoint agregado (`home_content_for_android`) antes del fallback de 40 llamadas.

### Affected Areas
- `app/src/main/java/com/code/files/MainActivity.java` — drawer selection usa `notifyDataSetChanged()` completo.
- `app/src/main/java/com/code/files/nav_fragments/MainHomeFragment.java` — ya cachea fragments (base para “solo lenta la primera vez”).
- `app/src/main/java/com/code/files/fragments/HomeFragment.java` — mapping/sorting en UI thread; recreación de adapters; búsqueda inline hace 2 notifies y sorting.
- `app/src/main/java/com/code/files/nav_fragments/GenreFragment.java` — cache de HomeContent se usa (bien), pero orden+notify aún masivo.
- `app/src/main/java/com/code/files/adapters/GenreHomeAdapter.java` — crea adapters internos en cada bind (hotspot fuerte).
- `app/src/main/java/com/code/files/adapters/SearchAdapter.java` — Picasso sin resize/fit; potencial decodificación grande.
- `app/src/main/java/com/code/files/database/homeContent/HomeContentRepository.java` — `getHomeContentData()` bloquea con `future.get()` (seguro si se llama solo off-main).
- `app/src/main/java/com/code/files/utils/HelperUtils.java` — `sort*` usado ampliamente; si se usa en main con listas grandes provoca stutter.
- `app/src/main/java/com/code/files/utils/SearchBarHelper.java` — debounce existe (400ms) pero el callback puede hacer trabajo pesado en main.

### Approaches
1. **Quick wins (mínimo riesgo): notifies incrementales + no recrear adapters** — reducir rebind storms sin cambiar arquitectura
   - Pros: impacto alto y rápido; menos riesgo; preserva foco Android TV.
   - Cons: no resuelve por completo límites de `NestedScrollView` + múltiples RV.
   - Effort: Medium

2. **Caching + precomputación async (modelo preparado para UI)** — mover mapping/sorting fuera del main thread y cachear “UI-ready lists”
   - Pros: reduce congelamientos por CPU; “primera vez lenta, siguientes rápidas” real.
   - Cons: requiere disciplina (threads/handlers/executors), invalidación de caché, y evitar carreras con lifecycle.
   - Effort: High

3. **Arquitectura de Home en un solo RecyclerView (secciones por viewType)** — reemplazar `NestedScrollView` + RV múltiples por una lista principal con secciones
   - Pros: mejor patrón para rendimiento (measure/layout); scroll más estable; menos overdraw.
   - Cons: cambio grande; riesgo de regresión visual y foco; más tiempo.
   - Effort: High

### Recommendation
Aplicar una **estrategia en 2 etapas**:
- **Etapa A (Quick wins, primero)**:
  - Eliminar `notifyDataSetChanged()` evitables (drawer, búsqueda inline, updates parciales).
  - Evitar recreación de adapters/layoutManagers dentro de `onBindViewHolder` (especialmente `GenreHomeAdapter`) y en observers (`ContinueWatching`).
  - Introducir IDs estables / updates por rango para preservar foco (Android TV).
  - Añadir instrumentación debug (timings) para localizar picos (bind, sort, notify masivo).
- **Etapa B (Async + caché real)**:
  - Preparar y cachear listas “UI-ready” en background (mapping + sort) y publicar al main thread solo el resultado final.
  - Consolidar calls al backend: preferir endpoints agregados como ya hace `GenreFragment`; evitar loops de llamadas.
  - (Opcional, si Etapa A+B no basta) planificar migración de Home a un RecyclerView principal por secciones.

### Risks
- Cambios en adapters pueden romper **foco/selección** en Android TV si se actualizan rangos incorrectos.
- Mover trabajo a background puede introducir **carreras** con lifecycle (fragment no añadido) si no se cancela/valida.
- Caching “todas las páginas” puede aumentar memoria; hay que definir límites (TTL/tamaño) y condiciones de invalidación.

### Ready for Proposal
Sí. Ya hay un change `2026-03-25-fix-rendimiento-app`; esta exploración sugiere un plan incremental (quick wins → async/caché → refactor mayor opcional) con hotspots identificados por archivo.

