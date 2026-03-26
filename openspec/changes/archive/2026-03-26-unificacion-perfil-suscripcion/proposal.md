# Proposal: Unificación Perfil + Suscripción (solo lectura)

## Intent

Unificar en **una sola pantalla** la **consulta** de datos de usuario y de suscripción. El usuario **no modifica** datos de perfil en esta pantalla ni gestiona la suscripción aquí (eso ocurre en otros flujos ya existentes). La **página de Suscripción** deja de mostrarse y **no será accesible** como pantalla independiente.

## Scope

### In Scope

- Host único (p. ej. `ProfileActivity`) con secciones o scroll: **datos de usuario en solo lectura** + **información de suscripción en solo lectura** (plan, fechas, historial si aplica, sin acciones de compra/cancelación/refresh que modifiquen).
- **Drawer**: una entrada para esta área; **eliminar** la fila **Suscripción**; reindexar `MainActivity`.
- **Eliminar acceso** a `SubscriptionActivity` (o equivalente): sin entrada de menú, sin destino usable para gestión; migrar referencias (`RelatedTvAdapter`, etc.) al flujo de suscripción/pago **ya definido fuera** de esta pantalla o a la vista informativa unificada sin controles de gestión.
- `strings.xml`, temas claro/oscuro, RTL.

### Out of Scope

- Nuevos flujos de pago; cambios en JNI/`AppConfig`.
- Replicar en esta pantalla la gestión que ya existe en otro módulo.

## Approach

1. Layout de solo lectura (TextViews / filas informativas) para perfil y bloque suscripción; sin `TextInputEditText` editables ni botones de guardar/cancelar plan en esta UI.
2. Retirar `SubscriptionActivity` del grafo de navegación accesible; actualizar intents.
3. Carga de datos: lectura desde API/cache como hoy, sin POST de actualización desde esta pantalla.

## Affected Areas

| Area | Impact |
|------|--------|
| `MainActivity.java`, `strings.xml` | Ítem único; índices |
| `ProfileActivity` (+ layouts) | Solo lectura + bloque suscripción |
| `SubscriptionActivity` | Inaccesible / eliminación |
| Adaptadores que abrían suscripción | Redirección al flujo correcto |

## Risks

| Risk | Mitigation |
|------|------------|
| Usuarios buscan “gestionar” en Perfil | Texto breve opcional en UI: consulta en otro flujo (producto) |
| Referencias rotas a `SubscriptionActivity` | Búsqueda global y pruebas |

## Rollback Plan

Revertir commit; restaurar drawer e actividades.

## Success Criteria

- [ ] Sin edición de perfil ni gestión de suscripción en la pantalla unificada.
- [ ] Sin acceso a pantalla de suscripción independiente.
- [ ] Drawer e intents coherentes; `assembleDebug` OK.
