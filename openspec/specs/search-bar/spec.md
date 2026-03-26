# Search Bar Specification

## Purpose

Especificación del comportamiento de la barra de búsqueda en la toolbar superior (inline y navegación).

## Requirements

### Requirement: Consumo de teclas en barra búsqueda inline

El EditText de la barra de búsqueda configurada con `setupSearchBarInPlace` MUST consumir completamente los siguientes eventos sin producir cambio visual de foco ni highlight en otros elementos:
- KEYCODE_ENTER
- KEYCODE_NUMPAD_ENTER
- KEYCODE_DPAD_CENTER (mandos/Android TV)

El listener MUST consumir tanto ACTION_DOWN como ACTION_UP para evitar efectos residuales.

Tras consumir el evento, el EditText MUST mantener el foco (requestFocus) para evitar que pase al RecyclerView.

#### Escenario: Enter en teclado físico
- GIVEN barra de búsqueda expandida en modo inline (Home, A la Carta, En Directo, Favorito)
- WHEN el usuario pulsa Enter o Enter numérico
- THEN no aparece highlight en ningún resultado de búsqueda
- AND el foco permanece en el EditText

#### Escenario: OK/DPAD_CENTER en mando o Android TV
- GIVEN barra de búsqueda expandida en modo inline
- WHEN el usuario pulsa el botón OK / D-pad center del mando
- THEN no aparece highlight en ningún resultado
- AND el foco permanece en el EditText

#### Escenario: Búsqueda automática preservada
- GIVEN barra de búsqueda expandida en modo inline
- WHEN el usuario escribe "avengers"
- THEN la búsqueda se ejecuta automáticamente tras ~400 ms
- AND los resultados se muestran inline (sin cambios)
