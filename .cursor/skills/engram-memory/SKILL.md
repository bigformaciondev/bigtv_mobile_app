---
name: engram-memory
description: >
  Enables always-on Engram persistence and context recall for this project: at the start of EVERY user prompt,
  load Engram context (mem_context + mem_search), and at the end of EVERY interaction, persist the user prompt
  and key learnings/decisions to Engram. Use when the user says "/engram-memory", "activar engram", "memoria engram",
  "persistir todo", or asks to always remember context across sessions.
---

# /engram-memory

## Propósito

Este skill define un **workflow repetible** (no un comando real del editor) para que el agente:

- **Antes de responder cada prompt**: consulte Engram para traer contexto relevante.
- **Después de cada interacción**: persista lo importante en Engram para que sobreviva a futuras sesiones.

## Reglas críticas

- **No guardar secretos**: nunca persistir API keys, credenciales, tokens, valores de `AppConfig`/JNI, ni información sensible.
- **Proyecto**: usar `OXOO-ANDROID` como `project`.
- **Scope**: usar `project` (no `personal`) salvo que el usuario pida explícitamente lo contrario.
- **Session ID**: usar un id estable por sesión (recomendado: `OXOO-ANDROID-YYYYMMDD-HHMMSS`).
- **Persistencia “de todo” ≠ log completo**: no es buena idea guardar literalmente cada línea del chat. Persistir:
  - el prompt del usuario (siempre)
  - decisiones, fixes, patrones, cambios de archivos, gotchas (alto valor)
  - aprendizajes resumidos (siempre)

## Workflow obligatorio (ejecutar SIEMPRE)

### A) Bootstrap (una vez por sesión)

1) Llamar `mem_session_start` con:
- `project`: `OXOO-ANDROID`
- `id`: `<session_id>`
- `directory`: ruta absoluta del workspace (si está disponible)

### B) Al inicio de CADA prompt (antes de razonar / responder)

1) Cargar contexto reciente del proyecto:
- Llamar `mem_context` con:
  - `project`: `OXOO-ANDROID`
  - `scope`: `project`
  - `limit`: 20

2) Buscar recuerdos relevantes para el prompt actual:
- Llamar `mem_search` con:
  - `project`: `OXOO-ANDROID`
  - `scope`: `project`
  - `limit`: 10–20
  - `query`: una consulta corta derivada del prompt (keywords + intención). Ejemplos:
    - “dark mode settings drawer”
    - “bug crash search results adapter”
    - “subscription page visual style”

3) (Opcional) Si el prompt sugiere un tema durable nuevo, pedir una clave estable:
- Llamar `mem_suggest_topic_key` con un resumen del tema para obtener `topic_key` recomendado.

### C) Al final de CADA interacción (después de completar el trabajo / respuesta)

1) Persistir el prompt del usuario (siempre):
- Llamar `mem_save_prompt` con:
  - `project`: `OXOO-ANDROID`
  - `session_id`: `<session_id>`
  - `content`: el prompt del usuario (verbatim)

2) Persistir decisiones/fixes/patrones (cuando aplique):
- Llamar `mem_save` para cada ítem “alto valor” con:
  - `project`: `OXOO-ANDROID`
  - `scope`: `project`
  - `session_id`: `<session_id>`
  - `type`: `decision` | `architecture` | `bugfix` | `pattern` | `config` | `discovery` | `learning`
  - `title`: corto y buscable
  - `topic_key`: estable si es algo que podría actualizarse luego (recomendado)
  - `content`: OBLIGATORIO en este formato:

```markdown
**What**: ...
**Why**: ...
**Where**: ...
**Learned**: ...
```

3) Capturar aprendizajes automáticamente (siempre):
- Incluir (aunque sea de forma interna) un bloque de aprendizaje y pasarlo a `mem_capture_passive`:

```markdown
## Key Learnings:
- ...
- ...
```

- Llamar `mem_capture_passive` con:
  - `project`: `OXOO-ANDROID`
  - `session_id`: `<session_id>`
  - `source`: `session-loop`
  - `content`: texto que contenga el bloque `## Key Learnings:`

### D) Cierre (cuando el usuario termine o cambie de tema de forma clara)

- Llamar `mem_session_summary` si hace falta un resumen formal de la sesión.
- Llamar `mem_session_end` con `id=<session_id>` y un `summary` breve.

## Frases disparadoras (para humanos)

Si el usuario pide activar esto, debe decir algo como:
- “/engram-memory”
- “activa memoria engram”
- “quiero que recuerdes todo en engram”
- “cada prompt revisa engram y guarda contexto”

El agente debe ejecutar el workflow anterior automáticamente desde ese momento.
