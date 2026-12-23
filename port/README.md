# Wither Storm — NeoForge 1.20.1 port

Private port workspace targeting Minecraft 1.20.1, NeoForge 47.1.106 and Java 17. The decompiled reference snapshot is retained on the private `claude-addon` branch; this port branch contains the NeoForge 1.20.1 implementation.

## Port status

**Estimated implementation progress: 32%**  
`[██████░░░░░░░░░░░░]` 32% — approximate source-port coverage; not a build or runtime pass.

This is an incomplete port foundation, not a release-ready 1:1 implementation. No successful clean build, dedicated-server launch or in-game smoke test has yet been verified.

| Workstream | Status |
|---|---|
| Project setup, mod entrypoint and core registries | Implemented foundation |
| Tainted block families, block entities and recipes | In progress |
| Non-combat entities, effects and utility systems | Partial / remaining |
| Bowels dimension and world generation | Data baseline only |
| Withered Beacon structure, inventory and effects | Core + custom material recipes implemented; exact beam/UI parity remains |
| Client models, renderers, screens and particles | Partial |
| Build, dedicated-server and in-game verification | Not verified |

## Implemented
- Mod entrypoint, registries and creative tab.
- Tainted terrain, sandstone, stone and wood families, plus supported building variants.
- Tainted glass, panes, torches, signs, hanging signs, buttons, doors, fences and pressure plates.
- Organic/decorative blocks, multiface waterlogged tainted flesh veins, oriented bone/skull/zombie statues, non-growing mushroom, potted mushroom and pumpkin family.
- Shear-carving for tainted pumpkins and axe-stripping for tainted logs/wood.
- Withered Bone and Withered Flesh material items and their assets.
- Tainted dust uses a separate non-powered wire state, directional connection shapes and custom particle color; it does not inherit vanilla redstone signal behavior.
- Current block models, loot tables, tags, recipe advancements and supported vanilla crafting/stonecutting recipes.
- Withered Phlegm 25-slot inventory, saved contents, item attraction/suction, redstone disable, comparator output, menu synchronization, opener sounds, custom naming, stored-XP display/drop hook, particle and GUI assets. The XP label/value use the reference screen's vertical anchor.
- Added a deterministic block-entity renderer that displays stored items suspended inside the Withered Phlegm, with density-dependent scaling and stable per-position item placement.
- Added independent experience-orb attraction and collection to the Withered Phlegm. Absorbed XP is persisted, capped safely at the integer limit, exposed in the GUI using two synchronized 16-bit data words, and remains collectable even when the item inventory is full.
- Phlegm redstone state initializes immediately when placed next to an already-powered source; removing the inventory block also notifies comparator neighbors.
- English names for the current standing and wall sign/torch variants.
- Gradle resource validator for JSON syntax, in-mod blockstate/model references, recipe inputs, item/block tags and recipe-advancement unlock/reward references.
- Restored mining-tool, flower-pot, impermeable-glass, slab/stair/wall, plank/sand, wooden-fence/pressure-plate, item-log and Forge material tags for implemented blocks.
- Matched tainted vein skylight propagation to its waterlogged fluid state and restored the reference's water-bucket-specific replacement rule.
- Matched tainted mushroom soil support to NeoForge plant-sustain rules and vanilla mushroom light requirements.
- Added the Bowels dimension type, flat dimension baseline, 1.20.1 biome codec fields and client-side Nether-style dimension effects/fog registration.
- Restored tainted-block, tainted-log and decorative-statue tag families for implemented content.
- Fixed phlegm inventory clearing for fixed-size `NonNullList` storage and synchronized its custom name in block-entity update tags.
- Restored the cure ingredient/base item tags and the item-form decorative statue tag.
- Restored the vanilla-input tag used by sickened bee conversion and the generic junk-item tag used by inventory filtering.
- Added the exact lapis, diamond, iron and emerald support-base tags needed by the Withered Beacon tier checks.
- Added the Withered Beacon block and block entity: 16-slot persistent item storage, insert/remove interaction, comparator output, tier scanning, selected vanilla effect cycling and server-side area effect application. Added support-beacon color-base detection, nearby main-beacon linking and directional effect distribution.
- Added a dedicated 16-slot Beacon recipe matcher and synced recipe serializer; activated Beacons can craft tainted dust, withered bone, withered flesh and tainted torches material recipes and eject the result item.
- Added client-rendered vertical beams for the main Withered Beacon and colored support beacons, with synchronized support-beacon activation/color state. Exact beam geometry and texture parity still need in-game comparison.

## Remaining implementation
- [ ] Finish exact Withered Phlegm XP GUI/collection parity and verify XP drop behavior in-game.
- [ ] Complete exact tainted dust connections/particles and validate custom block behavior.
- [ ] Add carved-pumpkin sickened golem behavior after the supported entity foundation exists.
- [ ] Implement remaining non-combat entities, attributes, spawn rules, effects and utility systems.
- [ ] Finish Bowels dimension presentation/effects, entry/exit travel, structures, features and full reference world generation. The current dimension data is a flat hardened-flesh baseline only; custom Bowels ambient/mood audio and structure generation remain outstanding.
- [x] Add Withered Phlegm item rendering and independent XP-orb collection/storage, including two-word menu synchronization.
- [x] Add the Withered Beacon block/entity, structure-tier detection, persistent 16-slot storage, item interaction, comparator output and area-effect application.
- [x] Add support-beacon color-base detection, nearby main-beacon linking and directional effect distribution.
- [x] Add the Withered Beacon inventory menu and client screen with synchronized tier/effect data and a server-authoritative effect-cycle button.
- [x] Add the custom 16-slot Beacon recipe type/serializer and activated-Beacon material crafting (tainted dust, withered bone and withered flesh).
- [x] Add client-rendered vertical beams for the main Withered Beacon and colored support beacons, with synchronized support-beacon activation/color state. Exact beam geometry and texture parity still need in-game comparison.
- [x] Add the Withered Phlegm block-entity item renderer, including stable item placement and fill-density scaling.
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

Run `./gradlew validateModResources` (or `.\\gradlew.bat validateModResources`) to run the resource-only validation task. A successful build and client/server launch have **not** yet been verified.

## Scope note

The port work tracked here covers the non-combat mod systems and content. Combat/weapon/projectile/bite/grab/boss-startup systems are not part of this implementation.
