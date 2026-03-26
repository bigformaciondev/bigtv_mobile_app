# Design: Fix de rendimiento de la app

## Goals
- Reducir “jank” en scroll y navegación en pantallas con RecyclerView.
- Evitar trabajo pesado en UI thread en carga inicial y búsqueda inline.

## Non-Goals
- No cambiar stack (sin migraciones grandes, sin cambio de librerías de imágenes).
- No tocar `AppConfig.java`/JNI.

## Proposed Changes (high level)

### 1) RecyclerView update strategy
- Preferir actualizaciones incrementales (item/range) sobre refresh total cuando el cambio sea parcial.
- Estabilizar IDs en adapters donde aplique para preservar animaciones/foco.

### 2) Search inline load control
- Mantener debounce existente (~400 ms) y asegurar que el procesamiento por tecla no haga trabajo pesado (parsing, mapping, notify masivo) en UI thread.

### 3) Image load constraints
- Normalizar tamaños de imagen por card (para evitar layout shifts).
- Evitar decodificación de bitmaps innecesariamente grandes para el tamaño objetivo de UI.

### 4) Light instrumentation (debug)
- Medir tiempos aproximados de: primera pintura de lista, duración de rebinding masivo, latencia de respuesta tras tecleo.
- Reutilizar util de logging existente (`DebugLog`) para no introducir dependencias.

## Sequence (conceptual)

```text
User scrolls / types
  → UI event
  → (light) adapter update request
  → background/precomputed mapping (when needed)
  → minimal notify on main thread
  → Picasso request with constrained size + placeholder
```

## Files likely touched
- `app/src/main/java/com/code/files/adapters/*Adapter.java`
- `app/src/main/java/com/code/files/fragments/*Fragment.java`
- `app/src/main/java/com/code/files/utils/SearchBarHelper.java`
- `app/src/main/java/com/code/files/utils/DebugLog.java`

## Trade-offs
- Updates incrementales requieren más cuidado para no romper foco/selección en Android TV; se prioriza estabilidad de foco sobre animaciones agresivas.

