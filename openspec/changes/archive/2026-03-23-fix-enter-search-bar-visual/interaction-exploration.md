# Exploration: Interacción extraña al pulsar Enter en barra de búsqueda

## Contexto del problema

El usuario reporta que al escribir en la barra de búsqueda y pulsar Enter aparece una interacción extraña, "como si quisiera abrir un video random". Aunque no llega a abrir ningún video, visualmente se ve mal. El objetivo es eliminar esa interacción.

## Estado actual

### Cambio previo: `remove-enter-search-bar`

Ya existe un cambio implementado en `SearchBarHelper.setupSearchBarInPlace` que:
- Usa `setImeOptions(EditorInfo.IME_ACTION_NONE)` para que el teclado no muestre acción "Buscar"
- Tiene `setOnEditorActionListener((v, actionId, event) -> true)` para consumir cualquier acción IME
- Tiene `setOnKeyListener` que devuelve `true` (consumir) para `KEYCODE_ENTER` y `KEYCODE_NUMPAD_ENTER` en `ACTION_DOWN`

### Áreas afectadas

- `app/src/main/java/com/code/files/utils/SearchBarHelper.java` — lógica de consumo de Enter
- `app/src/main/res/layout/toolbar.xml` — EditText con `imeOptions="actionSearch"` por defecto (se sobrescribe en código para modo inline)

### Comportamiento esperado vs. observado

| Esperado                     | Observado                                      |
|-----------------------------|------------------------------------------------|
| Enter no hace nada visual   | Interacción extraña, parece abrir un video    |
| Focus permanece en EditText | Posible cambio de focus al RecyclerView       |

## Causas probables

### 1. **KEYCODE_DPAD_CENTER no consumido**

En Android TV y algunos mandos, el botón "OK" / "Seleccionar" envía `KEYCODE_DPAD_CENTER`, no `KEYCODE_ENTER`. El código actual solo consume:

- `KEYCODE_ENTER`
- `KEYCODE_NUMPAD_ENTER`

Si el usuario usa mando/D-pad, `KEYCODE_DPAD_CENTER` no se consume y puede propagarse. Al no consumirse, el evento pasa al siguiente elemento enfocable, lo que puede mover el foco al RecyclerView y mostrar el highlight de selección en un ítem de video.

### 2. **Pérdida de focus al RecyclerView**

Según documentación de Android (p. ej. Stack Overflow):
- Si el EditText pierde el foco al pulsar Enter, el foco puede pasar al RecyclerView.
- Los RecyclerViews con ítems focusables reciben el foco y muestran highlight en el ítem seleccionado.
- El efecto visual ("como abrir un video") encaja con el highlight al enfocar un resultado de búsqueda.

### 3. **ACTION_DOWN vs ACTION_UP**

Se consume el evento en `ACTION_DOWN`. En algunos dispositivos el manejo de foco está ligado a `ACTION_UP`. Consumir solo `ACTION_DOWN` puede dejar que parte del flujo de foco se ejecute en `ACTION_UP` si no se consume explícitamente.

### 4. **Orden de listeners**

El orden de entrega de eventos puede hacer que el foco cambie antes de que el `OnKeyListener` procese el evento, o que alguna lógica por defecto del EditText/IME cambie el foco aunque se devuelva `true`.

## Enfoques posibles

### Opción A: Consumir también KEYCODE_DPAD_CENTER

**Descripción:** Añadir `KEYCODE_DPAD_CENTER` al `OnKeyListener` para consumir el equivalente a Enter en mandos.

- Pros: Cubre Android TV y mandos; cambio local y mínimo.
- Contras: Solo mitigaría un tipo de envío; si el problema es de foco, podría no resolverlo del todo.
- Esfuerzo: Bajo.

### Opción B: Consumir Enter + mantener foco en EditText

**Descripción:** Consumir Enter/DPAD_CENTER y llamar a `searchEditText.requestFocus()` para mantener el foco en el EditText.

- Pros: Evita que el foco pase al RecyclerView; solución directa al problema visual.
- Contras: Hay que asegurarse de no provocar parpadeos o ciclos de focus.
- Esfuerzo: Bajo.

### Opción C: Consumir en ACTION_UP además de ACTION_DOWN

**Descripción:** Consumir tanto `ACTION_DOWN` como `ACTION_UP` para Enter/DPAD_CENTER.

- Pros: Evita efectos residuales del ciclo completo del evento.
- Contras: Más código; puede ser redundante si ya se consume en DOWN.
- Esfuerzo: Bajo.

### Opción D: Combinación A + B + C

**Descripción:** Consumir `KEYCODE_ENTER`, `KEYCODE_NUMPAD_ENTER` y `KEYCODE_DPAD_CENTER`, en ambos `ACTION_DOWN` y `ACTION_UP`, y llamar a `requestFocus()` tras consumir.

- Pros: Cobertura amplia; reduce al máximo la propagación y la pérdida de foco.
- Contras: Cambio más amplio; requiere pruebas en varios dispositivos.
- Esfuerzo: Medio (bajo en código, medio en pruebas).

## Recomendación

Recomiendo el **enfoque D** (combinación), con esta implementación:

```java
// En setupSearchBarInPlace, reemplazar el bloque actual:
searchEditText.setImeOptions(EditorInfo.IME_ACTION_NONE);
searchEditText.setOnEditorActionListener((v, actionId, event) -> true);
searchEditText.setOnKeyListener((v, keyCode, event) -> {
    if ((keyCode == KeyEvent.KEYCODE_ENTER
            || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER
            || keyCode == KeyEvent.KEYCODE_DPAD_CENTER)
            && (event.getAction() == KeyEvent.ACTION_DOWN
                || event.getAction() == KeyEvent.ACTION_UP)) {
        v.requestFocus(); // Mantener foco, evitar que pase al RecyclerView
        return true;
    }
    return false;
});
```

Alternativa más conservadora: usar solo **A + B** (añadir DPAD_CENTER y `requestFocus()`), sin modificar el manejo de ACTION_UP si con eso se logra el efecto deseado.

## Riesgos

- `requestFocus()` podría interferir con el cierre del teclado en algunos dispositivos.
- Consumir `KEYCODE_DPAD_CENTER` podría afectar otros usos del D-pad en el mismo EditText si hubiera navegación con flechas (poco habitual aquí).
- Conviene probar en Android TV y en móvil con teclado físico.

## Listo para propuesta

Sí. El problema está acotado, las causas probables identificadas y la solución propuesta es acotada y reversible.

## Próximos pasos sugeridos

1. Crear proposal para el cambio `fix-enter-search-bar-visual`.
2. Actualizar spec si es necesario (añadir DPAD_CENTER, requestFocus).
3. Implementar y probar en al menos móvil y TV (si disponible).
