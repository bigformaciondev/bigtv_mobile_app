# Proposal: Fix interacción Enter en barra de búsqueda superior

## Intent

Al pulsar Enter en la barra de búsqueda superior se produce una interacción visual rara (highlight en resultado de búsqueda, como si fuera a abrir un video). El usuario quiere eliminar esa interacción.

**Objetivo**: Consumir completamente Enter/DPAD_CENTER y mantener el foco en el EditText para que no haya efecto visual al pulsar Enter.

## Scope

### In Scope
- Consumir `KEYCODE_DPAD_CENTER` además de Enter (mandos/Android TV)
- Consumir `ACTION_UP` además de `ACTION_DOWN` para evitar efectos residuales de foco
- Llamar a `requestFocus()` tras consumir para evitar que el foco pase al RecyclerView

### Out of Scope
- `setupSearchBar` (búsqueda que navega): sin cambios
- SearchActivity, MainActivity SearchView: sin cambios

## Approach

En `SearchBarHelper.setupSearchBarInPlace`, ampliar el `OnKeyListener` existente:
1. Añadir `KEYCODE_DPAD_CENTER` al bloque de consumo
2. Consumir tanto `ACTION_DOWN` como `ACTION_UP`
3. Llamar a `v.requestFocus()` tras consumir para mantener foco en el EditText

## Affected Areas

| Área | Impacto | Descripción |
|------|---------|-------------|
| `app/.../utils/SearchBarHelper.java` | Modified | Ampliar OnKeyListener en setupSearchBarInPlace |

## Risks

| Riesgo | Probabilidad | Mitigación |
|--------|--------------|------------|
| requestFocus() interfiere con teclado | Baja | Probar en móvil y TV |
| DPAD_CENTER afecta navegación en EditText | Baja | EditText single-line, sin navegación D-pad |

## Rollback Plan

Revertir el bloque `setOnKeyListener` en `setupSearchBarInPlace` al código previo (solo ENTER, NUMPAD_ENTER, ACTION_DOWN; sin requestFocus).

## Dependencies

Ninguna. Build sobre el fix de `remove-enter-search-bar`.

## Success Criteria

- [ ] Pulsar Enter en barra de búsqueda expandida no produce cambio visual (highlight en ítem)
- [ ] Pulsar OK/DPAD_CENTER en TV tampoco produce el efecto
- [ ] Búsqueda automática al escribir sigue funcionando
- [ ] setupSearchBar (fallback) sigue funcionando con Enter
