# Spec: Perfil (cuenta unificada, solo lectura)

> Dominio **`profile`**. Origen histórico: `Perfil Design/` y cambio archivado `2026-03-24-profile-page-visual-style`. **Estado canónico actual** tras archivo **`2026-03-26-unificacion-perfil-suscripcion`**: una sola pantalla `ProfileActivity` con datos de usuario en solo lectura, bloque de suscripción activa e historial; sin `SubscriptionActivity` dedicada ni entrada «Suscripción» en el drawer.

## Contexto

Referencia visual opcional: carpeta **`Perfil Design/`** (`DESIGN.md`, `code.html`) para capas tonales, espaciado y apariencia tipo «filled» en bloques de solo lectura (sin formulario editable).

**Alcance:** contenido entre **Toolbar** y **BottomifyNavigationView**; **NO** rediseño global de fuentes, toolbar ni bottom bar (salvo coherencia de colores con el tema).

## Requirements

### R1 — Pantalla única de consulta

El sistema **SHALL** exponer una sola pantalla bajo la entrada de menú de cuenta/perfil donde el usuario **solo consulta** datos personales y estado de suscripción. **SHALL NOT** ofrecer controles que persistan cambios de perfil ni acciones que modifiquen la suscripción (altas, bajas, upgrade, cancelación desde esta pantalla).

### R2 — Contenido de perfil (solo lectura)

Dentro del scroll **SHALL** mostrarse al menos: **nombre completo**, **correo**, **número de teléfono**, **género** (etiquetas + valores no editables). **SHALL NOT** mostrarse formulario `TextInput` editable, FAB de edición de foto, botones guardar/contraseña/desactivar ni galería desde esta pantalla.

### R3 — Suscripción e historial (solo lectura)

**SHALL** mostrarse en el mismo scroll, debajo de los datos de usuario: información de **suscripción activa** (según API/DB existentes) y **historial** de suscripciones inactivas. **SHALL NOT** incluir el control «Ver planes» (`subscription_see_plans`), botón upgrade ni gestión de cancelación en esta UI.

### R4 — Cese de pantalla Suscripción independiente

**SHALL NOT** existir entrada en el drawer que abra una actividad de suscripción dedicada. La actividad **`SubscriptionActivity`** **SHALL NOT** ser destino navegable; flujos que requieran compra de plan **SHALL** usar los existentes (p. ej. `PurchasePlanActivity`) fuera de esta pantalla informativa.

### R5 — Navegación lateral

El menú **SHALL** reflejar la eliminación de la fila «Suscripción» y **SHALL** mantener índices lógicos coherentes para Perfil, Favoritos, Descargas, Ajustes y Salir (footer) sin regresiones.

### R6 — Barras y recursos

La **Toolbar** y la barra inferior **SHALL** conservar su rol; cadenas visibles **SHALL** provenir de `strings.xml`.

### R7 — Tema oscuro y RTL

En tema oscuro, los bloques de solo lectura y tarjetas **SHALL** ser legibles. El contenido **SHALL** usar `start`/`end` donde aplique (RTL).

### R8 — Carga de datos

**SHALL** conservarse la carga/visualización vía APIs y `DatabaseHelper` existentes para usuario y suscripción; **SHALL NOT** exigirse desde esta spec nueva lógica de guardado de perfil en esta pantalla.

## Scenarios

| ID | Given | When | Then |
|----|--------|------|------|
| S1 | Usuario autenticado | Abre Perfil | Ve datos personales sin campos editables ni guardar |
| S2 | Datos de suscripción disponibles | Scroll hasta bloque suscripción | Ve plan activo/fechas en solo lectura |
| S3 | Historial con ítems | Scroll a historial | Lista de historial visible; sin «Ver planes» |
| S4 | Usuario autenticado | Abre drawer | No hay fila que abra la antigua pantalla Suscripción |
| S5 | Tema oscuro | Ve Perfil | Contraste legible en bloques y tarjetas |
| S6 | RTL | Ve contenido | Alineación start/end coherente |

## Notas de obsolescencia

Los requisitos del spec editorial previo (formulario editable, botón Guardar con gradiente, desactivar cuenta, FAB foto, R4–R12 detallados en `archive/2026-03-24-profile-page-visual-style`) quedan **supersedidos** por el comportamiento descrito arriba en código implementado (2026-03).
