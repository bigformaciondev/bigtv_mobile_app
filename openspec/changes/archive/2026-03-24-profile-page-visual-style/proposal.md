# Proposal: Perfil — contenido fiel a “Perfil Design”

## Intent

Ajustar **solo el área de contenido** de `ProfileActivity` (lo que va entre la toolbar superior y la barra inferior) para que sea **lo más fiel posible** al mock y al sistema descrito en la carpeta del proyecto **`Perfil Design/`** (`DESIGN.md`, `code.html`). Objetivo: estética “editorial / monolito arquitectónico”: capas tonales sin líneas duras, campos rellenos suaves, jerarquía por espacio y tipografía de etiquetas, botón primario tipo píldora con gradiente editorial, desactivar como acción secundaria tipo texto. **Sin** sustituir fuentes globales de la app **ni** rediseñar toolbar ni bottom navigation.

## Scope

### In Scope

- **Referencia obligatoria**: `Perfil Design/DESIGN.md` (reglas: no líneas 1px para seccionar; capas `background` / `surface-container-low` / `surface-container-high`; botón primario con gradiente `primary` → `primary-dim`; inputs sin borde negro pesado, `rounded-xl`, fondo tonal, foco tipo “ghost”).
- **Paridad con `code.html` (solo `<main>`)**: cabecera de perfil **alineada a start** (no centrada): avatar ~24×24 relativo (p. ej. 96dp), anillo/contenedor sobre gris tonal, FAB de editar sobre primary; **nombre** grande y **email** como subtítulo secundario debajo; formulario con **labels** en mayúsculas pequeñas (`~10sp`, tracking); grupos separados por **espacio vertical** (`space-y-6` / `space-y-8` equivalente en `dimens`); fila teléfono + género en dos columnas en anchos grandes si el layout lo permite sin romper móvil.
- **Campos**: sustituir apariencia “outlined Material duro” por rellenos tonales acordes al diseño (Material `boxBackgroundMode` filled o vistas equivalentes), radios ~12dp, sin dividir secciones con `Divider` visibles.
- **Botones (contenido)**: primario ancho completo, altura generosa, **pill** (`cornerRadius` máximo), gradiente `#4e6073` → `#425467`; “Desactivar cuenta” centrado, estilo texto + icono acorde a `code.html` (error/tonal), sin copiar tipografías nuevas.
- **Colores**: añadir o mapear en `colors.xml` tokens del HTML (p. ej. `background` `#f8f9fa`, `surface-container-low` `#f1f4f6`, `on-surface` `#2b3437`, `on-surface-variant`, `primary` / `primary-dim`, `outline`) **solo para la zona de contenido** o drawables de gradiente locales.
- **Oscuro**: si la app ya tiene tema oscuro, reflejar la intención del diseño (superficies anidadas, sin líneas) **solo dentro del scroll**, sin alterar estilos de toolbar/bottom nav.

### Out of Scope

- **Fuentes**: no cambiar `fontFamily` global del tema ni introducir Manrope/Inter como fuentes de app; el contenido usa la familia ya definida (p. ej. Amazon en temas actuales).
- **Toolbar** (`Toolbar` / `MainActivity` host): sin cambios de diseño, elevación forzada desde este cambio, ni glass/blur en barra superior.
- **Bottom navigation** (`BottomifyNavigationView` y contenedor inferior): sin cambios visuales ni estructura.
- API, Firebase, lógica de género/contraseña/desactivar (salvo binding a nuevos ids si fueran imprescindibles).

## Approach

1. Tratar `activity_profile.xml` como tres capas fijas: **toolbar** y **bottom** intactos; **solo** el `NestedScrollView` (o hijo directo del contenido) se rediseña según `code.html` + `DESIGN.md`.
2. Drawable XML `gradient` para el botón Guardar; `MaterialButton` o `AppCompatButton` con fondo gradiente + texto `on-primary`.
3. `TextInputLayout` en modo **filled** + colores de caja alineados a `surface-container-low` / focus con stroke suave (`primary` baja opacidad) vía tema local o `app:boxBackgroundColor` / `materialThemeOverlay` en el contenedor del scroll.
4. `ProfileActivity`: poblar nombre y email en cabecera si se añaden `TextView` de solo lectura duplicando datos del formulario **o** enlazar visibilidad a los mismos campos según decida implementación; mantener IDs de campos existentes para no romper lógica.

## Affected Areas

| Área | Impacto | Descripción |
|------|--------|-------------|
| `Perfil Design/*` | Reference | Mock y tokens; no se compila en APK |
| `activity_profile.xml` | Modified | Solo bloque central entre toolbar y bottom |
| `colors.xml` / `drawable/` | Modified | Tokens + gradiente perfil |
| `dimens.xml` / `styles.xml` | Modified | Espaciado y estilos de labels/cajas |
| `ProfileActivity.java` | Modified | Bind cabecera (nombre/email), tintes solo en contenido |

## Risks

| Riesgo | Probabilidad | Mitigación |
|--------|--------------|------------|
| Fidelidad vs tema BiGtv azul actual | Media | Usar tokens del diseño **solo** en el cuerpo de Perfil |
| Material filled vs comportamiento password toggle | Media | Probar TIL filled + `endIconMode` en API actual |
| Duplicar nombre/email en cabecera y en inputs | Baja | Sincronizar en `getProfile` / `TextWatcher` mínimo |

## Rollback Plan

Revertir commit o restaurar `activity_profile.xml`, recursos añadidos y cambios puntuales en `ProfileActivity.java`.

## Dependencies

- Ninguna nueva librería obligatoria; drawables y Material existentes.

## Success Criteria

- [ ] El contenido scrollable se parece al mock de `Perfil Design/code.html` (jerarquía, espaciado, colores, forma de campos y botones) salvo fuentes y barras excluidas.
- [ ] Toolbar y bottom nav **sin** cambios visibles atribuibles a este trabajo.
- [ ] `./gradlew assembleDebug` pasa; flujos guardar / foto / contraseña / desactivar intactos.
