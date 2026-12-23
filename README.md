# Wither Storm Mod — NeoForge 1.20.1 port

**Current branch:** `neoforge-1.20.1-port`  
**Target:** Minecraft 1.20.1 · NeoForge 47.1.106 · Java 17

## Port progress

`[███████░░░░░░░░░░░]` **37%**

Approximate implementation coverage, not a build-success percentage. A clean Gradle build and in-game smoke test have not yet been verified.

### Implemented systems
- [x] NeoForge project setup, mod entrypoint and core registries
- [x] Broad tainted block families, blockstates, models, loot tables, tags and supported recipes
- [x] Tainted dust's separate decorative wire state, directional connections and particles
- [x] Withered Phlegm inventory, independent item/XP attraction, stored XP, redstone behavior, live comparator output, menu, screen and inventory rendering
- [x] Bowels dimension data baseline, Nether-style client effects and resource-pack-configurable fog color
- [x] Withered Beacon: 16-slot persistent inventory, tier detection, effect selection, area effects, live comparator output, menu, screen and material crafting
- [x] Support Beacon: colored base detection, nearby main-beacon linking, directional effect distribution and colored connection beam
- [x] Resource JSON/model/tag/recipe validation task

### Remaining work
- [x] Main Beacon animated crystal, orbiting inventory items and toggleable working-area radius display\n- [ ] Exact Beacon beam/crystal textures, orbit geometry and full GUI parity
- [ ] Full Bowels world generation, presentation, entry/exit travel and safe structures/features
- [ ] Remaining non-combat entities, effects, attributes, spawn rules and utility systems
- [ ] Remaining block/entity parity audits and client renderers
- [ ] Clean Java 17 build, client/server launch and in-game regression testing

See [port/README.md](port/README.md) for the detailed checklist and verification commands.

The decompiled reference snapshot remains on the private `claude-addon` branch. It is not duplicated into this port branch.

## Scope

This branch tracks non-combat systems and content. Combat/weapon/projectile/bite/grab/boss-startup systems are outside this implementation scope.
