# Port status (update this in every change)

Legend: [x] ported and tested in-game by the owner, [~] ported but untested or simplified, [ ] not started.
Version in `gradle.properties` is the source of truth. Last updated for 0.0.10 (core fixes; not yet built or tested in-game).

## Content
- [x] Project, CrackersLib jar, assets, sounds registry
- [x] 48 blocks and block items, creative tab, recipes, loot, tags (data converted by `tools/convert_data.py`)
- [x] Items: Withered Bone, Flesh, Spider Eye, Golden Apple Stew, Withered Nether Star, Command Block Book (no custom behaviour yet)
- [~] Sickened mobs: zombie, skeleton, spider, creeper, cow, pig, chicken. Simplified AI; attack damage of the animals is a guess; no jockeys; no natural spawning
- [~] Infection and cure via events (`SickenedEvents`). The original gradual sickness tracker (about 500 lines) is not ported, and players are not infected
- [~] Super TNT (0.0.7): block, primed entity (tick reimplemented because `PrimedTnt.explode` is private), item, recipe, loot, damage type; the original used a mixin and its owner tracking is dropped. All 10 damage types are copied by `tools/convert_data.py` and `WitherStormModDamageTypes` is ported; the storm now uses its own damage sources
- [ ] 28 blocks still missing (Formidibomb, beacons, signs, tainted dust/wire, etc.), and ~70 recipe/data files waiting on them
- [ ] Withered Symbiont, remaining mobs, tools/armour, potions/effects, particles, advancements, config, networking, command, mixins

## Wither Storm (`WitherStormEntity`, extends vanilla `WitherBoss` for now)
- [~] Phases 0-7, consumption thresholds, growth and size per phase. Core fixes in 0.0.8: preserve consumption overflow across evolution, trigger at the exact threshold, and scale maximum health from 400 (phases 0-3) to 1024 (phases 4-7). The current health value is preserved when the maximum increases at phase 4 (and clamped if a phase change lowers the maximum).
- [~] Real models and textures for every phase (phase 4-7 meshes come from recorded data files). Sub-phase switching uses the original thresholds. Never seen in-game yet for phases 4+. Storm and cluster renderers now use expanded, finite frustum bounds instead of unconditional rendering; visual edge cases still need testing.
- [~] Absorbs items, mobs and block clusters; candidate selection uses sphere checks and a compact search AABB around the Storm's body centre to reduce broad-phase query volume. The phase-3 radius is capped to avoid dropping at phase 4. Cluster extraction now applies `wither_storm_block_blacklist` and `wither_storm_small_cluster_blacklist` (small clusters are radius <= 2); restoration applies `block_clusters_cannot_place`. Cluster entities save their origin and restore extracted blocks on expiry or external removal; origin chunks must be loaded before removal can complete. Occupied positions produce block drops rather than overwriting later world changes. Waterlogged solid blocks are included; standalone liquid blocks remain excluded. Restoration and tag handling are not yet tested in-game. Cluster pulling remains simplified (spinning blocks, no shake or fade).
- [~] Tractor beams (0.0.5): beam logic in `WitherStormEntity` (`tractorBeams`, `getHeadPos`, `insideBeam`) and beam drawing in `WitherStormRenderer.renderBeams` (1.21 vertex API). Three distinct head target IDs are now synchronized to clients. Heads select eligible targets (players first, then mobs) within a spherical range; beam length is 160 blocks or until a block; pulled mobs are eaten at the mouth, players take 30 damage. Original beam config, fade colours, injury of heads and distraction (TNT, formidibomb) are not ported. Head positions are computed from model offsets and are untested in-game
- [~] Movement (0.0.6/0.0.9): `StormChaseGoal` handles movement without registering vanilla Wither goals or target selection. The Storm overrides `customServerAiStep` to stop vanilla Wither skull attacks and the associated server-side block-destruction loop, while maintaining its own health-progress boss bar. Inherited Wither flight movement/`aiStep` remains. Sounds: roar, evolve, hurt, death, bite, beam activation, and three distance-faded loops (`client/StormLoopSound`). The original `common/entity/ai/**` behaviour system is not ported; movement speeds remain guesses.
- [ ] Tentacle entities and grabbing, the original AI/behaviour system, segments and splitting, severed heads
- [ ] Torn/dying states and `WitherStormTornEvolvedDevourerModel` (deleted; needs a death sequence), low-res/distant renderer, phase texture sets from the original JSON config
- [ ] Command block part, Withered Symbiont, boss music (`BossThemeEntity`), chunk loading, revival, config options
- Original behaviour to read next: `WitherStormEntity` (about 3,600 lines in the reference source), `TentacleEntity`, `WitherStormSegmentEntity`, `WitherStormHead`, `CommandBlockEntity`.

## Next steps (suggested order)
1. Build 0.0.10 with JDK 21 and test: phase 3 -> 4 changes max health to 1,024 without changing current health; consumption overflow is retained; evolution triggers at the exact threshold. Confirm vanilla Wither attacks/block destruction no longer occur and the custom boss bar tracks health.
2. Test cluster extraction tags (global blacklist and small-cluster blacklist), restoration after 2,400 ticks and removal by commands, a player-placed block occupying an original position, an unloaded origin chunk, the cannot-place restoration tag, and waterlogged solid blocks. Confirm the cluster is consumed without restoration when it reaches the Storm.
3. Owner tests phases 4-7 and beam/head positions visually; fix model offsets/scale if they look wrong (render scale lives in `WitherStormRenderer`).
4. Compare the remaining cluster tags (`wither_storm_nature_cluster_whitelist`, `less_favorable_blocks`, `tractor_beam_distraction_blocks`) against the original selection/AI code before implementing them. Then port the original tentacle/segment/AI systems, remaining blocks/items/mobs and infection tracker.
