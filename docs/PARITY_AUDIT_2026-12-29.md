# Wither Storm port parity audit — 2026-12-30

## Audit baseline and confidence

- Repository branch: `claude-v4`
- Port version: `0.0.186` (from `gradle.properties`)
- Audited source baseline: `0a005263c91d61128b3af33c99b95402d3c9612f` (version remains `0.0.186`).
- Reference: bundled `witherstormmod-1.20.1-4.2.1-all_decompiled_sources`
- Method: static source comparison of the current NeoForge port against the bundled reference, with focused inspection of the Storm, segments, Symbiont, spells, Command Block/Bowels, cluster, Beacon, Amulet, sickness and related content systems.

This is a source-level audit, not a claim that every class and every code path has been exhaustively proven equivalent. Decompiled reference code can also omit lambda bodies or obscure names. Findings below distinguish confirmed source differences from areas that need in-game timing, visual or multiplayer verification. The original audit baseline is retained below; follow-up source changes are recorded separately and do not imply in-game verification.

This document supersedes conflicting older parity summaries in `docs/STATUS.md`. The older entries are retained as development history; they should not be treated as the current list of missing features.

## Executive summary

The port is not yet 1:1. The most significant remaining differences are:

1. The Symbiont Pulse spell's source implementation has now been brought substantially closer to the reference: it uses the original 1,024-position scan, per-block physics-enabled clusters, exclusion rules and player-motion payload. In-game verification is still outstanding.
2. The severed-head encounter AI now has the reference firework-based distraction state/timeout and a filtered prey selector. The remaining targeting differences are in the exact distraction refresh/look timing and the original goal's LOS/reacquisition edge cases. Its client-side tractor-beam particles also use the reference's five randomized samples on its single head, behind the original client config toggle.
3. The Storm's custom movement and ranged-attack scheduling remain approximations of the original AI.
4. The Formidibomb crater/damage implementation is custom code rather than the original Minecraft explosion pipeline and does not reproduce all of its event, resistance and protection behavior.
5. The cluster source and renderer systems still differ in selection, exact phase-specific sizing and filters. Generic block-entity capture, persistence, synchronization and animated rendering have now been implemented in the port source. The renderer also uses a virtual block view for carried-state neighbour lookups and tint, obtains animated-block lighting from that view, and caches ordinary block render-layer groups against the current cluster block payload. The virtual-view and lighting changes passed CI, and the render-layer cache and chunk-layer enumeration changes also passed CI (runs `52643295906` and `52643321478`). In-game behavior remains to be verified.
6. Tentacle management and segment movement/death timing still have specific differences from the original managers.

A number of systems that older status notes described as wholly missing are now present. In particular, the global target manager has targeting modes, stationary/runaway tracking, distractions and random strolling; the Amulet's carrier-player override and link advancement exist; the Symbiont has a staged boss-fight and all 11 spell IDs; the Command Block has a staged Bowels fight; and Wither Storm resummoning is implemented. These are substantial ports, but their existence does not establish exact parity.

## Follow-up status — 2026-12-31

The following source changes were made after the original audit baseline:

- The block-cluster renderer now builds ordinary block meshes asynchronously, uploads GPU buffers on the render thread, snapshots the carried block-state map, and cancels superseded builds. A follow-up change snapshots biome tint and directional shade for worker builds. Shader-lighting builds remain synchronous so they can use the live light engine on the render thread. A final audit for third-party block models that directly query the light engine, plus runtime lifecycle/performance tests, remains outstanding.
- The segment's free-fall timer initialization and parent-FALLING steering window were corrected in source. The remaining custom-movement gate and segment recovery behavior still need side-by-side validation.
- The Withered Symbiont renderer already registers its eyes, tear, held-item and humanoid-armor layers. The Pull spell loop supplier is also present, and the client music controller selects normal/intense themes. The remaining audio work is runtime comparison of theme switching, fade/restart behavior and sound cleanup; this is not evidence that spell mechanics are equivalent.
- The Pulse cluster implementation and player-motion synchronization were already corrected in the branch before this follow-up. Its in-game behavior remains unverified.

The renderer snapshot changes are in commits `c11b112e0710fdcdb7809f373e5900fc8581031d` and `d6b65053a2e8aeff2ac85d0c6b30558292b31f89`. Their GitHub Actions builds were still running when this note was written. Do not mark them build-verified until the corresponding workflow reports success.

## 1. Wither Storm AI, targeting and movement

### Implemented substantially

The current `WitherStormUltimateTargetManager` includes target selection modes, randomized targeting, stationary and runaway tracking, hidden-player handling, random strolling, structure distractions, Amulet-carrier targeting and persistence of its state. Older notes that say the target modes, Amulet override, or stationary/runaway system are completely unported are stale.

The current Storm also has independent head targets, target filtering, beam-specific suction, phase logic and custom flight code.

### Confirmed remaining differences

- **Flight parity:** the port's `applyStormFlightMovement()` is a reimplementation with local height sampling and phase-dependent acceleration. It is not the original movement/controller implementation. Exact altitude selection, movement state gates and transitions still need comparison and game verification.
- **Ranged attacks:** the per-head source scheduler has now been restored for short initial checks, idle checks, separate phase 0–3 and phase 4+ target-shot cooldowns, idle skull shots after 16 update intervals, per-head roaring, injured-head roar voice and configurable 20–50 second default roar intervals. Flaming skull speed and head-positioned firing sounds also use the original config/defaults. In-game verification is still required for shot direction, timing and sound placement.
- **Delayed hole presentation:** the original `tillShowHole` countdown is already present in the port. It begins at phase 7 when a player carries a Command Block tool, uses the configured minute delay plus the original randomized 0–4,799 tick offset, persists with target-manager state and sets the synced hole flag when it reaches zero. The exact visual/entry timing still needs an in-game check.
- **Distraction eligibility:** corrected in the current branch. The port now suppresses the finished-chasing distraction decision while the Bowels Command Block is below maximum health, and performs that check before the random chance draws to preserve the reference's random sequence.
- **Public target event:** `WitherStormFindUltimateTargetEvent` is implemented and dispatched by `WitherStormUltimateTargetManager` after candidate selection, matching the original event's location in the selection flow. The `WitherStormConsumeEvent` is also implemented and posted by `consumeEntity()` for item, mob, generic entity and cluster consumption. These are not missing APIs; remaining parity work is in the other phase/evolve/speed/extension events and the broader public cluster-source abstraction.

