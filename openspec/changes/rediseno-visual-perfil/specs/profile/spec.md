# Delta: profile — rediseño visual (sin avatar, datos en card)

> Cambio: `rediseno-visual-perfil`. Delta sobre [`openspec/specs/profile/spec.md`](openspec/specs/profile/spec.md). Comportamiento funcional (solo lectura, sin gestión suscripción) **sin cambio**; solo **presentación**.

## ADDED Requirements

### Requirement: Ausencia de avatar

El contenido scrollable de Perfil **SHALL NOT** incluir **avatar**, imagen circular de usuario, anillo decorativo alrededor de foto ni control tipo FAB de edición de foto asociado a la cabecera.

#### Scenario: Apertura sin cabecera de imagen

- **GIVEN** usuario autenticado con datos de perfil cargados  
- **WHEN** visualiza la pantalla Perfil  
- **THEN** no aparece ningún componente de avatar o foto de perfil en la zona de contenido  

#### Scenario: Tema claro u oscuro

- **GIVEN** tema claro u oscuro  
- **WHEN** el usuario hace scroll por el inicio del contenido  
- **THEN** la primera información visible son los datos de cuenta (según tarjeta) o el título de sección, **no** una imagen circular de usuario  

### Requirement: Datos personales en tarjeta tipo suscripción

Los campos **nombre completo**, **correo**, **número de teléfono** y **género** (etiqueta + valor, solo lectura) **SHALL** mostrarse **dentro de un contenedor tipo tarjeta** (`MaterialCardView` o equivalente) con **paridad visual** frente a la tarjeta de **suscripción activa** (mismo orden de magnitud en radio de esquinas, elevación/sin trazo, padding interno, superficie según tema claro/oscuro). **SHALL NOT** implicar edición ni nuevos controles interactivos.

#### Scenario: Coherencia visual entre tarjetas

- **GIVEN** usuario con datos de perfil y bloque de suscripción activa visible  
- **WHEN** compara la tarjeta de datos personales y la de suscripción activa  
- **THEN** se perciben como **misma familia** de componente (tarjeta), sin contradicción fuerte de estilo entre ambas  

#### Scenario: Solo lectura preservada

- **GIVEN** la tarjeta de datos personales  
- **WHEN** el usuario intenta interactuar como si fuera formulario  
- **THEN** no hay `TextInput` editable ni botones de guardar en esa tarjeta  

## MODIFIED Requirements

### Requirement: R2 — Contenido de perfil (solo lectura)

**Nueva redacción:** Dentro del scroll **SHALL** mostrarse al menos **nombre completo**, **correo**, **número de teléfono** y **género** (etiquetas + valores no editables) **agrupados en una tarjeta** alineada visualmente con la tarjeta de suscripción activa. **SHALL NOT** mostrarse formulario `TextInput` editable, **avatar**, FAB de edición de foto, botones guardar/contraseña/desactivar ni galería desde esta pantalla.

*(Previamente: mismos campos sin exigir contenedor tipo tarjeta ni prohibición explícita de avatar en spec.)*

#### Scenario: S1 actualizado (tabla principal)

- **GIVEN** usuario autenticado  
- **WHEN** abre Perfil  
- **THEN** ve los cuatro datos en solo lectura **dentro de la tarjeta de perfil** y **sin** avatar  

## REMOVED Requirements

Ninguno explícito del spec base; la nota de **cabecera con avatar** de referencias históricas (`Perfil Design`) **SHALL NOT** aplicarse como obligación visual en esta iteración.

## Scenarios adicionales (regresión)

### S-card — Orden vertical

- **GIVEN** suscripción activa e historial presentes  
- **WHEN** el usuario hace scroll de arriba abajo  
- **THEN** el orden **SHALL** ser: tarjeta datos personales → bloque suscripción activa (según spec base R3) → historial (sin alterar reglas de negocio del spec base)  
