# Exploration: Estilo visual minimalista y moderno para página de suscripción

## Current State

La página de suscripción (`SubscriptionActivity`) tiene un diseño funcional pero anticuado:

- **Sección "Suscripción activa"**: `RelativeLayout` con barra vertical de 5dp a la izquierda (`colorPrimary`), título en negrita, y una `CardView` con dos columnas (etiquetas alineadas a la derecha, valores a la izquierda). Card con `cardCornerRadius=8dp`, `cardElevation=2dp`. Tipografía genérica sin jerarquía visual clara.
- **Sección "Historial de suscripción"**: Mismo patrón de barra vertical. Cabecera de tabla con fondo `colorPrimaryDark` (casi negro). `RecyclerView` con items en fila (`subscription_layout.xml`, `active_subscription_layout.xml`). Empty state: `TextView` centrado con mensaje gris.
- **Colores**: `colorPrimary` (#424242), `colorPrimaryDark` (#000000). BiGtv usa `bigtv_accent_blue` (#2196F5) y `menu_design_primary` (#0d59f2) en otros contextos. Hay soporte dark/light via SharedPreferences.
- **Espaciado**: `spacing_middle`, `spacing_large`, etc. Sin variables de superficie/card.
- **Patrones existentes en el proyecto**: `MaterialCardView` con `cardElevation=0dp`, `strokeWidth=1dp`, `strokeColor=grey_20` en `card_home_view.xml`. `ProfileActivity` usa `TextInputLayout`, fondo `?android:attr/colorBackground`.

## Affected Areas

- `app/src/main/res/layout/activity_subscription.xml` — Layout principal, estructura de secciones, cards, empty state
- `app/src/main/res/layout/subscription_layout.xml` — Item del historial (filas de texto)
- `app/src/main/java/com/code/files/SubscriptionActivity.java` — Colores programáticos para dark mode (activeView, historyView, historyHeaderLayout, etc.)
- `app/src/main/res/values/strings.xml` — Ya contiene `active_subscription`, `no_subscription_history` (sin hardcodear)
- Posible uso de `values/dimens.xml` o estilos nuevos para tipografía y espaciado
- `app/src/main/java/com/code/files/adapters/InactiveSubscriptionAdapter.java` — Vista de item; cambios en layout pueden exigir ajustes
- Shimmer: `activity_subscription.xml` tiene `ShimmerFrameLayout` — actualizar estructura para que coincida con el nuevo diseño

## Approaches

### 1. Refresco ligero (cards + tipografía)

- Sustituir barra vertical por títulos con `textAppearance` diferenciado y subtítulo opcional.
- Card de suscripción activa: `MaterialCardView` con `elevation=0`, `strokeWidth=1dp`, `strokeColor` temático, esquinas 12dp.
- Labels en gris secundario, valores en `textColorPrimary` con peso medio.
- Historial: sustituir cabecera negra por filas con separadores sutiles; items en cards pequeñas o filas con dividers.
- Empty state: icono + texto centrado, espaciado generoso.
- **Pros**: Cambios mínimos, bajo riesgo, coherente con el resto de la app.
- **Cons**: Sigue siendo bastante estándar, no “revoluciona” la estética.
- **Effort**: Bajo

### 2. Rediseño Material 3 / minimalist

- Eliminar barras laterales; usar solo tipografía y espaciado para jerarquía.
- Card principal con gradiente sutil o borde de acento (`bigtv_accent_blue`) en un lado.
- Historial como lista con `Material3`-style items: icono, título, subtítulo, trailing; sin cabecera de tabla.
- Empty state con ilustración/icono grande, `TextAppearance.BodyLarge`, CTA secundario.
- Paleta: `menu_design_primary`, `bigtv_accent_blue` para acentos; superficies `grey_5` en light, `black_window_light` en dark.
- **Pros**: Aspecto moderno y limpio; alineado con Material Design actual.
- **Cons**: Requiere más cambios y posible refactor de adapters; puede chocar con otras pantallas si no se unifica.
- **Effort**: Medio–Alto

### 3. Rediseño con hero/status card

- Hero card para plan activo: fondo con gradiente o color de acento, badge “Activo”, fecha de expiración destacada.
- Datos de usuario en sección secundaria con `TextInputLayout`-style (solo lectura) o filas label–valor limpias.
- Historial en cards apiladas por fecha, estilo timeline vertical.
- **Pros**: Muy visual, destaca el estado de suscripción.
- **Cons**: Mayor trabajo de diseño y QA; puede no encajar con el tono minimalista.
- **Effort**: Alto

## Recommendation

**Opción 2 (Rediseño Material 3 / minimalist)** con alcance controlado:

- Aplicar el enfoque de Opción 1 para la card de suscripción activa (tipografía, `MaterialCardView`).
- Sustituir cabecera de tabla del historial por items tipo “list item” con icono + texto (sin tabla).
- Empty state moderno con icono y CTA opcional.
- Usar `bigtv_accent_blue` / `menu_design_primary` como acentos; superficies temáticas (light/dark) como en `ProfileActivity`.
- Evitar cambios en la API ni en la lógica de negocio; solo layout, estilos y colores en `SubscriptionActivity`.

Esto ofrece un equilibrio entre impacto visual y riesgo técnico, manteniendo coherencia con el resto de la app.

## Risks

- Dark mode: los colores se aplican programáticamente en `SubscriptionActivity`; cualquier cambio de estructura debe actualizar las referencias (`historyView`, `activeView`, etc.) o migrar a temas/attrs.
- Strings: el literal "Historial de suscripción" está hardcodeado en el layout (línea ~221); debe moverse a `strings.xml`.
- Accesibilidad: asegurar contraste suficiente en labels secundarios y estado vacío.
- Shimmer: si se cambia la estructura del contenido, el placeholder del Shimmer debe reflejarla para una transición coherente.

## Ready for Proposal

Sí. Con este enfoque se puede crear una propuesta (proposal.md) y una spec para la mejora visual de la página de suscripción.