The target manager should therefore be described as substantially ported, not missing, but still incomplete.

## 2. Segments

The port does more than simple parent-following. `WitherStormSegmentEntity` currently has parent-state copying, desired-position following, random strolling, movement-speed selection, Command Block-damage debris timing, family target checks, a 360-tick death sequence and segment attributes.

The remaining differences include:

- **Corrected in the current port:** `followParent()` now explicitly allows segment steering during the parent's `FALLING` state through tick 200, then stops that parent-follow steering. Its `tillFreeFall` timer is initialized with the same `Math.max(220, random.nextInt(260))` selection as the reference. The remaining movement detail to compare is the original `shouldDoCustomMovement()` gate: it also checks the segment's own death-time/free-fall timer and active drop interval, whereas the port currently combines `dropTime`, `isDeadOrDying()` and the parent FALLING window in `followParent()`.
- The segment creation/recovery system is more consolidated than the original `SegmentsManager`. The port scans loaded candidates by parent/slot, keeps the candidate with the longest `TimeWithParent`, waits through a 600-tick missing-entity grace period, and requests a ticking chunk before creating a replacement. The original manager has explicit add/re-add paths that revive an unloaded segment, regather capabilities and reposition it. The port does not yet reproduce that explicit revive/re-add path; partial loss, chunk unload/reload and multiplayer recovery still need targeted tests. The root now discards its segments at the start of death, matching the original manager's death callback rather than waiting for the root's delayed removal.
- Exact segment spawn timing, positions, custom movement and debris cadence still need a side-by-side in-game check.

## 3. Bowels, severed heads and tentacles

### Severed heads

The current `WitherStormHeadEntity` can awaken, target, bite, be damaged and become silenced, but it does not reproduce the original head AI and distraction flow:

- The port now registers look-at-distraction and look-at-target goals, plus a server-side nearest-firework distraction goal. It stores `distractedPos` and `distractedTime` and persists them. The prey selector now mirrors the original blacklist and entity-type exclusions while allowing the hurt head to retain a target for its skull shots.
- The distraction goal has been restored in source, but its exact original refresh and look-controller timing still need side-by-side validation.
- The original emits five randomized tractor-beam particle samples per client tick while the configurable particle option is enabled and the beam is active. The port's previous generic path mistakenly treated the severed head as three head indices. The port now emits five reference-style candidate points for head 0, including the 0–200 block forward sampling range, distance-scaled Gaussian jitter, beam-intersection test, inward velocity and `tractorBeamParticles` client toggle.

**Correction to earlier audit wording:** `getHeadPos()` returning the bounding-box center is identical to the reference. The original also returns zero from `getBrokenJawAnimation()` and `getTentacleAnimation()`, and its beam-active method is the base injured-head gate combined with not playing dead. The current implementations of those methods are not missing functionality and should not be listed as parity gaps.

### Tentacles

The current `BowelsBossFight.maintainTentacles()` now handles each of the six saved slots independently: it retains a live tentacle at that slot and recreates only a missing/dead one. It also reapplies the configured offset, random animation offset and initial `canStrangle(false)` state. The earlier audit statement that it returned whenever any UUID existed, and that it omitted those three setup details, is stale.

One confirmed initialization difference remained: the original manager calls `setInvulnerable(true)` on newly created tentacles, while the port did not. The port now applies that flag. The +5 modifier is on `Attributes.ATTACK_KNOCKBACK` in the reference (not knockback resistance), and the port already applies it to the matching attribute.

The original manager exposes separate create/add/re-add/find/kill operations and keeps saved UUIDs in manager slots. The port uses its own per-slot UUID lookup/recreation path rather than those same manager methods. Chunk unload/reload, partial entity loss and multiplayer recovery still require in-game validation. Newly created roots now also remove the temporary podium during actual removal, while chunk unload continues to preserve it and the saved tracker.

The staged Bowels fight is now present, including waves, vulnerability windows, protection, head activation and a separate death sequence. It still needs exact stage timing/effect comparison and full entry, exit, restart and multiplayer testing against the original instance manager and teleporter.

## 4. Withered Symbiont and spells

The Symbiont has a staged boss fight, spell selection/casting lifecycle, summon behavior and all 11 original spell IDs. The most important outstanding spell mismatches are:

### Pulse

The Pulse source implementation was updated on 2026-12-30 to reproduce the original server-side path substantially more closely:

- scans the same 33 × 17 × 33 coordinate volume in deterministic x/y/z order and selects the first 1,024 eligible blocks;
- removes the port-only exposed-block, block-entity and destroy-speed filters;
- creates one radius-1 `BlockClusterEntity` per selected position using the original block predicate;
- restores the original cluster age (100), crumble flag, rotation-delta range, gravity/physics settings and randomized launch-vector formula;
- sends the original-style player-specific motion payload when a selected nearby target is a server player.

The block predicate now excludes the two original vanilla tags, the three Storm tags and all five original support-base tags.

**Remaining verification:** compare actual block-selection results, cluster launch/lifetime behavior, the 1,024-entity case and player motion in a live NeoForge 1.21.1 world. Source-level parity is substantially improved, but this spell should not be called fully verified until those tests are run.

