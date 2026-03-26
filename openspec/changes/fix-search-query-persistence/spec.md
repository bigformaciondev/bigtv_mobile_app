# Delta Spec: Cerrar búsqueda al cambiar de página

## ADDED Requirements

### Requirement: Cierre automático de búsqueda al cambiar de pestaña

Cuando el usuario cambia de pestaña mientras tiene la búsqueda expandida (con query y/o resultados visibles), el sistema MUST cerrar la búsqueda automáticamente, con el mismo efecto que si el usuario pulsara la X (cerrar).

Cuando el usuario vuelve a la pestaña donde estaba buscando, MUST mostrarse el contenido normal de la página (carruseles, listas, etc.), NO la búsqueda ni los resultados.

#### Escenario: Cerrar búsqueda al cambiar de pestaña
- GIVEN estoy en Inicio con búsqueda expandida y query "avengers", resultados visibles
- WHEN cambio a la pestaña A la Carta
- THEN la búsqueda en Inicio se cierra (como si hubiera pulsado X)
- AND en A la Carta veo el contenido normal de esa página

#### Escenario: Volver a la página muestra contenido normal
- GIVEN busqué "batman" en Inicio y cambié a En Directo (la búsqueda se cerró automáticamente)
- WHEN vuelvo a la pestaña Inicio
- THEN veo el contenido normal de Inicio (slider, carruseles, etc.)
- AND la barra de búsqueda está colapsada (lupa visible, sin EditText ni resultados)

#### Escenario: Búsqueda automática preservada
- GIVEN barra de búsqueda expandida en cualquier pestaña
- WHEN el usuario escribe "matrix" sin cambiar de pestaña
- THEN la búsqueda se ejecuta tras ~400 ms
- AND los resultados se muestran inline (sin cambios)
