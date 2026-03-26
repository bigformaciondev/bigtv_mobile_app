# Archive report: unificacion-perfil-suscripcion

**Fecha de archivo:** 2026-03-26  
**Modo:** openspec (filesystem)

## Resumen

Cambio SDD cerrado: Perfil unificado en solo lectura con suscripción + historial; eliminación de `SubscriptionActivity` y entrada drawer Suscripción; `RelatedTvAdapter` → `PurchasePlanActivity` sin plan.

## Specs sincronizados

| Dominio | Acción |
|---------|--------|
| `profile` | **Reemplazo** del contenido de `openspec/specs/profile/spec.md` por requisitos canónicos alineados al delta y a la implementación (R1–R8 + tabla de escenarios + nota de obsolescencia del spec editorial previo). |

## Contenido archivado (snapshot)

- `proposal.md`
- `design.md`
- `tasks.md` (completado)
- `specs/profile/spec.md` (delta)

## Verificación

- `verify-report.md`: no presente en el cambio (verificación vía `./gradlew assembleDebug` en implementación).

## Trazabilidad

- Implementación: `ProfileActivity`, `activity_profile.xml`, `MainActivity`, `strings.xml`, `RelatedTvAdapter`, eliminación `SubscriptionActivity` / `activity_subscription.xml`, `AndroidManifest`.

## SDD

Ciclo: proposal → spec delta → design → tasks → apply → archive.