### Wither Skulls

The current `WitherSkullsSpell` offsets match the reference; the prior audit statement claiming they were reversed was incorrect.

### Fireball spell

The original makes its orbiting projectiles non-physical while they circle the Symbiont and explicitly synchronizes their motion before release. The port now sets the orbiting projectiles to no-physics, matching that part of the source. Its motion synchronization and release update path still differ from the original.

### Audio and client presentation

The current registry supplies the Pull spell-loop sound, and `WitheredSymbiontSpellLoop` starts/stops it from synchronized casting state. The client music controller chooses between normal and intense themes based on the entity's difficulty state and crossfades when the selected track changes. The renderer already registers the eyes, tears, held-item and humanoid armor layers. Remaining work is runtime comparison of theme-switch timing, loop restart/fade behavior, world-unload cleanup and visual layer alignment; the source-level presence of these systems does not prove exact presentation parity.

## 5. Block clusters and terrain extraction

### Cluster renderer and block entities

The original client cluster entity separates ordinary block rendering from stored block entities and invokes the relevant block-entity renderer. The port now captures full block-entity metadata during radius and podium extraction, stores it keyed by cluster-relative position, persists it (while reading the legacy `PhlegmTileData` key), synchronizes it to clients, and reconstructs registered block-entity types for the animated-render-shape pass. Ordinary terrain extraction no longer skips block-entity states. Ordinary block rendering uses a virtual `BlockAndTintGetter` and cached render-layer groups, while animated block entities use the same virtual view for lighting. The original `client.performance.blockClusterRendering` toggle and per-cluster `forceRender` override are also restored; the podium-cluster creation path now explicitly sets `PHYSICS=false`, no-gravity, `ResetGravity=false`, and `forceRender=true`, matching the original callsite; generic box population no longer applies those specialized flags. Fade updates are gated by that option, and culling uses the base entity-renderer frustum test from the reference. The virtual-view/lighting changes passed CI; the latest cache and chunk-layer enumeration changes also passed CI (runs `52643295906` and `52643321478`). All visual/state restoration behavior still needs in-game validation. The renderer's accidental continuous free-spin when no rotation delta was configured has been removed; it now uses only the original accumulated rotation and shake values. Default cluster collision behavior follows the original PHYSICS flag; gravity is separate and applies the original explicit -0.04 vertical acceleration to every cluster unless it is in water or a bubble column, including clusters with collision disabled. Normal clusters now use the reference landing/placement rules: sink and anti-stacking offsets, fire and placement-tag exclusions, block-entity restoration, and optional single-block fallback items controlled by `blockClustersDropItems` (default false). Normal airborne clusters now remain for at most 600 ticks above the minimum build height, then discard with optional single-block item drops; clusters below the minimum build height discard immediately. Phlegm payloads keep their own origin-restore lifecycle. The original `clustersRemoveItems` cleanup of unowned item entities remains missing because beam-origin provenance is not represented in the port. No in-game verification is claimed.

### Phase 4–7 Small Cluster source

The phase 4–7 Small Cluster source is substantially matched in the current `HunchClusterSources`: it uses the original cluster radius 1.0, search radius `entityConsumptionRadius * phaseRadiusMultiplier(phase)`, 1,024 placement attempts, zero shake time, and the 4/5/6/8 cluster counts on the 30/25/20/15-tick intervals. The `phaseRadiusMultiplier` values also match the reference's integer-truncated multipliers (phase 4 → 1; phases 5–7 → 2).

The source-specific filters are also present: the initial LESS_FAVORABLE_BLOCKS start is accepted only on the original 10% random case, and extracted blocks apply both the Wither Storm block blacklist and the small-cluster blacklist. No phase 4–7 radius or small-blacklist gap is confirmed by the current source comparison. Remaining verification is scan ordering, exposure and random-sequence parity in a live world.

### Phase 0–3 sources

The port consolidates Hunchback, Nature and Small sources into `HunchClusterSources`. It reproduces several source-specific counts, intervals, tags and shake-time choices, but it is not the original `BlockClusterSource` manager hierarchy. Phase 0–3 search selection, source scheduling, extraction ordering and edge cases still need detailed comparison and in-game tests. The original public extension abstraction is still absent.

### Fade

The current Block Cluster renderer does reproduce the original distance-driven RGB tint and the small 0.8–1.0 scale range. This should not be described as an alpha fade or a missing fade system. The remaining cluster differences above concern payloads, selection and rendering of block entities, plus non-uniform bounds and the original size/filter behavior.

## 6. Formidibomb

The port has fuse handling, a crater, block drops, screen-shake effects, Storm interest/acquisition and the raw-displacement knockback correction. The raw knockback vector correction is already present.

The explosion algorithm itself is not equivalent to the original:

- The original uses Minecraft's `Explosion` with an `EntityBasedExplosionDamageCalculator` when there is a source entity, and uses the explosion's normal block/entity processing.
- The port manually loops through crater positions, calculates resistance and handles drops.
- The original invokes the explosion detonation event hook; the port's manual entity loop does not reproduce that event path.
- The original applies the Protection Enchantment explosion dampener to living entities. The port uses the `EXPLOSION_KNOCKBACK_RESISTANCE` attribute for its knockback adjustment instead.

Those differences can affect block destruction, other mods' explosion hooks and entity knockback. The target acquisition and multiple-bomb cases also need live testing; no claim of exact acquisition timing is made here.

## 7. Super Beacon and Amulet

### Super Beacon

Storm resummoning, the resummoned phase config, cluster pull-up, arrival cleanup and the additive `-0.5` evolution-speed adjustment have been implemented. The current requirement calculation applies the additive adjustment to the configured evolution modifier; the old statement that the speed reduction is wholly unported is stale.

