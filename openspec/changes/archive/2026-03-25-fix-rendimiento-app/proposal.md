# Proposal: Fix de rendimiento de la app

## Intent

Mejorar la fluidez (scroll/navegación) y reducir “jank”/bloqueos percibidos en pantallas clave (Home, En Directo, A la Carta, Favorito, Perfil, Search), evitando trabajo pesado en el hilo principal y reduciendo renders/rebinds innecesarios.

## Scope

### In Scope
- Reducir trabajo en UI thread en flujos de Home + navegación + búsqueda.
- Minimizar actualizaciones completas de listas (RecyclerView) cuando cambian pocos items.
- Evitar recreación de adapters/layoutManagers dentro de `onBindViewHolder` y observers de LiveData.
- Mover mapping/sorting de listas grandes fuera del UI thread (publicar al main thread sólo el resultado final).
- Mejorar carga de imágenes (Picasso) para reducir memoria y stutter en scroll.
- Añadir mediciones básicas (timings/logs) para localizar picos (bind/sort/notify masivo).

### Out of Scope
- Cambios de API/servidor, endpoints o modelos remotos.
- Cambios en `AppConfig.java` / JNI / claves.
- Reemplazar librerías (p. ej. Picasso → Glide) o migraciones grandes a Kotlin/Compose.

## Approach

Estrategia en 2 etapas (incremental, orientada a hotspots reales del código):

- **Etapa A — Quick wins (mínimo riesgo)**: reducir “rebind storms” (menos `notifyDataSetChanged()`), y **no recrear adapters** en binds/observers. Objetivo: eliminar congelamientos por picos de UI.
- **Etapa B — Async + caché real**: precomputar en background (mapping + sort) y cachear resultados “UI-ready” para que sólo la primera carga sea lenta.

Validación con métricas simples (tiempo a primer contenido visible, latencia de búsqueda inline, picos de rebind) y smoke test Android TV (foco/DPAD).

## Affected Areas

| Area | Impact | Description |
|------|--------|-------------|
| `app/src/main/java/com/code/files/MainActivity.java` | Modified | Reducir `notifyDataSetChanged()` en selección del drawer (evitar rebind total) |
| `app/src/main/java/com/code/files/fragments/HomeFragment.java` | Modified | Evitar recreación de adapters; reducir notifies; mover sort/mapping fuera del UI thread (búsqueda inline, carruseles) |
| `app/src/main/java/com/code/files/nav_fragments/MainHomeFragment.java` | Kept | Ya cachea fragments (hide/show): base para “solo lenta la primera vez” |
| `app/src/main/java/com/code/files/adapters/GenreHomeAdapter.java` | Modified | Hotspot: no crear adapter interno por bind; reusar |
| `app/src/main/java/com/code/files/adapters/SearchAdapter.java` | Modified | Carga de imágenes con tamaño objetivo (Picasso) para reducir decode cost |
| `app/src/main/java/com/code/files/utils/*` | Modified | Helpers de debounce/medición; utilidades de imagen/scroll |
| `app/src/main/res/layout/*` | Modified | Ajustes menores si son necesarios (evitar layout shifts / nested cost) |

## Risks

| Risk | Likelihood | Mitigation |
|------|------------|------------|
| Cambios en adapters rompen foco/selección (Android TV) | Med | Updates por rango correctos; IDs estables; pruebas manuales con DPAD |
| Async introduce carreras con lifecycle (fragment no added) | Med | Validar `isAdded()` y cancelar trabajos; publicar UI sólo si está activo |
| Caché agresivo sube memoria | Med | Definir límites (TTL/tamaño); invalidación; preferir Room + caché en memoria acotada |
| Optimización de imágenes altera calidad | Low | Usar límites conservadores; validar en TV + móvil |
| Métricas/logs ruidosos en release | Low | Guardar logs detrás de flag debug existente |

## Rollback Plan

- Revertir commits del change completo o desactivar optimizaciones por flags (si se introducen).
- Mantener comportamiento previo como fallback cuando el nuevo camino falle (p. ej. update incremental → full refresh).

## Dependencies

- Sin dependencias nuevas. Usar stack existente (Java 8, RecyclerView, Picasso, Room, Retrofit).

## Success Criteria

- [ ] Scroll en carruseles/listas se percibe más fluido (sin “saltos” visibles) en Home y resultados inline.
- [ ] No regresiones en clicks/selección/foco (Android TV).
- [ ] Sin ANRs nuevos en navegación/búsqueda.
- [ ] Tiempo de “primer contenido visible” mejora o se mantiene, con menos bloqueos durante carga.

