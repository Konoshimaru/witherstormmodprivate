<p align="center">
  <h1 align="center">Wither Storm Mod</h1>
  <p align="center"><strong>A private NeoForge port targeting Minecraft 1.21.1</strong></p>
  <p align="center">
    <img alt="Minecraft 1.21.1" src="https://img.shields.io/badge/Minecraft-1.21.1-4b8bbe?style=for-the-badge">
    <img alt="NeoForge 21.1.197" src="https://img.shields.io/badge/NeoForge-21.1.197-e87525?style=for-the-badge">
    <img alt="Java 21" src="https://img.shields.io/badge/Java-21-ed8b00?style=for-the-badge">
    <img alt="Version 0.0.186" src="https://img.shields.io/badge/Version-0.0.186-6c8e45?style=for-the-badge">
    <img alt="All Rights Reserved" src="https://img.shields.io/badge/License-All%20Rights%20Reserved-red?style=for-the-badge">
  </p>
</p>

---

## About

This repository contains a work-in-progress port of the **Wither Storm Mod** to **Minecraft 1.21.1 on NeoForge**.

The goal is to bring the original systems across while preserving their behavior as closely as possible: the Storm's phase progression and AI, its heads and segments, the Command Block and Bowels encounter, the Withered Symbiont, terrain clusters, the Super Beacon, and the supporting items and effects.

This is an active development port, not a feature-complete or parity-certified release. Some systems are substantially implemented, while others still use approximations or need in-game verification.

## Project details

| Setting | Value |
|---|---|
| Minecraft | <code>1.21.1</code> |
| Mod loader | NeoForge <code>21.1.197</code> |
| Java toolchain | Java <code>21</code> |
| Mod ID | <code>witherstormmod</code> |
| Current mod version | <code>0.0.186</code> |
| Required library | Cracker's Lib <code>1.21.1-0.4.6</code> |
| Development branch | <code>claude-v4</code> |

Cracker's Lib is declared as a required Jar-in-Jar dependency in the Gradle build.

## What is in the port?

The following systems are present in the codebase to varying degrees. Their presence does **not** mean every behavior is already identical to the reference.

- **Wither Storm:** phases 0–7, custom heads and targeting, tractor-beam behavior, movement, consumption, and phase progression.
- **Segments and play-dead sequence:** two body segments, parent-following and death behavior, Command Block podium handling, and the play-dead lifecycle.
- **Bowels encounter:** a staged Command Block boss fight with waves, vulnerability windows, severed heads, tentacles, and an exit/return flow.
- **Withered Symbiont:** a staged encounter and all 11 original spell identifiers, with spell behavior and presentation still being refined.
- **Terrain and Block Clusters:** terrain extraction, Storm-owned clusters, pickup/restoration, and distance-based rendering effects.
- **Super Beacon and Amulet:** Storm resummoning, Beacon effects, five Amulet tracking slots, entity/type tracking, and the Amulet carrier-player override.
- **Other systems:** Wither Sickness (custom HUD and infection overlay), Sickened creature conversion, Withered Phlegm, Formidibombs, utility items, and distant presentation snapshots.

## Current parity snapshot

The source-level review was updated on **December 31, 2026**, against the bundled 1.20.1 reference snapshot. It remains a source audit, not an in-game parity certification.

