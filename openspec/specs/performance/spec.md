# Performance Specification

## Purpose

Definir requisitos para evitar congelamientos (“jank”) y mantener fluidez en pantallas con listas/carruseles y búsqueda inline, especialmente en Android TV (foco/DPAD).

## Requirements

### Requirement: UI thread no bloqueado en flujos principales

El sistema MUST evitar operaciones costosas en el hilo principal durante:
- render inicial de listas (Home/En Directo/A la Carta/Favorito)
- scroll de RecyclerView
- escritura en búsqueda inline

#### Scenario: Render inicial sin bloqueo percibible
- GIVEN un usuario abre una pantalla con listas (Home / En Directo / A la Carta)
- WHEN aparece el primer contenido (cards/carruseles)
- THEN la UI permanece responsiva a foco/DPAD y back
- AND no hay congelación visible durante el primer segundo tras pintar contenido

#### Scenario: Scroll fluido en carrusel
- GIVEN un carrusel con imágenes visibles
- WHEN el usuario hace scroll rápido varias veces
- THEN no hay “saltos” pronunciados ni frames congelados
- AND el foco en Android TV no “salta” a elementos inesperados

### Requirement: No recreación de adapters en binds/observers

El sistema MUST evitar crear y setear adapters/layoutManagers repetidamente en:
- `onBindViewHolder` de listas con secciones anidadas
- observers de LiveData que disparan con frecuencia (p. ej. continue watching)

#### Scenario: Scroll vertical en secciones sin picos de GC
- GIVEN una lista vertical de secciones con carruseles internos
- WHEN el usuario hace scroll arriba/abajo repetidamente
- THEN no se recrean adapters internos por cada bind
- AND el scroll permanece fluido sin congelamientos por GC/rebind masivo

### Requirement: Actualizaciones incrementales de listas

Cuando cambia un subconjunto pequeño de items, el sistema SHOULD actualizar la lista de forma incremental y MUST evitar refrescos completos que rebindeeen todos los elementos.

#### Scenario: Cambio parcial no fuerza refresh total
- GIVEN una lista mostrando N items
- WHEN se actualiza el progreso/estado de 1 item (p. ej. “continue watching”)
- THEN sólo ese item (o rango mínimo) se actualiza visualmente
- AND no se reinicia el scroll ni el foco actual

### Requirement: Mapping + sorting fuera del UI thread

Cuando haya que mapear y/o ordenar listas potencialmente grandes (p. ej. resultados de búsqueda inline), el sistema SHOULD hacerlo fuera del hilo principal y MUST aplicar al UI thread sólo una actualización final.

#### Scenario: Resultados inline sin congelamiento por sort
- GIVEN el usuario escribe una query que devuelve muchos resultados
- WHEN llegan los datos de red
- THEN el ordenado/mapeo no bloquea la UI
- AND el RecyclerView se actualiza en un único paso visible (sin “vacío” intermedio)

### Requirement: Pipeline de imágenes estable durante scroll

El sistema MUST limitar el coste de decodificación/resize de imágenes durante scroll (para reducir jank) y MUST mostrar placeholders consistentes.

#### Scenario: Placeholder consistente
- GIVEN una lista con imágenes aún no cargadas
- WHEN el usuario navega entre cards
- THEN se muestra `placeholder_black` (o equivalente actual) hasta completar la carga
- AND no hay parpadeos de tamaño (layout shifts) visibles

### Requirement: Búsqueda inline no interfiere con navegación

La búsqueda inline MUST mantener la interacción fluida y no debe disparar trabajo excesivo por cada tecla.

#### Scenario: Escritura rápida sin lag
- GIVEN la barra de búsqueda inline expandida
- WHEN el usuario escribe 10 caracteres rápidamente
- THEN el input permanece responsivo (sin retraso visible por tecla)
- AND la pantalla no se “congela” durante la actualización de resultados