Corrected: resummon clusters no longer receive the port-only `setShakeTime(20)` delay; the original does not add this extra delay.

Beacon menu selection and support menu registration exist. The effect list now scrolls and uses the original 20-pixel row spacing and 18-pixel icons, and now restores the separate local row selection followed by Select/Unselect controls. The controls now use the original `BeaconButton` texture sheet, including hover/disabled backgrounds and the Select/Unselect/area glyph rows. Select/Unselect uses the menu-owned `Consumer<ServerPlayer>` callback; the main Beacon's additional player-capability lambda remains unverified because its body is absent from the bundled decompile. The shared activation-sound `doPowerUp(ServerPlayer)` callback is invoked for Select/Unselect; the main beacon's additional player-capability lambda is not reproduced because its body is absent from the bundled decompile. Cooldown feedback and visual timing still need in-game verification.

### Amulet

The Amulet has five tracking slots, colour switching, entity/type tracking, the carrier-player override and the `link_amulet` advancement trigger. The old note that the fully linked advancement is not earnable because the Amulet only binds one target is stale.

Remaining differences:
- Corrected: Amulet tracking now refreshes every inventory tick, and `shouldCauseBlockBreakReset()` now only resets when the item type changes, matching the reference.

The Storm's override target is the carrier/player, not the entity bound to the selected slot. The non-original bound-entity targeting experiment should not be reintroduced as original behavior.

## 8. Other systems and content

- **Withered Phlegm:** corrected to match the original item-only suction. The port no longer attracts/consumes XP orbs, and suction now stops when every inventory slot is occupied (the original does not continue merely because an occupied stack has spare capacity). Stored XP fields remain for the separate gravestone payload.
- **Wither Sickness:** the skin overlay uses vanilla translucent model rendering rather than the original tiled-UV decal renderer. Tractor-beam recoloring is also outstanding.
- **Sickened mobs:** Storm death now runs the nearby Wither Sickness tracker cure and restores nearby Sickened mobs through the port's original-type conversion helper, preserving the common, villager and supported tameable state paths. This is a source-level implementation of the original death pass; per-species equipment/drop handling and conversion events remain incomplete. Sickened Goat remains intentionally excluded by project choice. Species-specific AI/model gaps, jockey behavior and natural spawning remain incomplete.
- **Distant renderer:** presentation-only Storm snapshots and remote Beacon beams exist. The original far fog setup/restoration (`client.preference.distantFog`) and distant debris toggle (`client.performance.renderDistantDebris`) have been restored using the 1.21.1 client rendering APIs. The ten original low-resolution phase 4+ body meshes are now restored, including part rotations, texture scaling and mirrored cubes. The original `client.performance.lowResModels` global option and distant-only `client.performance.witherStormLOD` selection are also restored. The live `client.renderDebrisCloud`, `client.witherSicknessLayer`, and `client.renderEmissiveDecalForHeads` switches are present with their original enabled defaults. Head decals now select NeoForge 1.21.1's emissive-translucent render type or ordinary cutout based on the original option. The sickness skin pass uses the native entity-decal render type; exact custom tiled-UV decal blending still needs in-game comparison. The debris-ring and night-shine renderer was already present; it now honors the original preference toggles, corrected ring back-face UVs, night-time sine curve, phase gate, phase-height scaling, billboard transform and distant fade. Per-phase resource-config shine colors, jeb rainbow-name handling and the reference death-alpha lifecycle remain gaps. The low-res mesh/parser and model-registration changes passed the NeoForge 1.21.1 CI build (run `52657306684`); in-game visual parity remains unverified. Remote Storm replicas do not run AI or tractor-beam behavior, and the renderer does not itself keep the Storm's server chunk loaded at arbitrary distances.
- **Utility items and content:** Eye of the Storm tier/enchantment/health-ratio presentation, Formidi-Blade first-person glare and charging loop, Super TNT owner tracking, firework-bundle behavior, some custom anvil recipe availability, remaining story advancement conditions, block conversion outside the original splash-potion hook and Storm spawn-platform generation still need work.
- **Public API:** target-selection, consumption, phase-change, evolve, evolution-speed and flying-speed events are now present and dispatched through NeoForge at their original callsites. The original public `BlockClusterSource` extension abstraction is still not reproduced; built-in source behavior remains consolidated into package-private `HunchClusterSources`.

## 9. Recommended remaining work (non-combat scope)

1. Finish the asynchronous cluster-renderer audit: confirm no worker path reaches mutable level state, then test cancellation, world unload, entity removal, large clusters and shader/modded-model fallback.
2. Complete phase 0–3 cluster-source comparison, including scan order, exposure, extraction order, source scheduling and random-sequence parity.
3. Test segment lifecycle recovery after parent/segment unload, partial entity loss, duplicate loading and multiplayer reconnect. Keep movement/attack behavior outside this review.
4. Audit Bowels dimension entry/exit reservations, saved return positions, arena-ticket restoration and cleanup after server restart or temporary entity unload. Tentacle/grabbing behavior is outside this review.
5. Audit Beacon block-entity persistence, support-beacon links, menu synchronization, resummon state and cleanup after chunk/world reload.
6. Finish the non-combat Symbiont presentation audit: normal/intense music transitions, Pull loop lifecycle, armor/eyes/tears layer alignment and world-unload cleanup. Spell/attack mechanics are outside this review.
7. Continue Wither Sickness overlay/tint parity, Sickened creature conversion-state preservation, utility content/recipe/advancement checks, and distant-renderer visual/configuration comparisons.
8. Update this audit and README after each verified source change; distinguish CI success from in-game parity.

## Validation status

