# Port status (update this in every change)

Legend: [x] ported and tested in-game by the owner, [~] ported but untested or simplified, [ ] not started.
Version in `gradle.properties` is the source of truth. Last updated for 0.0.7.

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
- [~] Phases 0-7, consumption thresholds, growth, size per phase, head tracking, jaws
- [~] Real models and textures for every phase (phase 4-7 meshes come from recorded data files). Sub-phase switching uses the original thresholds. Never seen in-game yet for phases 4+
- [~] Absorbs items, mobs and block clusters; cluster pulling is simplified (spinning blocks, no shake or fade)
- [~] Tractor beams (0.0.5): beam logic in `WitherStormEntity` (`tractorBeams`, `getHeadPos`, `insideBeam`) and beam drawing in `WitherStormRenderer.renderBeams` (1.21 vertex API). Simplified: heads pick targets (players first, then mobs); beam length 160 blocks or until a block; pulled mobs are eaten at the mouth, players take 30 damage. Original beam config, fade colours, injury of heads and distraction (TNT, formidibomb) are not ported. Head positions are computed from the model offsets and are untested in-game
- [~] Movement (0.0.6): `StormChaseGoal` drifts towards the main target at a stand-off distance on top of the vanilla Wither goals (the vanilla skull attack is still there). Sounds: roar, evolve, hurt, death, bite, beam activation, and three distance-faded loops (`client/StormLoopSound`). The original uses a behaviour system (`common/entity/ai/**`) that is not ported; speeds are guesses
- [ ] Tentacle entities and grabbing, the original AI/behaviour system, segments and splitting, severed heads
- [ ] Torn/dying states and `WitherStormTornEvolvedDevourerModel` (deleted; needs a death sequence), low-res/distant renderer, phase texture sets from the original JSON config
- [ ] Command block part, Withered Symbiont, boss music (`BossThemeEntity`), chunk loading, revival, config options
- Original behaviour to read next: `WitherStormEntity` (about 3,600 lines in the reference source), `TentacleEntity`, `WitherStormSegmentEntity`, `WitherStormHead`, `CommandBlockEntity`.

## Next steps (suggested order)
1. Owner tests 0.0.4/0.0.5 phases 4-7 and the beams visually; fix model offsets/scale if they look wrong (render scale lives in `WitherStormRenderer`).
2. Tentacle entities, then flight/AI, then tractor beams (rewrite with the 1.21 buffer API).
3. Remaining blocks/items/mobs, then infection tracker, then the long tail.
