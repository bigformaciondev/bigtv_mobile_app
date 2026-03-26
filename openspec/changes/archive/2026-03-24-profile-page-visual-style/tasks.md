# Tasks: Perfil Design — fidelidad en contenido (spec R1–R15)

> Referencia: `Perfil Design/DESIGN.md`, `Perfil Design/code.html` (`<main>`). Trabajo previo (strings, visibilidad sin contraseña, toasts) se conserva salvo choque con el nuevo layout.

## Phase 1: Tokens, drawables y dimens

- [x] 1.1 En `colors.xml`, añadir tokens de perfil editorial (p. ej. `profile_background`, `profile_surface_container_low`, `profile_surface_container_high`, `profile_on_surface`, `profile_on_surface_variant`, `profile_primary`, `profile_primary_dim`, `profile_on_primary`, `profile_outline`) mapeados a valores de `code.html` / `DESIGN.md`, sin sustituir colores globales de toda la app.
- [x] 1.2 Añadir `drawable` de **gradiente** (p. ej. 135°) de `profile_primary` → `profile_primary_dim` para botón Guardar / Establecer contraseña.
- [x] 1.3 En `dimens.xml`: padding horizontal contenido ~24dp; `profile_field_corner` ~12dp; espaciados ~24dp / ~32dp entre bloques; altura botón primario ~64dp; dimen sp para label ~10sp si aplica.

## Phase 2: Estilos (sin tocar fuente global)

- [x] 2.1 `TextAppearance` para **labels** de campo: mayúsculas, tamaño pequeño, tracking, color tipo outline (R6).
- [x] 2.2 Estilo o `materialThemeOverlay` para `TextInputLayout` **Filled** del contenido: colores de caja y foco alineados a R5.

## Phase 3: Layout — solo contenido central

- [x] 3.1 **No** modificar estructura visual de `Toolbar` ni de `bottom_nav_*` / `BottomifyNavigationView` (R2).
- [x] 3.2 Fondo del scroll y cabecera **start-aligned**: avatar ~96dp, anillo/fondo tonal, FAB editar primary; `TextView` nombre + email (R4).
- [x] 3.3 Formulario: label + `TextInputLayout` filled por campo; sin `Divider` de sección; orden como `code.html` (R5–R7).
- [ ] 3.4 Opcional R14: variante `layout-w600dp` u otro recurso con dos columnas para teléfono + género.
- [x] 3.5 Botón primario: pill + drawable gradiente + texto `@string/...` (R8).
- [x] 3.6 Desactivar: estilo texto centrado + icono, color error (R9).
- [x] 3.7 RTL: `paddingStart`/`End` en contenedor del contenido (R15).

## Phase 4: `ProfileActivity.java`

- [x] 4.1 Bind cabecera (nombre/email) desde `getProfile` y sincronización razonable con formulario (R4).
- [x] 4.2 Tintes solo en contenido scrollable / TIL; no alterar toolbar ni bottom nav (R2).
- [x] 4.3 Adaptar o sustituir lógica de outlines por estilos **filled** (R5).
- [x] 4.4 Mantener visibilidad sin contraseña y `positionDeactivateInfoBelow()` con la nueva jerarquía (R12).

## Phase 5: Diálogos y verificación

- [ ] 5.1 Opcional: tonalidad de `password_entry_layout.xml` con tokens de perfil.
- [x] 5.2 `./gradlew assembleDebug`.
- [ ] 5.3 Manual: comparar con `code.html` (solo main); barras intactas; claro/oscuro; flujos con/sin contraseña; RTL opcional.
- [x] 5.4 Cotejar escenarios S1–S6 de `spec.md` (implementación + build; QA dispositivo en 5.3).
