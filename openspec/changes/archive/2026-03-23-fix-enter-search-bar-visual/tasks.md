# Tasks: Fix interacción Enter en barra de búsqueda

## Phase 1: Modificar SearchBarHelper

- [x] **1.1** En `SearchBarHelper.setupSearchBarInPlace`, ampliar el `OnKeyListener` para incluir `KEYCODE_DPAD_CENTER`
- [x] **1.2** Consumir tanto `ACTION_DOWN` como `ACTION_UP` en el mismo listener
- [x] **1.3** Añadir `v.requestFocus()` tras detectar y consumir el evento

## Phase 2: Verificación

- [ ] **2.1** Probar en Home/A la Carta/En Directo/Favorito: pulsar Enter → no highlight en resultados
- [ ] **2.2** Probar en Android TV o emulador: pulsar DPAD_CENTER → no highlight
- [ ] **2.3** Verificar que la búsqueda automática al escribir sigue funcionando
- [ ] **2.4** Verificar que setupSearchBar (fallback) sigue funcionando con Enter