This document retains the original source-audit baseline `0a005263c91d61128b3af33c99b95402d3c9612f` and records follow-up changes above. Follow-up source corrections do not establish in-game parity. The current branch's asynchronous renderer snapshot changes require a successful CI build before being marked build-verified; all renderer, lifecycle, timing, animation, persistence and multiplayer changes still require targeted in-game comparison. Bowels arena reservation/ticket recovery, segment re-add behavior, Sickened conversion details, tracked-cluster release and distant visual parity remain unverified.


## 10. Distant Beacon beam follow-up (2026-12-31)

The remote Beacon beam renderer previously multiplied beam width by total camera distance, which caused the beam to grow even while it was within the normal render range. The reference computes the excess distance beyond the configured render distance, applies width growth only to that excess, and freezes beam animation time for beams beyond the normal range. The port now follows those rules. This is a source-level correction; visual comparison in-game is still required. Commit: `dec98745ac54b9018b54628fbb968b1a3261e5a4`.

The preceding asynchronous cluster snapshot/cancellation changes passed CI run `52881861024`. The Beacon correction is a later commit and needs its own build result before it can be marked build-verified.


## 11. Wither Sickness presentation and distant-renderer comparison (2026-12-31)

- The sickness HUD replacement retains the reference heart-row layout, regeneration offset, low-health jitter, absorption rendering, hardcore atlas row and delayed health blink. The NeoForge port uses `RenderGuiLayerEvent.Pre` and a locally scoped blend state; actual GUI-state equivalence still needs in-game checking.
- The sickness skin overlay is applied after the living model is posed and uses the reference alpha progression based on application progress and health ratio. The port additionally suppresses the overlay for invisible entities and restores the villager hat visibility after rendering; verify all renderer/model variants in-game.
- Client sickness progression runs at the client-tick end and advances synced presentation counters locally, while the server remains authoritative for applying/removing the effect. This matches the reference tick phase at source level.
- Distant-renderer comparison confirms the reference ticks detached Storm replicas locally and renders several custom Storm sub-passes. The port deliberately uses server snapshots and does not tick replica AI/behavior; it therefore does not claim animation/pose parity for behavior that requires local ticking. Remote Beacon width scaling and far-beam time freezing were corrected in `dec98745ac54b9018b54628fbb968b1a3261e5a4`.
- No additional sickness or replica code was changed in this pass because the remaining differences need runtime/model-specific validation, and local replica ticking is intentionally excluded from this non-combat scope.



## 12. Symbiont audio-loop follow-up (2026-12-31)

The reference spell-loop manager identifies an active spell loop by both entity and spell. When an entity changes spells, the prior loop begins its fade while a loop for the new spell can start immediately. The port previously keyed spell loops only by entity, unintentionally blocking the new loop until the old 20-tick fade completed. Spell-loop tracking now keys entries by the entity/spell pair, allowing the old loop to fade while the new spell loop starts. This changes presentation/audio lifecycle only; it does not alter spell selection, timing, or spell behavior. Heartbeat loops retain their separate per-entity tracking. CI is pending for commit `25a10866947e7506af12b3f644aabfc07a735b4f`; in-game audio transition and world-unload checks remain outstanding.


## 13. Segment recovery scan follow-up (2026-12-31)

The reference `SegmentsManager.findSegments` scans all currently loaded entities in the server level when reconnecting saved segment references and resolving duplicate parent/slot candidates. The port previously searched only an expanded 1,000-block box around the parent. A displaced but still loaded segment outside that box could therefore be missed and eventually replaced after the missing-entity grace period. Recovery now scans the loaded ServerLevel entity set and retains the existing parent UUID, slot, alive-state and longest-`TimeWithParent` selection checks. This is limited to entity discovery/recovery bookkeeping; segment movement and attack behavior were not changed. CI and in-game unload/reload testing are pending.


## 14. Support Beacon link activation follow-up (2026-12-31)

The reference support beacon discovers a nearby main beacon by checking whether the main beacon has registered the support position; it does not require the main beacon's current level to be greater than zero. The port had added a positive-level condition both to link discovery and to support activation. That could incorrectly mark a correctly registered support beacon disconnected when its main beacon temporarily has level zero. The port now follows the reference link predicate and bases activation on a valid color plus a registered nearby link. The copied beacon level still determines effect strength. This source-level correction needs CI and in-game checks for zero-level transitions and chunk reloads.


## 15. Block-cluster source scheduling and extraction audit (2026-12-31)

Compared the consolidated NeoForge source scheduler and `BlockClusterEntity.populateWithRadius` against the reference `BlockClusterSource` and the Hunchback, Small, Nature and Default source implementations.

- Source execution order is Default, Hunchback, Small, then Nature, matching the reference registration/tick order.
- Phase intervals, per-tick cluster counts, search-attempt limits (256 for Default/Hunchback/Nature; 1,024 for Small), source-specific shake-time rules, rotation randomization and the Hunchback upward-scan decision match the inspected reference logic.
- The extraction loop traverses the same integer-radius coordinate volume and applies the same strict spherical distance cutoff. Source-specific validity remains separated: the common block blacklist, Small blacklist and Nature whitelist are applied in their corresponding paths.
- The port additionally guards unloaded positions and only records blocks whose removal succeeds. These are safety/consistency guards rather than evidence of different intended cluster contents.
- The public `BlockClusterSource` extension API is still consolidated into the private `HunchClusterSources` implementation. Built-in source behavior is aligned in the inspected paths, but third-party extension compatibility is not 1:1.
- This was a source-level audit only. Random-sequence equivalence under all world states, block-entity restoration, server performance and actual cluster contents still need in-game comparison. No source code was changed because this pass did not establish a safe, necessary correction.


## 16. Cluster source invalid-phase fallback correction (2026-12-31)

