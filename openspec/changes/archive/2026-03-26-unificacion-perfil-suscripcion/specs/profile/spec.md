# Delta: profile — cuenta unificada solo lectura

> Cambio: `unificacion-perfil-suscripcion`. Sustituye el delta anterior para esta iteración. Respecto a `openspec/specs/profile/spec.md` base, este cambio **reemplaza** el objetivo de formulario editable por **visualización únicamente**.

## ADDED Requirements

### Requirement: Pantalla única de solo lectura

El sistema **SHALL** exponer **una sola pantalla** (host) bajo la entrada de menú correspondiente a cuenta/perfil donde el usuario **solo consulta** datos personales y estado de suscripción. **SHALL NOT** ofrecer en esta pantalla controles que persistan cambios de perfil ni acciones que modifiquen el estado de la suscripción (altas, bajas, upgrade, cancelación, refresh que dispare escritura o flujos de pago).

#### Scenario: Consulta sin edición

- **GIVEN** usuario autenticado
- **WHEN** abre la pantalla unificada
- **THEN** ve nombre, email y demás datos de perfil acordes a la fuente actual (p. ej. API/cache) **sin** campos editables ni botón guardar

#### Scenario: Suscripción informativa

- **GIVEN** datos de suscripción disponibles
- **WHEN** el usuario visualiza el bloque de suscripción en la misma pantalla
- **THEN** ve información de plan/estado/historial en modo **solo lectura**
- **AND** **SHALL NOT** aparecer acciones de gestión de suscripción en esta pantalla (la gestión **SHALL** realizarse por los flujos ya existentes fuera de esta página)

### Requirement: Cese de acceso a pantalla de suscripción independiente

La actividad o flujo que correspondía a la **página de Suscripción** como destino navegable **SHALL** quedar **sin acceso**: **SHALL NOT** figurar en el drawer, **SHALL NOT** abrirse como pantalla dedicada desde la app, y **SHALL** eliminarse o delegarse de forma que ningún usuario la alcance para gestión.

#### Scenario: Drawer sin Suscripción

- **GIVEN** usuario autenticado
- **WHEN** inspecciona el menú lateral
- **THEN** no existe ítem que abra la antigua pantalla de Suscripción

#### Scenario: Sin lanzamiento de actividad legacy

- **GIVEN** cualquier punto de entrada que antes lanzaba la pantalla de suscripción para gestionar
- **WHEN** se completa la migración
- **THEN** ese lanzamiento **SHALL NOT** mostrar la UI de gestión de `SubscriptionActivity` (eliminada o inaccesible)

### Requirement: Navegación e índices

El array de ítems del drawer **SHALL** reflejar la eliminación de la fila Suscripción y **SHALL** actualizar índices lógicos (p. ej. Descargas, Ajustes, Salir) sin regresiones.

#### Scenario: Índices coherentes

- **GIVEN** usuario autenticado
- **WHEN** pulsa Descargas, Ajustes o Salir
- **THEN** la acción es la esperada según el nuevo mapeo

### Requirement: Barras y tema

La **Toolbar** y la **barra inferior** existentes **SHALL** conservar su rol a nivel de navegación de la app; textos **SHALL** residir en `strings.xml`.

#### Scenario: Recursos

- **GIVEN** la pantalla unificada
- **WHEN** se muestran títulos o etiquetas
- **THEN** no hay cadenas visibles hardcodeadas en inglés fuera de recursos

## MODIFIED Requirements (respecto al spec base `openspec/specs/profile/spec.md`)

| ID base | Cambio |
|---------|--------|
| R1–R12 (formulario, inputs, botones guardar/contraseña/desactivar, foto) | **Sustituidos** en el alcance de este cambio: la pantalla de perfil **SHALL** mostrar datos con presentación legible; **SHALL NOT** aplicar los requisitos de edición, gradientes de botón primario de guardar, ni flujos de desactivar/foto del spec editorial previo **salvo** que el equipo decida retener solo estética no interactiva (sin controles). |
| R13 | Sustituido: **SHALL** conservarse solo la **carga/visualización** de datos; no la lógica de guardado desde esta pantalla. |

## REMOVED Requirements

### Requirement: Gestión de suscripción en la pantalla unificada

**Razón:** La gestión se realiza en otro lugar; esta pantalla es informativa.

### Requirement: Deep link a “sección suscripción” para gestionar

**Razón:** Obsoleto frente a solo lectura y cese de `SubscriptionActivity`; cualquier redirección previa **SHALL** alinearse con el flujo de compra/gestión externo a esta pantalla, no con una UI de gestión embebida aquí.

## Scenarios adicionales (lectura / edge)

### S6 — Tema oscuro

- **GIVEN** tema oscuro activo
- **WHEN** el usuario ve la pantalla unificada
- **THEN** los bloques de solo lectura son legibles sin introducir controles de edición

### S7 — RTL

- **GIVEN** configuración RTL
- **WHEN** se muestra el contenido
- **THEN** alineación y márgenes usan start/end
