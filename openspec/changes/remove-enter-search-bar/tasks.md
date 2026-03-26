# Tasks: remove-enter-search-bar

## Fase 1: Modificar SearchBarHelper

- [x] **T1** Eliminar el bloque que disparaba búsqueda en `OnEditorActionListener`
- [x] **T2** Eliminar el bloque que disparaba búsqueda en `OnKeyListener`
- [x] **T3** Añadir `searchEditText.setImeOptions(EditorInfo.IME_ACTION_NONE)`
- [x] **T4** Eliminar la variable `triggerSearch`
- [x] **T5** (Fix adicional) Añadir listeners que **consuman** Enter/IME sin ejecutar búsqueda, para evitar que el evento propague al RecyclerView y abra un video accidentalmente

## Verificación

- [ ] Probar en Home, A la Carta, En Directo, Favorito: escribir y verificar que búsqueda es automática
- [ ] Probar pulsar Enter: no debe disparar búsqueda ni abrir video
- [ ] Verificar que setupSearchBar (fallback) sigue funcionando con Enter
