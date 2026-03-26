# Proposal: Rediseño visual — página Perfil

## Intent

Mejorar la **presentación visual** de `ProfileActivity` (contenido entre toolbar y barra inferior) manteniendo el comportamiento acordado en [`openspec/specs/profile/spec.md`](openspec/specs/profile/spec.md): **solo lectura**, datos personales, bloque de suscripción activa e historial, **sin** reintroducir edición de perfil, CTAs de gestión de suscripción ni cambios de navegación global.

El objetivo es un aspecto más **coherente con BiGtv** (capas, espaciado, tipografía de sección, tarjetas, estados vacíos/shimmer) y, cuando aplique, mayor alineación con la referencia **`Perfil Design/`** en modo **consulta** (no formulario).

## Scope

### In Scope

- Layout y recursos: [`activity_profile.xml`](app/src/main/res/layout/activity_profile.xml), [`colors.xml`](app/src/main/res/values/colors.xml) / `values-night`, [`dimens.xml`](app/src/main/res/values/dimens.xml), estilos y drawables usados solo por esta pantalla.
- Ajustes visuales en bloques existentes: avatar/cabecera, filas de datos (labels + valores), títulos de sección «Suscripción activa» / historial, `MaterialCardView` de plan activo, lista de historial, contenedor vacío, `ShimmerFrameLayout`.
- Tema claro y oscuro: contraste, fondos de superficie, tintes de iconos y textos según [`ProfileActivity`](app/src/main/java/com/code/files/ProfileActivity.java) (métodos de reaplicación de color si hace falta).
- **RTL**: márgenes y gravedades `start`/`end`.
- Cadenas nuevas solo si hace falta copy de sección; resto en [`strings.xml`](app/src/main/res/values/strings.xml).

### Out of Scope

- Cambiar **lógica de negocio**, endpoints, `AppConfig`/JNI, o volver a campos editables.
- Rediseñar **Toolbar** o **BottomifyNavigationView** (mismo criterio que el spec: barras fuera del rediseño de «solo contenido» salvo coherencia mínima de color de fondo del `main_content`).
- Nuevas dependencias Gradle o librerías de UI.

## Approach

1. Auditoría visual frente a `Perfil Design/DESIGN.md` y mock `code.html` **limitada a lectura** (jerarquía, espaciado, radios, tonos de superficie).
2. Unificar tokens (p. ej. secciones con título + subtítulo opcional, separación vertical consistente, radios de card alineados al resto de la app).
3. Refinar `ProfileActivity` para aplicar colores en tema oscuro de forma mantenible (evitar duplicar lógica frágil; reutilizar patrones de otras pantallas BiGtv si existen).
4. Validar en **layout** estrecho y, si existe, variante `layout-land` / ancho grande.

## Affected Areas

| Área | Impacto |
|------|---------|
| `app/src/main/res/layout/activity_profile.xml` | Modified |
| `values/colors.xml`, `values-night/colors.xml` | Modified (tokens Perfil) |
| `values/dimens.xml`, `values/styles.xml` | Modified |
| `drawable/` (fondos, ripple) | Create/Modify |
| `ProfileActivity.java` | Modified (solo tema/colores si aplica) |

## Risks

| Risk | Likelihood | Mitigation |
|------|------------|------------|
| Regresión en legibilidad tema oscuro | Med | Checklist manual claro/oscuro |
| Historial RecyclerView + nested scroll | Baja | Probar scroll anidado tras cambios de padding |

## Rollback Plan

Revertir commit o restaurar XML/recursos/`ProfileActivity` desde la revisión anterior estable.

## Dependencies

- Ninguna externa. Opcional: mockups o capturas de diseño si el equipo los aporta.

## Success Criteria

- [ ] Perfil se percibe visualmente renovado (jerarquía, espaciado, coherencia BiGtv) sin alterar reglas funcionales del spec de perfil.
- [ ] Sin regresiones de solo lectura ni aparición de botones de gestión prohibidos.
- [ ] `./gradlew assembleDebug` correcto; prueba manual claro/oscuro y RTL básico.
