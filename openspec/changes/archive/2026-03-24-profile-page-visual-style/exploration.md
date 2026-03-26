# Exploration: Perfil minimalista / estilo Apple

## Exploration: Perfil minimalista / estilo Apple

### Current State

- **Layout** (`activity_profile.xml`): raíz `RelativeLayout` + `NestedScrollView` + `RelativeLayout` con muchos `layout_below`. Avatar 120dp centrado, `CircleImageView` + icono editar. Los `TextInputLayout` de nombre, email, teléfono y contraseñas **no** declaran el mismo `style` explícito que género (género usa `Widget.MaterialComponents.TextInputLayout.OutlinedBox.Dense.ExposedDropdownMenu`). Hints de contraseñas y botón "Set Password" están **hardcodeados en inglés** en XML.
- **Tema**: `AppThemeLight` / `AppThemeDark` definen `textInputStyle` → `MyTextInputLayoutLight` / `MyTextInputLayoutDark` (OutlinedBox.Dense) con `boxStrokeColor` y `hintTextColor`. El comportamiento visual final depende de que cada `TextInputLayout` respete el tema; unificar estilos en XML evita ambigüedad.
- **Actividad** (`ProfileActivity.java`): antes de `setContentView`, tema claro/oscuro desde SharedPreferences. Toolbar: fondo blanco o `black_window_light`, título **literal** `"Perfil"`, tinte de título e icono navegación. Solo `gender_spinner` recibe `setBoxStrokeColorStateList` / `setHintTextColor` en código; el resto de campos no tiene el mismo tratamiento explícito.
- **Flujos visibilidad**: si `!user.isPasswordAvailable()`, se ocultan `btnUpdate`, `etCurrentPassword`, `etPass` y se muestra `setPasswordBtn`. La visibilidad se aplica a los **EditText**, no a los `TextInputLayout` padre (`passwordField`, `currentPasswordField`), por lo que en modo “sin contraseña” pueden quedar contornos o espacio vacío de los layouts — algo a tener en cuenta en un rediseño limpio.
- **Otros textos**: diálogo de género con `"Male"` / `"Female"` y título `"Select Gender"` en código; toasts y mensajes en inglés en varios puntos; progreso `"Porfavor espera"` mezclado. Para un look “Apple” suele ir unido a **copy en español** y **sentence case** (menos `textAllCaps` en botones).

### Affected Areas

- `app/src/main/res/layout/activity_profile.xml` — estructura, densidad, agrupación visual, strings, botones.
- `app/src/main/java/com/code/files/ProfileActivity.java` — toolbar, tintes de TIL si se unifica tratamiento, título; opcionalmente visibilidad de `TextInputLayout` contenedores.
- `app/src/main/res/values/strings.xml` — hints, título toolbar, género, mensajes de validación alineados a convención del proyecto.
- `app/src/main/res/values/styles.xml` (y opcionalmente `dimens.xml`, `colors.xml`) — estilo reutilizable “perfil” o refinamiento de `MyTextInputLayout*` para stroke más fino / menos ruido (minimalismo).
- Referencia interna: `activity_subscription.xml` / `SubscriptionActivity` (cambio archivado premium) — patrones de card, espaciado y jerarquía ya acordados para BiGtv.

### Approaches

1. **Refinar sobre el layout actual (menor riesgo)**  
   - Mantener IDs y `RelativeLayout` donde sea posible; añadir `style` outlined consistente a todos los TIL; sustituir `Button` por `MaterialButton` con `cornerRadius`, menos altura fija 60dp, `textAllCaps=false`; agrupar avatar en `MaterialCardView` ligero o solo más padding y tipografía secundaria para “Cuenta”.  
   - Pros: pocos cambios en Java, bajo riesgo de regresión.  
   - Cons: sigue siendo anidación `RelativeLayout`; menos “aire” que un diseño tipo lista iOS.  
   - Effort: **Low–Medium**

2. **Reestructurar a `LinearLayout` / `ConstraintLayout` + secciones**  
   - Bloque superior: avatar + acción editar; bloque “Datos personales”; bloque “Seguridad”; pie con texto desactivación + botón destructivo tipo outlined o texto enlazado estilo iOS (en Material: `TextButton` + confirmación).  
   - Pros: espaciado predecible, más fácil aplicar márgenes generosos estilo Apple.  
   - Cons: hay que reenganchar `layout_below` y verificar que ningún ID cambie sin actualizar Java.  
   - Effort: **Medium**

3. **Toolbar tipo “grandes títulos” / colapsable**  
   - `CoordinatorLayout` + `AppBarLayout` con título grande que encoge al hacer scroll (patrón cercano a iOS large title).  
   - Pros: muy reconocible como “moderno”.  
   - Cons: más XML y posible fricción con bottom nav existente; mayor superficie de prueba.  
   - Effort: **Medium–High**

### Recommendation

Combinar **(1) + elementos de (2)**: unificar TIL outlined vía tema o style explícito, mover textos a `strings.xml`, `MaterialButton` con radios 12dp y sin caps forzadas, más **padding vertical** entre grupos (p. ej. 24dp antes del bloque destructivo). Opcional: card muy sutil solo alrededor del avatar o del bloque formulario. Reservar **(3)** solo si el producto quiere explícitamente large titles; no es necesario para un salto claro a minimalista.

### Risks

- Ocultar solo `EditText` y no el `TextInputLayout` padre deja UI “rota” en modo sin contraseña; el rediseño debería ocultar los contenedores o usar `GONE` en los tres (`passwordField`, `currentPasswordField`, `saveButton` / `setPasswordBtn`) de forma coherente.
- RTL: mantener `marginStart`/`End` y `gravity` start.
- Cualquier cambio de ID rompe `ProfileActivity` y tests instrumentados si los hubiera.

### Ready for Proposal

**Sí.** La propuesta existente (`proposal.md`) ya cubre alineación BiGtv y strings; conviene **actualizarla** con una línea explícita de inspiración Apple: tipografía/jerarquía, aire en blanco, botones sentence case, posible card ligera y toolbar más neutra (sin elevación fuerte o con color superficie unificada al fondo).

---

## Envelope (orchestrator)

- **status**: complete  
- **executive_summary**: Perfil hoy mezcla TIL sin estilo uniforme en XML, textos en inglés en layout y Java, botones 60dp en mayúsculas y visibilidad solo en EditText para el flujo sin contraseña. Un rediseño minimalista tipo Apple encaja bien con outlined unificado, más espacio, MaterialButton redondeado, strings en español y, si aplica, ocultar `TextInputLayout` completos.  
- **artifacts**: `openspec/changes/2026-03-24-profile-page-visual-style/exploration.md`  
- **next_recommended**: Actualizar `proposal.md` con “Apple/minimal” y ejecutar `tasks.md` (apply) o ampliar `spec.md` con criterios de botones y jerarquía tipográfica.  
- **risks**: Regresión en flujo `isPasswordAvailable`, RTL, IDs.
