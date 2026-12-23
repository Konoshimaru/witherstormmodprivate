# Wither Storm Mod — NeoForge 1.20.1 port

**Current branch:** `neoforge-1.20.1-port`  
**Target:** Minecraft 1.20.1 · NeoForge 47.1.106 · Java 17

## Port progress

`[█████████░░░░░░░░░]` **48%**

Approximate implementation coverage, not a build-success percentage. A clean Gradle build and in-game smoke test have not yet been verified.

### Implemented systems
- [x] NeoForge project setup, mod entrypoint and core registries
- [x] Broad tainted block families, blockstates, models, loot tables, tags and supported recipes
- [x] Tainted dust's separate decorative wire state, directional connections and particles
- [x] Withered Phlegm inventory attraction, stored-XP persistence/display/drop hook, redstone behavior, live comparator output, menu, screen and inventory rendering
- [x] Bowels dimension data baseline, Nether-style client effects, configurable fog and explicit entry/return commands with persistent return locations
- [x] Withered Beacon: 16-slot persistent inventory, tier detection, effect selection, area effects, live comparator output, menu, screen and material crafting
- [x] Support Beacon: colored base detection, reciprocal colour-keyed main/support linking, directional effect distribution and colored connection beam; main Beacon now renders per-colour sector boundaries and fixed 16-slot orbit spacing
- [x] Beacon lock-code persistence and access checks; main Beacon one-item-per-slot insertion and sequential hopper slot behavior
- [x] Slotless two-pane main Beacon effect-selection UI, full eight-effect whitelist, candidate/select/clear flow and 200-tick cooldown
- [x] Support Beacon now uses the same candidate/select/clear interaction pattern for its color-specific effect list
- [x] Restored per-tick main/support beacon link validation and main Beacon item-recipe checks
- [x] Resource JSON/model/tag/recipe validation task

### Remaining work
- [ ] Exact Beacon textures, geometry, resummon-threshold behavior and GUI texture/layout parity
- [ ] Full Bowels terrain/biome generation, ambience and safe structures/features
- [ ] Remaining non-combat entities, effects, attributes, spawn rules and utility systems
- [ ] Remaining block/entity parity audits and client renderers
- [ ] Clean Java 17 build, client/server launch and in-game regression testing

See [port/README.md](port/README.md) for the detailed checklist and verification commands.

The decompiled reference snapshot remains on the private `claude-addon` branch. It is not duplicated into this port branch.

## Scope

This branch tracks non-combat systems and content. Combat/weapon/projectile/bite/grab/boss-startup systems are outside this implementation scope.
