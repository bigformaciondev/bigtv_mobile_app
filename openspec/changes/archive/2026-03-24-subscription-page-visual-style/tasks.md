# Tasks: Diseño premium (Apple/Netflix) — Página de suscripciones

## Phase 1: Foundation

- [x] 1.1 Añadir en `strings.xml`: `badge_active` ("Activo"), `subscription_see_plans` ("Ver planes") si no existen.
- [x] 1.2 Añadir en `dimens.xml`: `card_radius_premium` (16dp), `section_spacing` (24dp), `card_label_size` (13sp), `card_value_size` (15sp), `section_title_size` (20sp).

## Phase 2: Hero card (suscripción activa)

- [x] 2.1 En `activity_subscription.xml`: cambiar `active_plan_card_view` a `cardElevation=4dp`, `cardCornerRadius="@dimen/card_radius_premium"`.
- [x] 2.2 Reestructurar interior de la card: `FrameLayout` con badge `TextView` "Activo" en esquina superior derecha (background acento BiGtv, padding, corner radius).
- [x] 2.3 Añadir bloque superior: plan activo 18sp bold + fecha expiración con icono calendario; debajo, filas label:valor con `card_label_size`/`card_value_size`.
- [x] 2.4 Aplicar `section_title_size` a `active_layout_title`; aumentar `section_spacing` entre secciones.

## Phase 3: Historial premium

- [x] 3.1 Envolver cada item de `subscription_layout.xml` en `MaterialCardView` con `cardElevation=2dp`, `cardCornerRadius=12dp`.
- [x] 3.2 Añadir `TextView` con estilo chip para estado (`status_tv`): fondo `grey_20`/accent según estado, padding, corner radius.
- [x] 3.3 En `InactiveSubscriptionAdapter`: aplicar estilos a `status_tv` (chip) si estado no vacío.

## Phase 4: Empty state refinado

- [x] 4.1 En `activity_subscription.xml`: empty state con icono 72dp, texto 16sp, padding 48dp en `no_history_container`.
- [x] 4.2 Opcional: añadir `Button` o `TextView` "Ver planes" en empty state que abra `PurchasePlanActivity`.

## Phase 5: Código y verificación

- [x] 5.1 En `SubscriptionActivity.java`: asegurar stroke/elevation temáticos para dark mode en hero card.
- [x] 5.2 Actualizar `ShimmerFrameLayout` para reflejar hero card (elevación, badge placeholder).
- [x] 5.3 `./gradlew assembleDebug`; prueba manual light/dark.
