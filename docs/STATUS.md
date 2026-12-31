undefined
## Resource-pack rendering configuration (2026-12-30)
The existing client config reload listener reads all four original per-phase texture slots from `config/textures.json` (`main`, `invulnerable`, `emissive_decal`, `debris_ring`) plus the root-level `night_shine` RGBA value from `config/colors.json`, inherited by each phase as in the original. Missing values retain the original default debris texture and purple shine color. Rainbow `jeb_` shine coloring and death-sequence alpha remain separate gaps; visual resource-pack testing is outstanding.

## Renderer and non-combat parity follow-up (2026-12-31)
- Block-cluster ordinary block meshes are built on a bounded two-thread worker pool; GPU buffers are created and uploaded on the render thread.
- Worker jobs receive immutable block-state/position snapshots. Biome tint and directional shade are captured before dispatch so ordinary worker builds do not query the live level for those values.
- Shader-lighting builds intentionally run synchronously on the render thread because the shader path needs the live light engine. Direct light-engine access by third-party block models still needs review.
- Superseded jobs are cancelled and stale meshes are discarded. Existing GPU meshes remain available while replacement meshes build.
- The Symbiont renderer already registers eyes, tears, held-item and humanoid armor layers. The Pull spell-loop supplier is present; normal/intense theme selection is implemented. Verify fade/restart behavior and cleanup in-game.
- Segment free-fall timer initialization and the parent's FALLING steering window have been corrected in source. Exact custom-movement gating and explicit revive/re-add recovery after chunk unload remain open.
- Bowels arena reservations and return-position data are persisted. Verify ticket restoration after server restart, temporary Storm unload and return-position edge cases. This is source-level status, not an in-game certification.
- The renderer snapshot/cancellation changes through `04315ced39261dd884b755fe4b6a93cb4ad9588e` passed GitHub Actions build run `52881861024`.
- Follow-up distant Beacon rendering correction `dec98745ac54b9018b54628fbb968b1a3261e5a4` scales beam width only by distance beyond vanilla render range and freezes beam animation time beyond that range. Its CI run `52971667676` is pending.
- No in-game FPS, rendering, multiplayer or lifecycle results are claimed.


## Sickness and distant-renderer comparison (2026-12-31)
- Compared the Wither Sickness HUD, skin overlay and client progression loop against the decompiled reference. Heart layout/blink/absorption logic and the client END-tick progression are substantially aligned at source level; GUI state and model-variant visuals still need in-game verification.
- Compared the distant renderer's replica tick/render pipeline. The port intentionally uses snapshot-driven, non-ticking replicas rather than locally ticking Storm entities, so behavior-dependent animation and the reference's additional custom Storm render sub-passes are not certified as equivalent. Do not remove this isolation as a visual-only fix.
- These are audit findings only; no sickness progression or replica behavior code was changed in this pass.


## Symbiont spell-loop transition correction (2026-12-31)
- Spell-loop tracking now keys loops by entity and spell, matching the reference manager's ability to fade the previous spell loop while starting the new spell loop immediately after a spell change.
- Heartbeat loops remain separately tracked per entity.
- Audio behavior is a source-level correction only; transition timing and cleanup still need in-game testing.
- CI for commit `25a10866947e7506af12b3f644aabfc07a735b4f` is queued; do not treat it as build-verified until the workflow completes.


## Segment recovery discovery correction (2026-12-31)
- Segment recovery now scans all loaded ServerLevel entities, matching the reference manager's world-wide loaded-entity discovery rather than limiting candidates to a 1,000-block box around the parent.
- Existing parent/slot validation, duplicate selection by `TimeWithParent`, and missing-entity grace period remain in place.
- This is a recovery/discovery correction only. Chunk unload/reload and multiplayer behavior still require in-game testing; CI for the source change is pending.


## Support Beacon link activation correction (2026-12-31)
- Support link discovery now follows the reference registered-link check without requiring the main beacon to have a positive level.
- Support activation is based on valid support color plus a valid registered main-beacon link; the copied beacon level continues to determine effect strength.
- Verify zero-level transitions, chunk reloads and link cleanup in-game. CI for this change is pending.


## Block-cluster source scheduling and extraction audit (2026-12-31)
- Compared Default/Hunchback/Small/Nature scheduling and `populateWithRadius` extraction against the reference. Built-in source order, phase intervals/counts, attempt limits, shake-time and rotation rules, upward-scan decision and spherical extraction traversal match in the inspected code.
- The port retains additional loaded-position and successful-removal guards. No code change was made because no necessary parity correction was established.
- The public `BlockClusterSource` extension API remains absent; third-party source-extension compatibility is not 1:1. Random-sequence, block-entity and in-game content comparisons remain outstanding.


## Cluster source fallback interval correction (2026-12-31)
- Small and Nature cluster schedulers now explicitly use their phase-7 intervals for phase 7 and the reference's 100-tick fallback for out-of-range phases.
- Normal phase 0–7 scheduling is unchanged. Code commit: `fd05be6553060dcd6f46d04b077a207c0a3d65ae`. CI and in-game validation are pending.


## Hunchback cluster random-call order correction (2026-12-31)
- Hunchback rare-start randomness is now consumed only in phase 3 and only for a tagged initial block, matching the reference short-circuit evaluation. This prevents extra RNG draws in phases 1–2 from shifting later cluster selection.
- Code commit: `3ca04cf94c3c9dbf2a1bcf16facec5f38f85361a`. CI and in-game random-sequence validation are pending.

