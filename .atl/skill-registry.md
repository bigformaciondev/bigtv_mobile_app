# Skill Registry

Project: OXOO-ANDROID (BiGtv Box)  
Generated: SDD init

## Project Conventions

| Source | Path | Notes |
|--------|------|-------|
| Cursor Rules | `.cursor/rules/oxoo-bigtv-android.mdc` | BiGtv Android conventions (alwaysApply) |
| AGENTS.md | Root | Gentle AI operating manual; project context for agents |

## SDD Workflow Skills

| Skill | Trigger |
|-------|---------|
| sdd-init | Initialize SDD, "sdd init", "iniciar sdd" |
| sdd-explore | Explore ideas, investigate codebase before change |
| sdd-propose | Create/update change proposal |
| sdd-spec | Write/update specs (Given/When/Then) |
| sdd-design | Create technical design document |
| sdd-tasks | Break change into task checklist |
| sdd-apply | Implement tasks from change |
| sdd-verify | Validate implementation vs spec |
| sdd-archive | Archive completed change to specs |

## Skills (User-level, non-SDD)

| Skill | Path | Triggers |
|-------|------|----------|
| skill-creator | ~/.cursor/skills/skill-creator/ | Create new skill, add agent instructions, document patterns |
| go-testing | ~/.cursor/skills/go-testing/ | Go tests, teatest, test coverage |
| create-rule | ~/.cursor/skills-cursor/create-rule/ | Create rule, coding standards, .cursor/rules/, AGENTS.md |
| create-skill | ~/.cursor/skills-cursor/create-skill/ | Create or author new Agent Skill |
| update-cursor-settings | ~/.cursor/skills-cursor/update-cursor-settings/ | Modify settings.json, preferences, themes |
| stripe-best-practices | plugin-stripe | Stripe integration best practices |
| upgrade-stripe | plugin-stripe | Upgrade Stripe API/SDK versions |
| implement-design | plugin-figma | Implement UI from Figma designs |
| code-connect-components | plugin-figma | Connect Figma components to code |
| create-design-system-rules | plugin-figma | Design system rules for codebase |

## Stack

- **Platform**: Android (Java 8), Gradle 8.8, minSdk 21, targetSdk 34
- **Data**: Room 2.6, Retrofit 2, Gson, OkHttp
- **Media**: Media3 ExoPlayer (HLS, DASH, RTMP), Picasso
- **Auth/Payments**: Firebase, Stripe, PayPal, RazorPay
- **Tests**: JUnit 4, AndroidX Test, Espresso
