# Design: Perfil unificado solo lectura (datos + suscripción + historial)

## Technical Approach

Consolidar en **`ProfileActivity`** + **`activity_profile.xml`** un único **`NestedScrollView`** vertical: (1) bloque **datos de usuario** solo lectura con las cuatro filas pedidas, (2) bloque **suscripción activa** (misma información que hoy la tarjeta en `activity_subscription.xml`), (3) **historial** con el mismo `RecyclerView`/`InactiveSubscriptionAdapter` que `SubscriptionActivity`. Se reutiliza la carga existente: `UserDataApi.getUserData` en `getProfile()` para nombre, email, teléfono y género; lógica de `SubscriptionActivity` (`getSubscriptionHistory`, `getActiveSubscriptionFromDatabase`, `DatabaseHelper`) movida o llamada desde `ProfileActivity` tras fusionar layouts.

La pantalla **`SubscriptionActivity`** deja de usarse (sin entrada drawer / sin lanzamiento); referencias migran a **`ProfileActivity`** o a flujos de compra ya existentes (`PurchasePlanActivity`, `SubscriptionDialog`, etc.) según `tasks.md`.

## Architecture Decisions

| Decision | Choice | Alternatives | Rationale |
|----------|--------|--------------|-----------|
| Contenedor | Un solo scroll en `activity_profile.xml` | Tabs / dos fragments | Orden fijo pedido: datos → suscripción → historial; menos overhead que ViewPager |
| Campos perfil | `TextView` por fila (etiqueta + valor), sin `TextInputEditText` | `TextInput` disabled | Lectura clara; alinea con spec solo lectura |
| Avatar | Mostrar imagen con Picasso; **ocultar** `pro_pic_edit_image_view` | Quitar avatar | Sigue mostrando foto desde API sin acción de edición |
| Suscripción UI | Reutilizar IDs/estructura de `active_plan_card_view`, títulos `active_layout_title`, `history_layout_title`, `sub_history_layout` | `<include>` de trozo de `activity_subscription` | Copia/include reduce duplicación; mismo tema oscuro que `applySubscriptionDarkTextTheme` si se extrae helper |
| Ver planes | **Eliminar nodo** `no_history_see_plans` del layout fusionado (o `GONE` permanente + sin listener) | Dejar oculto solo en código | Evita CTAs accidentales; cumple petición explícita |
| Sin plan activo | Ocultar `no_current_sub_layout` (botón `upgrade_bt`) en Perfil | Mostrar botón | Coherente con delta “sin gestión” en esta pantalla; si producto exige atajo de compra, reabrir en revisión |
| Pull-to-refresh | Opcional: `SwipeRefreshLayout` solo para **relectura** API/DB | Sin refresh | Mejora datos sin contradicción con “solo lectura” |
| Historial vacío | `no_history_container` con icono + `no_history_tv`; **sin** fila “Ver planes” | — | UX mínima |

## Data Flow

```
ProfileActivity.onCreate
    → Toolbar / Bottomify (igual patrón actual)
    → getProfile() ──→ UserDataApi ──→ TextViews (nombre, email, teléfono, género*)
    → getSubscriptionHistory() + getActiveSubscriptionFromDatabase()
            → SubscriptionApi / DatabaseHelper
            → Tarjeta activa + InactiveSubscriptionAdapter → inactive_sub_rv

* género: API Male/Female → mostrar cadena española desde strings (p. ej. recursos existentes o nuevas claves).
```

## File Changes

| File | Action | Description |
|------|--------|-------------|
| `app/src/main/res/layout/activity_profile.xml` | Modify | Sustituir formulario por secciones: 4 filas lectura; debajo includes o bloques copiados de suscripción; sin `no_history_see_plans`; sin `upgrade_bt` si se acuerda ocultar estado sin plan |
| `app/src/main/java/com/code/files/ProfileActivity.java` | Modify | Quitar update/galería/desactivar/contraseña; enlazar TextViews; invocar lógica suscripción (extraída o duplicada mínima desde `SubscriptionActivity`) |
| `app/src/main/java/com/code/files/SubscriptionActivity.java` | Remove or stub | Inaccesible; opcional redirect deprecated a `ProfileActivity` hasta limpiar manifest |
| `app/src/main/java/com/code/files/MainActivity.java` | Modify | Quitar ítem Suscripción; reindexar |
| `app/src/main/AndroidManifest.xml` | Modify | Eliminar o marcar deprecated `SubscriptionActivity` |
| `RelatedTvAdapter.java` (y similares) | Modify | No abrir `SubscriptionActivity`; usar `PurchasePlanActivity` / flujo acordado |
| `app/src/main/res/values/strings.xml` | Modify si hace falta | Etiquetas “Nombre completo” si difieren de `full_name`; género display |

## Interfaces / Contracts

- Sin nuevos endpoints. Mismos `UserDataApi`, `SubscriptionApi`, `PreferenceUtils.getUserId`.
- Opcional: `Constants.EXTRA_OPEN_PURCHASE` solo si algún intent debe abrir compra **sin** pasar por Perfil (fuera de este diseño de pantalla).

## Testing Strategy

| Layer | What | How |
|-------|------|-----|
| Manual | Orden visual y ausencia de “Ver planes” | Build debug, navegar Perfil con/sin historial |
| Manual | Datos coherentes | Comparar con respuesta API y DB local |
| Regression | Drawer | Taps Descargas, Ajustes, Salir |

## Migration / Rollout

Sin migración de datos. Despliegue en un commit: retirar menú Suscripción, fusionar UI, eliminar accesos a `SubscriptionActivity`.

## Open Questions

- [ ] ¿Texto exacto para género en español (mapa Male/Female) desde recursos?
- [ ] ¿Mantener `SwipeRefreshLayout` en Perfil para refrescar solo lectura?