The reference Small and Nature sources use a 100-tick pickup interval for phases outside their explicit 0–7 cases. The consolidated port previously let its default switch arms reuse the phase-7 intervals (15 ticks for Small and 12 ticks for Nature). The switch now names phase 7 explicitly and restores the 100-tick fallback for any other phase. Normal phase 0–7 behavior is unchanged. Commit: `fd05be6553060dcd6f46d04b077a207c0a3d65ae`. CI and runtime validation are pending.


## 17. Hunchback random-call order correction (2026-12-31)

The reference Hunchback invalid-start predicate evaluates the rare-start random test only when the phase is 3 and the initial block is in the less-favorable Hunchback tag. The consolidated port previously drew the random value for tagged blocks in phases 1 and 2 as well, even though it ignored the result there. Those extra draws shifted the Storm RNG stream and could change later cluster positions and outcomes. The condition now short-circuits on phase 3 and the tag before consuming randomness, matching the reference evaluation order. Commit: `3ca04cf94c3c9dbf2a1bcf16facec5f38f85361a`. CI and runtime random-sequence comparison are pending.

## 18. Block-cluster block-entity payload lifecycle audit (2026-12-31)

Compared BlockClusterEntity.populateWithRadius, block-entity payload serialization/synchronization, save/load, landing placement and origin restoration against the decompiled reference.

- The extraction volume uses the same strict spherical radius predicate and visits the same eligible integer coordinates. The port's wider loop bounds add only coordinates rejected by the radius test; loaded-position checks are an additional safety guard.
- The port captures block-entity data before removing each accepted block, stores it by cluster-relative position, includes it in synchronized entity data, and persists/decodes that mapping in entity NBT. Landing placement translates the relative key to the destination and rewrites the block-entity coordinates before loading data into the newly created block entity.
- Reference TileData entries retain world coordinates and are resolved through StartPos + relativePos; the port's relative-key map is a different representation but is equivalent for the inspected extraction and landing paths.
- The port's origin restoration, occupied-position protection, unloaded-origin retry and Phlegm payload fallback are port-side lifecycle additions rather than direct reference behavior. They must not be described as 1:1; their safety and no-loss behavior require in-game testing, especially with chunk unloads, occupied destinations and block entities with inventories/custom data.
- No code change was made: this comparison did not identify a proven defect that could be corrected without runtime evidence. CI success for the scheduler corrections does not validate block-entity restoration at runtime.

## 19. Block-cluster radius boundary precision correction (2026-12-31)

The reference extraction loop evaluates Mth.sqrt((float)(x*x + y*y + z*z)) >= radius. The port used the mathematically equivalent squared-distance comparison, but float rounding at a boundary can differ for non-integral radii. The port now uses the same float square-root predicate as the reference. This only affects possible floating-point boundary cases; ordinary integer-radius behavior is unchanged. Code commit: 6aae7bef8eea2541e0007ab9eca14d4dc424f50c. CI and runtime extraction comparison are pending.


## 20. Block-cluster client rendering parity recheck (2026-12-31)

Rechecked the NeoForge renderer and virtual block-world adapter against the tracked decompiled reference files `ClientBlockClusterEntity`, its `BlockClusterWorld`, and the original `BlockClusterRenderer`.

- The port preserves the reference render-layer selection: model states are grouped by the model's render types using the cluster start position as the deterministic seed. Animated block-entity states are rendered separately using their carried block-entity data.
- The virtual block view returns carried states at `StartPos + relativePos`, air for absent positions, no live block entities, wrapped world height/minimum height, and full-bright values outside shader mode. These match the reference adapter's behavior.
- The renderer retains the reference transform order, shake offsets, fade tint/scale, per-entity force-render override, and separate animated block-entity pass.
- The port deliberately differs in mesh construction: the reference delegates to its async buffer helper, while the port owns a bounded worker pool, immutable block/biome/shade snapshots for ordinary builds, cancellation, stale-result disposal and render-thread-only GPU upload. Shader-lit builds remain synchronous because the light engine is live.
- The ordinary worker snapshot resolves biome tint for carried block positions and returns neutral white for positions absent from the snapshot. The reference adapter delegates tint queries to the live world. Built-in block tinting is expected to query the rendered block position, but custom models or tint resolvers that query neighbouring positions could observe this difference. This remains a compatibility edge case, not a proven built-in rendering defect.
- No source change was made in this pass: the inspected built-in render path has no demonstrated mismatch that justifies changing the async implementation. Shader-pack toggling without a block revision, third-party model thread safety, animated block-entity alignment, and FPS/stress behavior still need runtime checks.


## 21. Block-cluster shader-mode and cancellation follow-up (2026-12-31)

Two concrete renderer lifecycle defects were corrected after the preceding recheck:

- Render-cache validity now includes whether the mesh was built with shader lighting. If shader-pack state changes while the carried-block revision and start position remain unchanged, the cache is invalidated and rebuilt through the appropriate path. Shader-lit builds remain synchronous; ordinary builds remain asynchronous.
- The completed-future collection path now catches `CancellationException` directly. `CompletableFuture.join()` can throw this exception directly when a worker reports cancellation; handling only `CompletionException` allowed an expected superseded-job cancellation to escape the render method. Cancellation is now treated as normal lifecycle control flow, not a build failure.

Commits: `8255db1243e91732045bce293a85ecc6eb479329` and `d85466bbd9b198c62971ce08c6e9eaf9737c4883`. CI is pending. These corrections do not resolve the neighbouring-position tint snapshot compatibility edge case or establish third-party model thread safety. Shader toggling, worker cancellation under stress, world unload, animated block-entity alignment and FPS still require in-game testing.


## 22. Support-beacon temporary-unload link parity (2026-12-31)

