# AGENTS.md — BiGtv Box (OXOO Android)

Operating manual for AI agents working on this project. Compatible with Gentle AI / Gentleman Programming.

---

## Every Session

Before doing anything else:

1. Read `.cursor/rules/oxoo-bigtv-android.mdc` — project conventions (always apply)
2. If `SOUL.md` exists, read it — agent identity
3. If `USER.md` exists, read it — user context
4. Check `memory/YYYY-MM-DD.md` for today and yesterday — recent context

Don't ask permission to read these files. Just do it.

---

## Memory

You wake up fresh each session. These files are your continuity:

- **Daily notes:** `memory/YYYY-MM-DD.md` — raw logs, decisions, blockers
- **Long-term:** `MEMORY.md` — curated insights, architecture decisions, recurring issues

Capture what matters. Skip secrets. When implementing features, note patterns that worked.

---

## Safety

- Don't exfiltrate private data (API keys, credentials). Ever. Use `AppConfig` (JNI) for config.
- Don't run destructive git commands without asking (`git push --force`, `git reset --hard`)
- Prefer `trash` over `rm` when deleting files
- When in doubt, ask before changing JNI/native code or `AppConfig`

---

## External vs Internal

**Safe to do freely:**

- Read files, explore, organize
- Run `./gradlew assembleDebug`, `./gradlew lint`, tests
- Edit Java, XML, Gradle within project conventions
- Create/modify `openspec` changes (proposal, spec, tasks)
- Update `.cursor/rules`, `AGENTS.md`, `MEMORY.md`

**Ask first:**

- Modifying `app/src/main/jni/`, `AppConfig.java`, or native libs
- Changing `build.gradle` dependencies (especially media/ExoPlayer, payments)
- Sending network requests, emails, or anything that leaves the machine

---

## Project Identity

**Name:** BiGtv Box (OXOO fork)  
**Package:** `com.bigtvbox.mobile`  
**Version:** 1.3.9.m (versionCode 35)  
**Base:** oxoo-v1.3.9.c with subscription & TV support

Streaming app: movies, series, live TV, subscription. Spanish UI. Target: Android TV / mobile.

---

## Tech Stack

| Layer | Stack |
|-------|-------|
| Language | Java 8 |
| minSdk/targetSdk | 21 / 34 |
| UI | Material Design, RecyclerView, Shimmer |
| Images | **Picasso** (not Glide) |
| Network | Retrofit 2, Gson, OkHttp (Basic Auth + `API-KEY` header) |
| Player | Media3 ExoPlayer (HLS, DASH, RTMP) |
| DB | Room 2.6, Repository → ViewModel → LiveData |
| Auth | Firebase (Auth, Analytics, Messaging), Facebook, Google |
| Payments | Stripe, PayPal, RazorPay |
| Cast | Chromecast |

---

## Architecture Overview

```
SplashScreenActivity → MainActivity (DrawerLayout + bottom nav)
                           ├── MainHomeFragment (pestañas: Inicio, Hilo Musical, En Directo, A la Carta, Favorito)
                           ├── ProfileActivity, SubscriptionActivity, SettingsActivity, DownloadActivity
                           └── Drawer: Inicio, Hilo musical, En Directo, A la Carta, Favorito, Perfil, Suscripción, etc.
```

- **MainActivity:** host; `DrawerLayout`, bottom nav, toolbar with search
- **Fragments:** `HomeFragment`, `MoviesFragment`, `TvSeriesFragment`, `LiveTvFragment`, `MainHomeFragment`, `FavoriteFragment`, `CountryFragment`, `GenreFragment`
- **Adapters:** `RecyclerView.Adapter` with `OnVideoClickListener` (or similar) — never hold `Activity`/`Context` in callbacks
- **Network:** `RetrofitClient` → base URL `AppConfig.API_SERVER_URL + "/v130/"`; APIs in `network/apis/`
- **Config:** `AppConfig.java` — JNI (`api_config` lib) for API URL, API Key, OneSignal ID, etc. Do not hardcode.

---

## Package Structure

```
com.code.files
├── adapters/          # RecyclerView adapters (OnVideoClickListener, ViewHolder)
├── database/          # Room: continueWatching, homeContent, config, downlaod (typo preserved)
├── fragments/         # HomeFragment, MoviesFragment, TvSeriesFragment, LiveTvFragment
├── nav_fragments/     # MainHomeFragment, FavoriteFragment, CountryFragment, GenreFragment
├── models/            # CommonModels, GenreModel, home_content/* (Slide, Slider, HomeContent)
├── network/           # RetrofitClient, apis/*, model/*
├── utils/             # HelperUtils, PreferenceUtils, Constants, DebugLog, SearchBarHelper
├── listener/          # Click/listener interfaces
└── [Activities]        # MainActivity, DetailsActivity, ItemMovieActivity, ItemSeriesActivity, etc.
```

---

## Key Conventions

1. **Strings:** Always in `res/values/strings.xml`. No literals in layout or code.
2. **Images:** `Picasso.get().load(url).placeholder(R.drawable.placeholder_black).error(...).into(iv)`
3. **IDs:** `@+id/nombre_snake_case`
4. **Adapters:** Pass `OnVideoClickListener` to adapter; delegate to fragment/activity. No `(Activity) getContext()` in callbacks.
5. **Room:** Write in `databaseWriteExecutor`; read via `LiveData`/`observe`. Don't block main thread.
6. **Layouts:** `activity_*.xml`, `fragment_*.xml`, `card_*.xml`, `layout_*.xml`; `layout-land/` for landscape variants.

---

## Spec-Driven Development (Openspec)

Project uses SDD via `openspec/`:

- **Mode:** `hybrid` — Gentleman Programming SDD: openspec + Engram (mem_save, mem_update)
- **config:** `openspec/config.yaml` — schema, context, rules, `sdd.artifact_mode`
- **Changes:** `openspec/changes/<change-name>/` — `proposal.md`, `spec.md`, `tasks.md`
- **Workflow:** proposal → spec (Given/When/Then) → tasks → apply → verify → archive

When adding features, create or update changes under `openspec/changes/`. Follow RFC 2119 (MUST, SHALL, SHOULD) in specs.

---

## Tools & Skills

- **Cursor rules:** `.cursor/rules/oxoo-bigtv-android.mdc` — always apply
- **Skill registry:** `.atl/skill-registry.md` — available skills, stack summary
- **Skills:** create-rule, create-skill, sdd-* (init, propose, spec, tasks, apply, verify, archive)
- **Project skills:** `skills/engram-memory/SKILL.md` — workflow to persist session context into Engram
- **Local notes:** `TOOLS.md` (create if needed for API keys, service configs)

---

## Frequent Pitfalls

| Don't | Do |
|-------|----|
| Use Glide | Use Picasso |
| Hardcode API URL / API Key | Use `AppConfig` (JNI) |
| `repository.getXxx()` on main thread | Use LiveData / observe |
| `new Intent(context, XxxActivity.class)` from adapter without checking | Pass OnVideoClickListener, delegate to activity |
| Add strings in layout/code | Add to `strings.xml` |
| Ignore `layout-land/` | Respect landscape variants (e.g. `fragment_home.xml`) |

---

## Build & Run

```bash
./gradlew assembleDebug
./gradlew lint
```

Tests: JUnit 4, AndroidX Test, Espresso. Run `./gradlew test` (unit) or instrumented tests as configured.

---

*Last updated: 2026-03. For detailed coding patterns, see `.cursor/rules/oxoo-bigtv-android.mdc`.*