| Area | Current state | Main remaining differences |
|---|---|---|
| Storm AI and movement | Targeting systems and movement code are present | Flight control, per-head attack cadence, delayed Bowels opening, and some target-selection behavior are not yet 1:1 |
| Segments | Parent following, strolling, death sequence, corrected FALLING steering window and free-fall timer initialization | Exact custom-movement gate and explicit revive/re-add behavior after chunk unload or partial entity loss |
| Bowels | Staged encounter, dimension entry/exit and persistent arena reservations are implemented | Arena-ticket recovery after temporary Storm unload, server restart and return-position edge cases need testing; tentacle behavior is not covered by this non-combat review |
| Symbiont presentation | Eyes, tears, held-item and humanoid armor layers are registered; normal/intense theme selection and Pull loop are present | Theme-switch timing, loop fade/restart and world-unload cleanup need runtime comparison; spell/attack mechanics are not covered by this non-combat review |
| Block Clusters | Extraction, pickup, restoration, generic block-entity rendering, cached GPU meshes and asynchronous CPU mesh construction are present | Phase 0–3 source selection/scheduling, third-party model thread-safety, shader fallback and in-game visual/performance tests remain |
| Formidibomb | Fuse, crater, drops, Storm acquisition, and screen shake exist | Explosion handling is custom and does not reproduce the original explosion event/protection pipeline |
| Super Beacon and Amulet | Resummoning and tracking features are implemented | A few timing and interaction details still differ |
| Distant renderer | Remote Storm and Beacon beam snapshots; far-fog support; Beacon beam width grows only beyond vanilla render distance and far-beam animation time is frozen as in the reference | Arbitrary-distance server chunk loading and broader configurable tracking range remain outstanding |

### Highest-priority remaining non-combat parity work

1. Finish the asynchronous cluster-renderer thread-safety review and stress-test cancellation, world unload and large-cluster behavior.
2. Complete the phase 0–3 cluster-source comparison and validate extraction ordering in-game.
3. Test segment persistence and recovery after chunk unload, partial loss and multiplayer reconnect; movement/attack behavior is outside this review.
4. Audit Bowels entry/exit reservations, return positions, arena tickets and restart cleanup; tentacle/grabbing behavior is outside this review.
5. Audit Beacon persistence, support links, menu synchronization and resummon cleanup.
6. Finish non-combat Symbiont music and visual-layer verification.
7. Continue sickness, Sickened creature state preservation, utility content and distant-renderer parity checks.

The full findings and updated non-combat work order are documented in the [December 31 parity audit](docs/PARITY_AUDIT_2026-12-29.md). The longer-running implementation log is in [Port Status](docs/STATUS.md).

> **Validation note:** The December 31 audit is a static source comparison. CI success proves compilation only; it does not certify visual, timing, persistence, multiplayer or performance parity. Those differences need targeted in-game testing before they can be called 1:1.

## Building from source

### Requirements

- Java Development Kit **21**
- A working internet connection for Gradle dependency resolution
- Git, if checking out the repository from a remote

### Build

**Windows (PowerShell or Command Prompt):**

\`\`\`bat
.\gradlew.bat build
\`\`\`

**Linux / macOS:**

\`\`\`bash
./gradlew build
\`\`\`

The built JAR is written to:

\`\`\`text
build/libs/
\`\`\`

### Run a development client

**Windows:**

\`\`\`bat
.\gradlew.bat runClient
\`\`\`

**Linux / macOS:**

\`\`\`bash
./gradlew runClient
\`\`\`

To launch a development server, use <code>runServer</code> in place of <code>runClient</code>.

The Gradle wrapper manages the Gradle version. Open the repository as a Gradle project in IntelliJ IDEA or Eclipse for IDE development.

## Repository notes

- <code>src/main/java</code> — mod source code.
- <code>src/main/resources</code> — runtime resources, data, models, and textures.
- <code>src/generated/resources</code> — generated resources.
- <code>docs/STATUS.md</code> — chronological implementation notes and current status summary.
- <code>docs/PARITY_AUDIT_2026-12-29.md</code> — detailed source-level comparison against the reference.
- <code>reference/</code> — private reference material used for development and parity checks.

## Project and distribution status

This is a **private development repository**. The project metadata identifies the mod as **All Rights Reserved**. Do not redistribute this repository's source, assets, reference material, or built JARs. The presence of reference material in the repository does not grant permission to reuse or redistribute it.

---

<p align="center">
  <sub>Private work in progress · Minecraft 1.21.1 · NeoForge</sub>
</p>