The support beacon tick previously cleared `connectedBeacon`, reset the copied beacon level to zero and hid the copied working-area state whenever its linked main beacon could not be resolved on a tick. The reference instead updates the saved link only when a new valid main beacon is found, and copies level/working-area values only while the linked main block entity is available. The port now preserves the last registered link and copied values across temporary main-beacon unavailability, while still deactivating the support beacon when no valid main beacon is currently discoverable. This allows the main beacon's normal support scan to re-register the saved support after the main block entity becomes available again.

Code commit: `5297b7502adc9033bdf20e078dfa75b7b9cdd05d`. CI and runtime chunk-unload/reload checks are pending. This change intentionally follows the reference's retained-link behavior; it does not prove all support/main beacon reload ordering or multiple-nearby-beacon cases.


## 23. Symbiont theme transition and world-unload cleanup (2026-12-31)

The client music controller previously faded out the current theme and returned from the tick until it had fully finished before starting the replacement. That produced a silent gap instead of overlapping the outgoing and incoming tracks. It now starts the replacement immediately while retaining the outgoing loop in a fading list. A client world/player teardown immediately stops all owned Symbiont music instances and clears the controller state, preventing an old-world loop from surviving a disconnect or world switch.

Code commit: `0967dce59a9b8f770525d6062b6d4455db24cd08`. CI and runtime checks are pending. In-game verification is still needed for actual perceived crossfade timing, rapid difficulty toggles, multiple Symbionts entering/leaving range, pause/resume and world transitions.


## 24. Shader-mode identity for in-flight cluster meshes (2026-12-31)

A follow-up review found that cache invalidation alone was insufficient: a non-shader asynchronous mesh could finish after shader mode was enabled and be uploaded with the *current* shader-mode flag, incorrectly marking the old mesh as shader-lit. The renderer now records shader mode alongside each pending job, requires it to match before accepting a completed mesh, and treats a pending job from the wrong mode as non-matching so the shader path can rebuild synchronously. The worker's virtual block view also captures shader mode at snapshot creation instead of reading the global shader state during mesh construction.

Code commit: `00e94991cf93984f745f33959f73d18046872542`. CI and runtime shader-toggle tests are pending. This closes the identified source-level stale-mode acceptance path; it does not replace shader-pack runtime testing or third-party model safety validation.


## 25. Public block-cluster source extension API restoration (2026-12-31)

Restored the NeoForge-side public extension pipeline corresponding to the reference API:

- Added the public abstract `BlockClusterSource` contract with its overridable cluster radius, shake-time, search radius, rotation, initial-block filtering, cluster-block filtering, pickup interval, use condition, upward scan, consumption-count, random-Y and post-creation hooks. The base class also contains the default candidate search and cluster creation lifecycle.
- Added `registerBlockClusterSource` to `RegisterWorldInteractionsEvent` and immutable ordered source storage plus `getClusterSources()` to `WitherStormWorldInteractions`.
- Changed server-side Storm AI to tick the registered sources in registration order. The four built-in source adapters are registered as Default, Hunchback, Small and Nature and delegate to the existing built-in scheduling implementation, preserving its phase-specific extraction scheduler rather than routing built-ins through placeholder base-class conditions.
- The API's default per-block blacklist resolves the port's `witherstorm_block_blacklist` tag. The source lifecycle checks that the candidate position is entity-ticking before reading it; this is a conservative NeoForge-side loaded/ticking guard and is not asserted to be byte-for-byte identical to the reference `WorldUtil.isLoaded` helper.
- The port API has additional defensive behavior for non-positive search radii and pickup intervals and for failed entity insertion/restoration. These are deliberate safety/lifecycle differences from the decompiled source and should not be described as exact behavioral parity.

Validation: CI build #334 (tag correction), #335 (separate source tick entry points), and #337 (removal of the old direct scheduler entry point) passed. Build #336's Gradle Build step also completed successfully; its artifact-upload/post-job steps were still finishing at the latest check. No third-party addon integration test or in-game source-registration test has been run. API binary/source compatibility, mod load ordering and custom source behavior therefore remain to be verified.


### Public source interval cadence follow-up

The restored base `tick` now evaluates the source interval once and preserves the reference modulo cadence for negative nonzero intervals. It explicitly skips a zero interval rather than risking division by zero. The earlier `Math.max(1, interval)` normalization changed negative-interval behavior and was removed. Code commit: `3c5e0f27c1b025da4e310c72d7299c5c46c8b25e`. CI pending.


## 26. Public block-cluster source compatibility and payload follow-up (2026-12-31)

A focused follow-up compared the restored NeoForge `BlockClusterSource` default lifecycle, registration event/registry, and `BlockClusterEntity.populateWithRadius` against the bundled 1.20.1 reference:

- The source constructor now preserves the reference's permissive `maximumCreationAttempts` semantics. Zero or negative values are accepted and naturally execute zero search attempts; the previous port-side exception was an API compatibility break. Code commit: `6a10a73da7aea2089b8bad32ddc3132fe3bea991`.
- Registration semantics match at source level: source instances are appended in event-registration order, events are aggregated in mod-loader event order, and the final source list is immutable. Pull-behaviour duplicate registrations retain later-registration-wins semantics.
- The default source's random draws are evaluated before the search loop in the same order as the reference: shake-time, rotation X/Y, then the upward-scan decision. Per attempt, X/Z selection precedes optional random-Y selection; cluster crumble, sound pitch, and clockwise rotation draws occur only after a non-empty extraction. This is a source-order comparison, not a seeded in-game RNG trace.
- Extraction stores block states by relative position and captures each block entity's full metadata before removing its source block. The payload is synced/persisted and restoration rewrites destination coordinates before loading block-entity data. This is structurally equivalent to the reference's `TileData` payload and `StartPos + relativePos` lookup, but the port additionally guards failed removals, unloaded origins and occupied destinations. Inventory/custom-data round trips remain unverified in-game.
- Performance is improved structurally by the bounded two-worker renderer and render-thread-only GPU upload, but there is no measured FPS, server tick-time, allocation or large-cluster benchmark. No performance claim beyond the code structure is made.

