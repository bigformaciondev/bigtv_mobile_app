# Tasks: rediseno-visual-perfil

- [x] `activity_profile.xml`: eliminar avatar (`profile_avatar_outer`, `user_iv`, FAB edición); título `@string/profile_section_personal`; `MaterialCardView` `profile_personal_card` con nombre, correo, teléfono y género (paridad con `active_plan_card_view`).
- [x] `ProfileActivity.java`: quitar `userIv`, Picasso y `CircleImageView`; sin carga de imagen en `getProfile()`; mismo fondo de tarjeta que suscripción activa en `profile_personal_card`; colores en claro/oscuro (`applyProfileEditorialColors`, `applyPersonalSectionDarkColors`, `reapplySubscriptionDarkColorsIfNeeded`).
- [x] Verificación: `./gradlew assembleDebug`.
