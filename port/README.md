# Wither Storm — NeoForge 1.20.1 port

Private port workspace targeting Minecraft 1.20.1, NeoForge 47.1.106 and Java 17.

## Port status

**Estimated implementation progress: 48%**  
`[█████████░░░░░░░░░]` 48% — approximate source-port coverage, not a build or runtime pass.

No successful clean build, dedicated-server launch or in-game smoke test has yet been verified.

| Workstream | Status |
|---|---|
| Project setup, mod entrypoint and core registries | Implemented foundation |
| Tainted block families, block entities and recipes | In progress |
| Non-combat entities, effects and utility systems | Partial / remaining |
| Bowels dimension and world generation | Dimension baseline and explicit entry/return commands; world generation still missing |
| Withered Beacon and Support Beacon | Main beacon inventory/effects/recipes; support beacon color effects, selection menu, linked working-area control and enforced selection cooldown; exact parity in progress |
| Client models, renderers, screens and particles | Partial |
| Build, dedicated-server and in-game verification | Not verified |

## Implemented
- Mod entrypoint, registries and creative tab.
- Tainted terrain, sandstone, stone and wood families, plus supported building variants.
- Tainted glass, panes, torches, signs, hanging signs, buttons, doors, fences and pressure plates.
- Organic/decorative blocks, multiface waterlogged tainted flesh veins, oriented bone/skull/zombie statues, non-growing mushroom, potted mushroom and pumpkin family.
- Shear-carving for tainted pumpkins and axe-stripping for tainted logs/wood.
- Withered Bone and Withered Flesh material items and their assets.
- Tainted dust uses a separate non-powered wire state, directional connection shapes and custom particle color.
- Current block models, loot tables, tags, recipe advancements and supported vanilla crafting/stonecutting recipes.
- Withered Phlegm 25-slot inventory, persistence, item attraction/suction, redstone disable, live comparator updates, menu synchronization, periodic opener-state reconciliation, custom naming and inventory rendering.
- Phlegm redstone state initializes immediately when placed next to an already-powered source; removing the inventory block also notifies comparator neighbors.
- Gradle resource validator for JSON syntax, in-mod blockstate/model references, recipe inputs, item/block tags and recipe-advancement unlock/reward references.
- Restored mining-tool, flower-pot, impermeable-glass, slab/stair/wall, plank/sand, wooden-fence/pressure-plate, item-log and Forge material tags for implemented blocks.
- Matched tainted vein skylight propagation and water-bucket replacement behavior.
- Matched tainted mushroom soil support to NeoForge plant-sustain rules and vanilla mushroom light requirements.
- Added the Bowels dimension type, flat dimension baseline, 1.20.1 biome codec fields and client-side Nether-style dimension effects. The client reloads optional `data/witherstormmod/config/colors.json` resource-pack data and applies its `bowels_fog` RGB value, falling back to Nether fog when absent.
- Added explicit `/bowels enter` and `/bowels return` commands. Entry stores the player's exact source dimension, position and rotation in persistent player data; return restores that saved location and clears it only when the destination dimension is available.
- Restored tainted-block, tainted-log, decorative-statue, cure ingredient/base, sickened-bee conversion and junk-item tag families used by implemented content.
- Added the Withered Beacon block and block entity: 16-slot persistent storage, insertion/removal interaction, live comparator updates, tier scanning, the complete eight-effect primary whitelist, nullable primary-effect selection, 200-tick selection cooldown, slotless effect-selection menu and server-side area effect application.
- Added support-beacon color-base detection, reciprocal main/support connection tracking keyed by support color, and directional effect distribution. Main beacons now rebuild their five-block support-link map every tick, and support beacons recheck their colored base and reciprocal main-beacon connection every tick. The support sector follows the reference's unbounded angular coverage rather than incorrectly truncating it at 128 blocks.
- Added the Support Beacon's own menu and screen, four-color effect whitelist, candidate/select/clear effect workflow, persistent selection, linked tier display, and main-beacon working-area toggle. Corrected the color enum order and exact beam RGB values to match the four support-base colors.
- Restored main Beacon interaction semantics (normal empty-hand click removes one stored item; sneak-click opens the slotless effect-selection UI), its custom interact statistic, custom item-name transfer on placement, and persistent custom names for both Beacon types.
- Restored the Support Beacon's stepped pedestal collision shape and custom-name transfer.
- Added a dedicated Beacon item-recipe matcher/serializer and activated-Beacon crafting for tainted dust, withered bone, withered flesh and tainted torches; recipe matching now runs on the original per-tick cadence.
- Added Withered Beacon and Support Beacon client renderers. Support Beacon renders an activation-interpolated colored directional connection beam to its linked main Beacon. Main/support effect-sector angles and main-beacon vertical effect coverage now match the reference coordinate math. Main Beacon tracks the source activation interpolation and accelerating beam-height progression, with a three-axis crystal, fixed 16-slot orbit positions, and colour-coded dashed Support Beacon sector boundaries.

## Remaining implementation
- [x] Match the Withered Beacon's activation interpolation, accelerating beam-height progression, three-axis crystal rotation/scale, fixed per-slot orbit spacing and colour-coded Support Beacon sector-boundary dashes; synchronize the connected-support map to clients.
- [ ] Finish exact Withered Beacon crystal texture/geometry and remaining GUI texture/layout parity; original texture assets are not copied into the private port.
- [x] Enforce Support Beacon effect-selection cooldown on the server and disable selection while it is active; support effect list now uses candidate/select/clear actions.
- [x] Reconcile main/support beacon links reciprocally every tick: main beacons track one support beacon per color within the five-block scan range, and support beacons require the main beacon to register their position.
- [x] Add Support Beacon activation interpolation, active-state persistence, and accelerating beam-height progression on both logical sides. Resummon-threshold synchronization remains unimplemented.
- [x] Persist Beacon lock codes and enforce vanilla lock checks before inventory interaction or menu access.
- [x] Replace the incorrect 16-slot main Beacon GUI with a two-pane, slotless effect-selection flow; restore all eight valid primary effects, candidate selection, select/clear actions and the 200-tick selection cooldown.
- [x] Restore the main Beacon interaction statistic and register it during mod initialization.
- [x] Match main Beacon one-item-per-slot insertion and sequential hopper insertion, vanilla item-pickup insertion sound, and the original interact statistic awarded when its menu opens.
- [x] Keep Phlegm and main Beacon comparator output synchronized immediately when inventory contents change; XP-only updates do not cause unnecessary comparator notifications.
- [x] Match the reference Phlegm's single-value XP menu synchronization and random-tick opener reconciliation; remove the unreferenced XP-orb suction behavior.
- [x] Restore the Phlegm collector's exact unit-block inner bounds, 8-block inflated scan area and center vector; fix the menu's convenience constructor to allocate the required single ContainerData value.
- [ ] Verify the source-defined XP storage/drop lifecycle and compare the complete GUI in-game.
- [ ] Complete tainted dust connection/particle parity and validate custom block behavior in-game.
- [ ] Add carved-pumpkin sickened golem behavior after the supported entity foundation exists.
- [ ] Implement remaining non-combat entities, attributes, spawn rules, effects and utility systems.
- [ ] Finish Bowels terrain and biome presentation, ambient systems, safe world generation and structure placement.
- [x] Add persistent player return-location storage and explicit Bowels entry/exit commands.
- [ ] Add remaining non-combat block entities, recipe serializers, packets and client renderers.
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

The port work tracked here covers non-combat mod systems and content. Combat/weapon/projectile/bite/grab/boss-startup systems are not part of this implementation scope.