## Block-cluster block-entity lifecycle audit (2026-12-31)
- Compared extraction, block-entity payload sync/NBT persistence, landing placement and origin restoration against the reference. The port's relative-position payload map is translated to destination world coordinates before block-entity load, corresponding to the reference's world-coordinate TileData lookup through StartPos.
- Origin restoration, occupied-position protection, unloaded-origin retry and Phlegm fallback are port-side lifecycle additions, not direct 1:1 behavior. Validate chunk unloads, occupied destinations and inventory/custom-data block entities in-game.
- No code change was made in this pass because no source-level defect was established. Scheduler CI success does not certify block-entity runtime behavior.

## Block-cluster radius boundary precision correction (2026-12-31)
- Extraction now uses the reference float square-root radius predicate rather than a squared-distance comparison, avoiding possible float-rounding differences at non-integral radius boundaries.
- Code commit: 6aae7bef8eea2541e0007ab9eca14d4dc424f50c. CI and in-game comparison are pending.


## Block-cluster client renderer parity recheck (2026-12-31)
- Rechecked the port against the tracked reference client entity, virtual block-world adapter and renderer. Render-layer selection, block-relative virtual-world lookup, normal full-bright behavior, transform/fade treatment and the separate animated block-entity pass are aligned in the inspected paths.
- The async mesh builder is an intentional port-side implementation with worker snapshots, cancellation and render-thread GPU upload. Shader-lit builds stay synchronous.
- Custom tint resolvers that query neighbouring positions may differ because worker snapshots only contain carried-block biome entries; shader toggling without a block revision and third-party model thread safety remain unverified. No source change was made without a demonstrated defect.


## Block-cluster renderer lifecycle corrections (2026-12-31)
- Cache validity now includes shader-lighting mode, so toggling shader packs rebuilds meshes even if the cluster block revision is unchanged.
- Expected worker `CancellationException` is caught directly when collecting completed futures, preventing superseded-job cancellation from escaping the render method.
- Code commits: `8255db1243e91732045bce293a85ecc6eb479329` and `d85466bbd9b198c62971ce08c6e9eaf9737c4883`.
- CI and runtime checks are pending. Third-party block-model worker safety, neighbouring-position tint queries, world-unload stress, animated block-entity alignment and FPS remain unverified.


## Support-beacon link persistence parity (2026-12-31)
- Support beacons now retain the last valid main-beacon position and copied level/working-area state when the main block entity is temporarily unavailable, matching the reference tick behavior. They still become inactive when no valid main beacon is discoverable.
- Code commit: `5297b7502adc9033bdf20e078dfa75b7b9cdd05d`.
- CI and in-game chunk unload/reload and multi-beacon checks are pending.


## Symbiont music lifecycle correction (2026-12-31)
- Theme changes now start the incoming normal/intense track while the outgoing track fades, avoiding the previous fade-then-start silence gap.
- Client world/player teardown immediately stops owned Symbiont music loops and clears controller state.
- Code commit: `0967dce59a9b8f770525d6062b6d4455db24cd08`.
- CI and in-game crossfade, pause/resume, multi-entity and world-transition checks are pending.


## In-flight shader-mode cache correction (2026-12-31)
- Pending cluster mesh jobs now retain their shader-mode identity. A completed mesh is accepted only if its build mode still matches the active mode; otherwise it is discarded and the correct path rebuilds.
- Worker block-world snapshots capture shader mode rather than consulting the global shader state while building.
- Code commit: `00e94991cf93984f745f33959f73d18046872542`.
- CI and shader-pack runtime toggle tests are pending.


## Public block-cluster source extension API (2026-12-31)
- Restored the public `BlockClusterSource` extension contract and default candidate-search/cluster-creation lifecycle.
- Restored `registerBlockClusterSource` and ordered immutable `getClusterSources()` registry access. Storm AI now ticks the registered source list in Default → Hunchback → Small → Nature order.
- Built-in adapters retain the existing phase scheduler implementation; the new base-class default lifecycle is available for third-party sources.
- CI: #334 and #335 passed; #337 passed. #336's Gradle Build step passed while artifact upload was still completing at last check.
- Remaining: test a third-party source registration on a clean modded instance, verify mod event ordering, and compare custom-source behavior in-game. The port's defensive radius/interval checks and entity-ticking candidate guard are documented differences from the reference.


- Follow-up: base source tick now preserves the original modulo cadence for negative nonzero pickup intervals and safely skips zero; CI pending. Code commit: `3c5e0f27c1b025da4e310c72d7299c5c46c8b25e`.


## Cluster source compatibility follow-up (2026-12-31)
- Removed the port-only constructor rejection for `maximumCreationAttempts <= 0`. The reference accepts these values and performs zero attempts; this restores the public extension API's constructor semantics. Commit: `6a10a73da7aea2089b8bad32ddc3132fe3bea991`.
- Rechecked registration aggregation/order and the default custom-source random-call order against the reference. Rechecked relative block-state and block-entity payload capture/restore structure.
- Still not runtime-certified: third-party addon registration, seeded random equivalence, inventory/custom block-entity round trips, multiplayer/chunk-unload restoration, server tick-time and measured FPS. The bounded async renderer is structurally in place, but no benchmark is available.