Remaining compatibility edges: the port deliberately skips a zero pickup interval and non-positive search radius instead of reproducing reference exceptions; it uses an entity-ticking position guard in place of `WorldUtil.isLoaded`; and its extraction removal/restoration guards are defensive port behaviour. Third-party addon registration, custom predicates, seeded random sequences, block-entity payloads and performance still need a clean modded-instance/in-game test. CI for the constructor compatibility correction is tracked by the push workflow; do not treat it as passed until the run completes.


## Fireball spell correction (not compiled, not tested in-game)
- Correction to section 4: the reference calls `setNoGravity(true)` (SRG `m_20242_`) on orbiting projectiles; it does not make them non-physical. The port's `noPhysics = true` stayed set after launch and is replaced with `setNoGravity(true)`.
- Symbiont dragon fireballs now leave the reference cloud (smoke, Wither III, radius 2.5 growing to 10 over 120 ticks).
- Still missing: the command-block trail particle for these fireballs, and persistence of the Symbiont marker across reload.

## Commands and Potions of Decay (not compiled, not tested in-game)
- Added `/witherstormmod phase set|get|evolve`, `consumedEntities set|get|lock|unlock` and `screenShake`. `phase evolve` without `force` omits the reference's evolution-profiler exception; lock/unlock take one Storm instead of several.
- Added the `wither`, `long_wither` and `strong_wither` potions and their Withered Spider Eye brewing recipes.
- Still missing commands: ultimateTarget, cluster create, setEvolution, conversion, tractor beam, Bowels, chunk loader and debug.

## Formidibomb knockback correction and target commands (not compiled, not tested in-game)
- This replaces the earlier "raw-displacement knockback correction". Both reference decompiles divide the offset by its length before scaling; the port did not, which multiplied knockback by the distance.
- The blast now fires NeoForge's detonate event, skips entities that ignore explosions, and drops block items after the entity pass.
- Section 6's claim that the port does not use Minecraft's `Explosion` and damage calculators is stale.
- Added `/witherstormmod ultimateTarget set|get|clear|distractions|chase`.

## Conversion and cluster commands (syntax-checked only)
- Added `/witherstormmod convert` (canConvert, toSickened, toCured, block and area) and `cluster create <pos> <radius> <time> [storm]`.
- `toCured` uses the same helper as the Storm-death cure. The reference's two-corner cluster form and NBT argument are not ported, and radius is capped at 16.

## Mob reactions to the Storm (syntax-checked only)
- Ported `InjectCustomGoalsEvents`: fleeing, skeletons/creepers shooting back from a tractor beam, phantoms circling, and listed mobs fighting Sickened mobs, with the four related config options.
- Not ported: the villager panic/calm-down brain behaviour and `CanWitherStormTargetMobEvent`.

## Wither Storm boss themes (syntax-checked only)
- Added the revival, Formidibomb, Bowels-exposed and normal themes with the reference's selection order, 240-tick fade and default-off `playWitherStormTheme` option.
- Not ported: line-of-sight "smart" music, the Command Block override while playing dead, and watermarks.

## 0.0.193 in-game bug reports (syntax-checked only)
- Storms and segments are no longer head or pull targets of each other.
- Storms now hold NeoForge chunk tickets that follow them.
- Cluster meshes use the camera model-view matrix.
- Command tentacles use the original five-segment model, with hitboxes on the same curve.
- A vanished Bowels Command Block is rebuilt while a player is nearby, unless it was beaten. The cause of the disappearance is not confirmed.
- Amulet glow render type and rotation axes, Super Beacon resummon timing/client countdown, and boss theme overlap fixed.
- Open: the reported phase 4 circle has not been identified.

## Debris rings (syntax-checked only)
- The reference's six debris rings were never drawn; only their config and texture existed. Added with the reference geometry.
- Not ported: the ring fade during play-dead transitions (they are hidden while playing dead).
- The reported world-fixed phase 4 circle is still unidentified.

## 0.0.195 in-game reports (syntax-checked only)
- Amulet item now inherits the pointer rotation.
- Tentacle anchors had X/Z swapped, the renderer added 90 degrees, and resting yaw overwrote attacks each tick.
- The Command Block podium is placed back as blocks after rising.
- Withered Symbiont spawn is limited to open space near the Command Block's height.
- Leaving the Bowels uses the Storm's position even while it is dying.
- Segments are now included in distant rendering.
- The invisible phase 4 circle is still open.

## 0.0.196 missing sounds and cave rumbles (syntax-checked only)
- Added the tractor beam hum (Storms and segments), Command Block pulse loop and death sound, and the final boss theme.
- Added cave rumbles with their six config options.
- Not ported: forced dripstone collapse, and the tractor hum for severed heads.

## 0.0.197 commands (syntax-checked only)
- Ported: revive, explode, kill, tractorBeam isInBeam, bowels <player> <storm>.
- ADDITION, not in the reference: `/witherstormmod test ...` (storm, rumble, fight, tentacles, bowels). See WitherStormTestCommands.
- Still missing: bowels new, chunk loader, debug and setEvolution commands.

## 0.0.198 config gaps (syntax-checked only)
- Added canAttackHeads, chunkLoadingRadius, renderTractorBeams and renderTractorBeamOverlay, and the missing tractor beam screen overlay.
- Data audit: the only reference data files without a port counterpart are the command tool anvil recipes (handled in code) and the podium configured feature (handled by a template).
- Config options still absent: aprilFools, customPanorama, optifineWarning, patronCosmetic.
