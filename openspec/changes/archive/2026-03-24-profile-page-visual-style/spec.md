# Spec: Perfil — fidelidad a `Perfil Design/` (solo contenido)

## Contexto

Referencia obligatoria: carpeta del proyecto **`Perfil Design/`** — **`DESIGN.md`** (sistema “Elevated Editorial” / “Architectural Monolith”) y **`code.html`** (mock HTML; solo la región equivalente a **`<main>`** define el objetivo visual del cuerpo de página).

**Restricción de alcance:** este spec aplica **únicamente** al contenido entre la **toolbar** existente y la **barra de navegación inferior** existente. **NO** se SHALL cambiar fuentes globales de la app, **NO** se SHALL rediseñar la toolbar, **NO** se SHALL rediseñar el `BottomifyNavigationView` ni su contenedor.

## Requirements

1. **R1 — Fuente de verdad**  
   El área de contenido scrollable SHALL implementarse para ser **lo más fiel posible** a `Perfil Design/code.html` (`<main>`) y a las reglas de `Perfil Design/DESIGN.md` (capas tonales, “no-line” para seccionar, inputs rellenos sin contorno negro pesado, separación por espacio vertical).

2. **R2 — Barras fuera de alcance**  
   La `Toolbar` de `activity_profile.xml` y el bloque inferior (`bottom_nav_divider`, `bottom_nav_host`, `BottomifyNavigationView`) SHALL **permanecer** con el mismo comportamiento y **sin** cambios visuales o de estructura introducidos por este cambio (salvo ajuste mínimo inevitable de padding del `FrameLayout` padre si se documenta).

3. **R3 — Fuentes**  
   El contenido SHALL usar la **misma familia tipográfica** que el resto de la actividad/tema de la app (p. ej. Amazon en temas actuales). **NO** se SHALL añadir Manrope, Inter ni cambiar `fontFamily` a nivel tema global para Perfil.

4. **R4 — Cabecera de perfil (como mock)**  
   Dentro del scroll SHALL existir una cabecera **alineada a `start`**: avatar circular (~96dp equivalente en `code.html` “w-24”), fondo/anillo tonal tipo `surface-container-high` sobre `surface-container-low`; control de editar foto como FAB circular **primary** (`#4e6073`) con icono claro; **debajo**, título con nombre de usuario (tipografía grande, negrita, color `on-surface` `#2b3437` en claro) y línea secundaria con email (color tipo `on-surface-variant`). Los valores SHALL reflejar datos del usuario (binding desde `ProfileActivity` / `getProfile`).

5. **R5 — Campos de formulario**  
   Los inputs del formulario (nombre, email, teléfono, género, contraseñas) SHALL usar apariencia **filled / tonal** alineada al mock: fondo tipo `surface-container-low` (`#f1f4f6`), esquinas ~12dp (`rounded-xl`), **sin** estética de caja outlined negra dominante; estado foco SHOULD usar indicación suave (p. ej. borde o ring con `primary` a baja opacidad), coherente con “ghost border” del diseño. **NO** se SHALL usar `Divider` visibles para agrupar secciones.

6. **R6 — Labels**  
   Cada campo SHALL tener etiqueta visible estilo mock: texto **mayúsculas**, tamaño pequeño (~10sp), tracking amplio, color tipo `outline` / secundario, alineada al campo (equivalente a labels sobre inputs en `code.html`).

7. **R7 — Espaciado**  
   Entre grupos de campos y antes de acciones SHALL haber espacio vertical generoso equivalente a `space-y-6` / `space-y-8` del mock (p. ej. 24dp y 32dp en `dimens`); SHOULD haber padding horizontal mínimo ~24dp en el contenedor del contenido (`px-6` del mock).

8. **R8 — Botón primario**  
   El botón Guardar (y el de establecer contraseña cuando aplique) SHALL ser ancho completo, altura generosa (~64dp), forma **pill** (radio máximo), fondo con **gradiente lineal** de `#4e6073` a `#425467` y texto color `on-primary` (`#f4f8ff` o equivalente del mock). El texto del botón SHALL seguir viniendo de `strings.xml`.

9. **R9 — Desactivar cuenta**  
   La acción de desactivar SHALL presentarse como control **secundario** centrado: estilo texto (sin bloque rojo sólido a ancho completo como botón primario), color error/tonal acorde al mock, con icono si el diseño lo muestra; SHALL mantener el mismo flujo de diálogo actual.

10. **R10 — Textos**  
    Toda cadena visible en el contenido y en diálogos asociados al flujo Perfil SHALL permanecer en `strings.xml` (sin literales en inglés en XML de la pantalla).

11. **R11 — Tema oscuro**  
    En tema oscuro, el contenido scrollable SHALL usar superficies anidadas legibles (sin líneas 1px de sección), **sin** forzar glass/blur en toolbar ni bottom bar.

12. **R12 — Flujo sin contraseña**  
    Cuando `!user.isPasswordAvailable()`, la visibilidad de bloques de contraseña / guardar / establecer SHALL seguir siendo coherente (sin cajas vacías visibles); anclaje del bloque de desactivación SHALL evitar solapes.

13. **R13 — Comportamiento**  
    Guardar, foto, establecer contraseña, desactivar y navegación inferior SHALL conservar la misma lógica de negocio y red.

14. **R14 — Layout responsivo (opcional)**  
    En **ancho suficiente** (p. ej. `sw600dp` o `layout-w600dp`), teléfono y género MAY mostrarse en **dos columnas** como en `code.html` (`md:grid-cols-2`); en móvil estrecho SHALL apilarse en una columna.

15. **R15 — RTL**  
    El contenido SHALL usar `marginStart`/`End`, `paddingStart`/`End` y gravedades `start`/`end` donde aplique.

## Scenarios

### S1 — Fidelidad al mock (claro)

**Given** tema claro y referencia `Perfil Design/code.html`  
**When** el usuario abre Perfil y hace scroll solo por el contenido  
**Then** ve cabecera start-aligned, campos filled tonales, botón pill con gradiente y desactivar tipo texto, sin líneas divisoras duras (R1, R4–R9)  
**And** toolbar y bottom nav se ven como antes de este rediseño (R2).

### S2 — Sin cambio de fuentes globales

**When** se inspecciona el tema de la actividad  
**Then** no hay nueva `fontFamily` global Manrope/Inter aplicada por este cambio (R3).

### S3 — Tema oscuro (contenido)

**Given** tema oscuro activo  
**When** el usuario ve el contenido de Perfil  
**Then** contraste y capas son legibles sin rediseñar barras (R11, R2).

### S4 — Datos en cabecera

**Given** `getProfile` devuelve nombre y email  
**When** se muestra la pantalla  
**Then** la cabecera muestra esos valores acorde al mock (R4).

### S5 — Guardar y flujos existentes

**When** el usuario guarda o usa establecer contraseña / desactivar  
**Then** el comportamiento es el de R13; mensajes siguen en español desde recursos (R10).

### S6 — RTL

**Given** configuración RTL  
**When** se abre el contenido de Perfil  
**Then** alineación y márgenes respetan start/end (R15).
