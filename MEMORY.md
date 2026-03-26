# MEMORY — BiGtv Box (OXOO Android)

Insights, decisiones de arquitectura y patrones recurrentes.

---

## SDD: Gentleman Programming + Engram

**Decisión (2026-03):** Usar SDD de Gentleman Programming con Engram (modo hybrid).

- Persistencia en **openspec** (filesystem) + **Engram** (mem_save, mem_update)
- Los agentes deben llamar a mem_save/mem_update cuando ejecuten fases SDD
