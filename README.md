# Wither Storm Mod — NeoForge 1.20.1 port

**Current branch:** `neoforge-1.20.1-port`  
**Target:** Minecraft 1.20.1 · NeoForge 47.1.106 · Java 17

## Port progress

`[██████░░░░░░░░░░░░]` **32%**

This is an approximate estimate of implementation coverage, not a build-success percentage. The port has not yet passed a verified clean Gradle build or in-game smoke test.

### Implemented systems
- [x] NeoForge project setup, mod entrypoint and core registries
- [x] Broad tainted block families, blockstates, models, loot tables, tags and supported recipes
- [x] Tainted dust's separate decorative wire state, directional connections and particles
- [x] Withered Phlegm inventory, item/XP attraction, stored XP, redstone behavior, comparator output, menu, screen and rendered inventory contents
- [x] Bowels dimension data baseline and client dimension effects
- [x] Withered Beacon (`super_beacon`): 16-slot persistent inventory, item interaction, tier detection, effect selection, area effects, menu, screen and beam
- [x] Support Beacon (`super_support_beacon`): colored 3×3 support-base detection, nearby main-beacon linking, directional effect distribution and synchronized colored beam renderer
- [x] Resource JSON/model/tag/recipe validation task

### Remaining work
- [ ] Exact Withered Beacon beam geometry/UI parity and remaining recipe/crafting effects
- [ ] Full Bowels world generation, presentation, entry/exit travel and safe structures/features
- [ ] Remaining non-combat entities, effects, attributes, spawn rules and utility systems
- [ ] Remaining block/entity parity audits and client renderers
- [ ] Clean Java 17 build, client/server launch and in-game regression testing

## Detailed status

See [port/README.md](port/README.md) for the full implementation checklist, known gaps and verification commands.

The decompiled reference snapshot is retained on the private `claude-addon` branch. It is not duplicated into this NeoForge port branch.

## Scope

This branch tracks the non-combat systems and content of the port. Combat/weapon/projectile/bite/grab/boss-startup systems are outside this implementation scope.
