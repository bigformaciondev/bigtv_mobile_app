# Delta Spec: Eliminar Enter en barra de búsqueda automática

## Requisitos

### REQ-1: Sin acción de teclado Enter
El EditText de la barra de búsqueda configurada con `setupSearchBarInPlace` NO debe ejecutar búsqueda ni ninguna acción significativa cuando el usuario pulsa:
- Tecla Enter (KEYCODE_ENTER)
- Tecla Enter numérico (KEYCODE_NUMPAD_ENTER)
- Acción IME "Buscar" (IME_ACTION_SEARCH)

### REQ-2: Búsqueda automática preservada
El TextWatcher con debounce (400 ms) sigue siendo el ÚNICO mecanismo que dispara la búsqueda al escribir. Sin cambios en este comportamiento.

### REQ-3: Teclado sin acción "Buscar"
Cuando la barra está en modo búsqueda inline, el teclado no debe mostrar un botón de acción "Buscar" que induzca a creer que hay que pulsarlo para buscar.

### REQ-4: setupSearchBar sin cambios
El método `setupSearchBar` (búsqueda que navega a SearchResultActivity) conserva su comportamiento: Enter sigue disparando la búsqueda porque no hay auto-búsqueda.

## Escenarios

### Escenario 1: Usuario escribe en búsqueda inline
**Dado** que estoy en un fragment con búsqueda inline (Home, A la Carta, En Directo, Favorito)
**Cuando** expando la barra y escribo "avengers"
**Entonces** la búsqueda se ejecuta automáticamente tras ~400 ms
**Y** los resultados se muestran inline
**Y** pulsar Enter no hace nada adicional (no re-ejecuta búsqueda, no navega)

### Escenario 2: Teclado en búsqueda inline
**Dado** que la barra de búsqueda está expandida en modo inline
**Cuando** el teclado está visible
**Entonces** no se muestra un botón de acción "Buscar" o similar que sugiera que hay que pulsarlo
**Y** si el usuario pulsa Enter, el teclado puede cerrarse pero no se ejecuta búsqueda

### Escenario 3: Búsqueda que navega (setupSearchBar)
**Dado** que estoy en un fragment que usa setupSearchBar (sin searchResultsInclude)
**Cuando** expando la barra, escribo "batman" y pulso Enter
**Entonces** se navega a SearchResultActivity con la query "batman"
**Y** este comportamiento NO cambia
