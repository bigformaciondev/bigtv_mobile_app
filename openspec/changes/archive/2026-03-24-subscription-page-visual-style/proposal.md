# Proposal: Cambio de estilos en página de suscripciones

## Intent

Modernizar la página "Mi suscripción" con un diseño **refinado y premium**, inspirado en Apple y Netflix. Minimalista no implica excesivamente simple: jerarquía tipográfica clara, superficies con profundidad sutil, y atención al detalle que transmita calidad. Objetivo: que la página se sienta al nivel de apps de empresas grandes, sin alterar la lógica ni la API.

## Scope

### In Scope

- **Hero card para suscripción activa**: Superficie elevada (elevation 2–4dp), esquinas 16dp, badge "Activo" en acento BiGtv. Plan y fecha de expiración destacados. Datos de usuario (nombre, email) en filas label-valor con tipografía refinada. Todo justificado a la izquierda.
- **Tipografía elaborada**: Títulos de sección 18–20sp bold; labels 13sp en `textColorSecondary`; valores 15–16sp en `textColorPrimary`. Espaciado generoso (Apple-style breathing room).
- **Historial**: Items tipo card/list con elevación sutil, icono, plan destacado, fechas en subtítulo, estado como chip o badge. Sin cabecera de tabla.
- **Empty state refinado**: Ilustración/icono grande, mensaje en BodyLarge, espaciado amplio, posible CTA secundario "Ver planes".
- **Secciones**: Títulos con `subscription_history_title` en `strings.xml`; separadores sutiles entre bloques.
- **Paleta**: Acentos `bigtv_accent_blue` / `menu_design_primary`; superficies diferenciadas light/dark. Shimmer actualizado.

### Out of Scope

- Cambios en API, red o lógica de negocio.
- Refactor de otras pantallas del proyecto.
- Ilustraciones custom (usar iconos/material existentes).

## Approach

Inspiración Apple + Netflix:

1. **Hero card**: `MaterialCardView` con `cardElevation=4dp`, `cardCornerRadius=16dp`. Chip/badge "Activo" en esquina superior derecha con color de acento. Plan activo en 18sp bold; fecha de expiración en línea siguiente con ícono de calendario. Debajo, filas label:valor con espaciado 12dp.
2. **Tipografía**: Estilos explícitos en `dimens.xml` o `styles.xml` para `section_title`, `card_label`, `card_value`. Respeta jerarquía visual.
3. **Historial**: Cada item en `MaterialCardView` ligera (elevation 2dp) o fila con `DividerItemDecoration` y padding amplio. Icono + plan (14sp) + fechas (12sp) + estado (chip).
4. **Empty state**: `LinearLayout` vertical centrado, icono 72dp, texto 16sp, padding 48dp.
5. **Colores**: Stroke/elevation temáticos según light/dark en `SubscriptionActivity`.

## Affected Areas

| Área | Impacto | Descripción |
|------|--------|-------------|
| `activity_subscription.xml` | Modified | Hero card, secciones, empty state, Shimmer |
| `subscription_layout.xml` | Modified | Card/badge para items historial |
| `SubscriptionActivity.java` | Modified | Colores, stroke, referencias |
| `InactiveSubscriptionAdapter.java` | Modified | Binding a nuevo layout |
| `strings.xml` | Modified | `subscription_history_title`, `badge_active` |
| `dimens.xml` | Modified | `card_radius_premium`, `section_spacing` |
| `styles.xml` o `themes` | Modified | Tipografía opcional |

## Risks

| Riesgo | Probabilidad | Mitigación |
|--------|--------------|------------|
| Dark mode | Media | Probar ambos temas; stroke/elevation temáticos |
| Sensación "demasiado" | Baja | Mantener acentos discretos; sin gradientes fuertes |
| RTL | Baja | Verificar `layout_gravity` y `paddingStart/End` |

## Rollback Plan

Revertir commits. No hay migración de datos.

## Dependencies

- Componentes ya presentes: Material, CardView, Shimmer.

## Success Criteria

- [ ] La página transmite sensación premium, acorde a Apple/Netflix.
- [ ] Hero card con badge "Activo" y jerarquía clara.
- [ ] Historial refinado, sin tabla.
- [ ] Empty state elaborado con icono y mensaje.
- [ ] `./gradlew assembleDebug` pasa.
- [ ] Sin strings hardcodeados.
