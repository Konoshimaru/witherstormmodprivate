# Wither Storm — NeoForge 1.20.1 port

Private port workspace targeting Minecraft 1.20.1, NeoForge 47.1.106 and Java 17. The decompiled reference remains in the separate private `reference/` directory.

## Port progress

This is a phase tracker, not a claim that the mod is release-ready. The percentage is a rough planning estimate, not a count of individual features.

**Overall port estimate:** `22%` — `[██░░░░░░░░]` foundation stage; substantial systems and all runtime verification remain.

| Workstream | Status |
|---|---:|
| Project setup, mod entrypoint and core registries | Complete |
| Current tainted block families, block entities and recipes | In progress |
| Non-combat entities, effects and utility systems | Not started / partial |
| Bowels dimension and world generation | Not started |
| Withered Beacon and its menu/recipe system | Not started |
| Client models, renderers, screens and particles | Partial |
| Build, dedicated-server and in-game verification | Not verified |

**Overall:** early port stage. The current implementation is a foundation, not a complete 1:1 port.

## Checklist

### Implemented in the current port
- [x] Mod entrypoint, registries and creative tab.
- [x] Tainted terrain, sandstone, stone and wood families, plus supported building variants.
- [x] Tainted glass, panes, torches, signs, hanging signs, buttons, doors, fences and pressure plates.
- [x] Organic/decorative blocks, multiface waterlogged tainted flesh veins, oriented bone/skull/zombie statues, non-growing mushroom, potted mushroom and pumpkin family.
- [x] Shear-carving for tainted pumpkins and axe-stripping for tainted logs/wood.
- [x] Withered Bone and Withered Flesh material items and their assets.
- [x] Tainted dust redstone wire/block tint and custom particle color.
- [x] Current block models, loot tables, tags, recipe advancements and supported vanilla crafting/stonecutting recipes.
- [x] Withered Phlegm 25-slot inventory, saved contents, item attraction/suction, redstone disable, comparator output, menu synchronization, opener sounds, custom naming, stored-XP display/drop hook, particle and GUI assets.
- [x] Phlegm redstone state initializes immediately when placed next to an already-powered source.
- [x] English names for the current standing and wall sign/torch variants.
- [x] Gradle resource validator for JSON syntax and in-mod blockstate/model references.
- [x] Restored mining-tool, flower-pot, impermeable-glass, slab/stair/wall, plank/sand, wooden-fence/pressure-plate, item-log and Forge material tags for implemented blocks.
- [x] Matched tainted vein skylight propagation to its waterlogged fluid state.
- [x] Matched tainted mushroom soil support to NeoForge plant-sustain rules and vanilla mushroom light requirements.
- [x] Added the Bowels dimension type, flat dimension baseline and biome data using the 1.20.1 biome schema.
- [x] Restored the tainted-block, tainted-log and decorative-statue tag families for implemented content.
- [x] Fixed phlegm inventory clearing for fixed-size `NonNullList` storage and synchronized its custom name in block-entity update tags.

### Remaining implementation
- [ ] Finish Withered Phlegm XP accumulation/production and compare its full GUI behavior.
- [ ] Complete exact tainted dust connections/particles and validate custom block behavior.
- [ ] Add the carved-pumpkin sickened golem behavior after the supported entity foundation exists.
- [ ] Implement remaining non-combat entities, attributes, spawn rules, effects and utility systems.
- [ ] Finish Bowels dimension presentation/effects, entry/exit travel, structures, features and full reference world generation. The current dimension data is a flat hardened-flesh baseline only.
- [ ] Implement the Withered Beacon block/entity, menu, screen, recipes and supporting serializers.
- [ ] Add remaining non-combat block entities, recipe serializers, packets and client renderers/screens.
- [ ] Compare every registered block's properties, states, drops, sounds, models and recipes against the reference.
- [ ] Run a clean Java 17 build, dedicated-server launch and in-game smoke test; resolve all errors.

## Verification

Run from this directory with Java 17:

```powershell
.\gradlew.bat clean build
.\gradlew.bat runClient
.\gradlew.bat runServer
```

Run `./gradlew validateModResources` (or `.\\gradlew.bat validateModResources`) to run the new resource-only validation task. A successful build and client/server launch have **not** yet been verified. Do not treat this workspace as a tested release.

## Scope note

The port work tracked here covers the non-combat mod systems and content. Combat/weapon/projectile/bite/grab/boss-startup systems are not part of this implementation.
