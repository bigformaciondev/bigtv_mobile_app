# Tasks: Unificación Perfil + Suscripción (solo lectura)

## Phase 1: Navegación

- [x] 1.1 Quitar ítem Suscripción de `nav_item_name` / imágenes; reindexar clics en `MainActivity` (Descargas, Ajustes, Salir).
- [x] 1.2 Buscar `SubscriptionActivity` y sustituir: o bien eliminar actividad, o bien `finish()` inmediato + redirect al flujo de pago/suscripción existente (según decisión de producto); **no** mantener UI de gestión duplicada.

## Phase 2: UI unificada solo lectura

- [x] 2.1 Sustituir formulario editable de perfil por filas de solo lectura (nombre, email, teléfono, etc.) según datos actuales.
- [x] 2.2 Añadir sección suscripción: plan/estado/fechas/historial en solo lectura; **sin** botón upgrade, cancelar, ni swipe refresh que invoque gestión (o solo indicador de carga inicial si se mantiene lectura).
- [x] 2.3 Eliminar foto editable, guardar, contraseña, desactivar cuenta de esta pantalla (o mover a otro flujo si producto lo exige fuera de alcance).

## Phase 3: Limpieza

- [x] 3.1 Eliminar o vaciar `SubscriptionActivity` / layouts no usados; actualizar `AndroidManifest`.
- [x] 3.2 `./gradlew assembleDebug`; prueba manual drawer, tema oscuro, RTL.

## Phase 4: Especificación

- [x] 4.1 Tras implementación, sincronizar `openspec/specs/profile/spec.md` y archivar el cambio.
