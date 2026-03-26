# Proposal: Eliminar interacción Enter en barra de búsqueda

## Intent

La búsqueda inline se ejecuta automáticamente mientras el usuario escribe (TextWatcher con debounce). El botón Enter también dispara búsqueda, lo que resulta redundante y puede confundir: el usuario puede pulsar Enter creyendo que es necesario cuando la búsqueda ya se ejecutó automáticamente.

**Objetivo**: Eliminar cualquier acción del botón Enter en la barra de búsqueda cuando la búsqueda es automática al escribir.

## Scope

### In Scope
- Quitar `OnEditorActionListener` (IME_ACTION_SEARCH) en `setupSearchBarInPlace`
- Quitar `OnKeyListener` (KEYCODE_ENTER) en `setupSearchBarInPlace`
- Ajustar `imeOptions` del EditText para no mostrar "Buscar" en el teclado cuando hay búsqueda automática

### Out of Scope
- `setupSearchBar` (búsqueda que navega a SearchResultActivity): mantiene Enter porque NO hay auto-búsqueda
- SearchActivity (búsqueda avanzada con filtros): UX diferente, sin cambios
- MainActivity SearchView (menú): sin auto-búsqueda, sin cambios

## Approach

En `SearchBarHelper.setupSearchBarInPlace`:
1. Eliminar el bloque `searchEditText.setOnEditorActionListener(...)` que llama a `triggerSearch`
2. Eliminar el bloque `searchEditText.setOnKeyListener(...)` para Enter
3. Configurar `searchEditText.setImeOptions(EditorInfo.IME_ACTION_NONE)` para que el teclado no muestre acción "Buscar"

El TextWatcher con debounce ya realiza la búsqueda automática.

## Affected Areas

| Área | Impacto | Descripción |
|------|---------|-------------|
| `app/.../utils/SearchBarHelper.java` | Modified | Eliminar listeners de Enter en setupSearchBarInPlace |
| `app/.../res/layout/toolbar.xml` | Modified | Cambiar imeOptions solo si no afecta setupSearchBar |

**Nota**: toolbar.xml se usa tanto por setupSearchBar como setupSearchBarInPlace. Si se cambia imeOptions en XML, afectaría a ambos. Por tanto, se configurará `imeOptions` en código únicamente dentro de `setupSearchBarInPlace`.

## Risks

| Riesgo | Probabilidad | Mitigación |
|--------|--------------|------------|
| Comportamiento distinto en teclados físicos/emuladores | Baja | OnKeyListener ya eliminado; IME_ACTION_NONE cubre teclado software |

## Rollback Plan

Revertir los cambios en SearchBarHelper.java (restaurar OnEditorActionListener y OnKeyListener). No se modifican layouts si usamos solo código.

## Dependencies

Ninguna.

## Success Criteria

- [ ] Al escribir en la barra de búsqueda inline, la búsqueda se ejecuta automáticamente (sin cambios)
- [ ] Pulsar Enter no dispara búsqueda adicional
- [ ] El teclado no muestra acción "Buscar" cuando la barra está en modo búsqueda automática
- [ ] La búsqueda que navega a SearchResultActivity (setupSearchBar) sigue funcionando con Enter
