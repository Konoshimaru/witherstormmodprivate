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
- **Other systems:** Wither Sickness, Sickened creatures, Withered Phlegm, Formidibombs, utility items, and distant presentation snapshots.

## Current parity snapshot

The latest source-level review was performed on **December 29, 2026**, against the bundled 1.20.1 reference snapshot.

| Area | Current state | Main remaining differences |
|---|---|---|
| Storm AI and movement | Targeting systems and movement code are present | Flight control, per-head attack cadence, delayed Bowels opening, and some target-selection behavior are not yet 1:1 |
| Segments | Following, strolling, and death sequence are implemented | FALLING-state movement cutoff, free-fall timer initialization, and recovery edge cases |
| Bowels and tentacles | Staged encounter, severed heads, and tentacles exist | Head beam/animation methods and parts of the original tentacle manager remain incomplete |
| Symbiont spells | Staged fight and 11 spell IDs are present | Pulse still uses vanilla falling blocks rather than the original physics-enabled clusters; other spell timing/physics and audio gaps remain |
| Block Clusters | Extraction, pickup, restoration, and distance-based tint/scale are present | Generic block-entity rendering and some phase-specific cluster sizes/filters differ |
| Formidibomb | Fuse, crater, drops, Storm acquisition, and screen shake exist | Explosion handling is custom and does not reproduce the original explosion event/protection pipeline |
| Super Beacon and Amulet | Resummoning and tracking features are implemented | A few timing and interaction details still differ |
| Distant renderer | Remote Storm and Beacon beam snapshots; original far fog and ten low-resolution body meshes with global/distant LOD settings | Arbitrary-distance server chunk loading and broader configurable tracking range remain outstanding |

### Highest-priority parity work

1. Rebuild the Symbiont Pulse spell around the original Block Cluster physics, selection rules, and player-motion synchronization.
2. Complete severed-head behavior and restore the original tentacle setup/recovery behavior.
3. Correct the segment FALLING movement cutoff and free-fall timer initialization.
4. Continue Storm flight, attack cadence, delayed hole timing, and target-selection parity.
5. Correct the remaining Symbiont spell offsets, orbit physics, synchronization, and audio behavior.
6. Restore generic block-entity cluster rendering and exact phase-specific cluster sizing and filters.
7. Replace the manual Formidibomb explosion path with the original explosion behavior and associated hooks.

The full findings, including the areas already substantially ported and the implementation order, are documented in the [December 29 parity audit](docs/PARITY_AUDIT_2026-12-29.md). The longer-running implementation log is in [Port Status](docs/STATUS.md).

> **Validation note:** The December 29 audit is a static source comparison. It does not certify in-game behavior. Movement, timing, visuals, multiplayer recovery, and other listed differences still need targeted testing before they can be called 1:1.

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
