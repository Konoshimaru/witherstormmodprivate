# Wither Storm — NeoForge 1.20.1 port

This is the clean NeoForge 1.20.1 project. The original decompiled reference is kept separately in the repository's `reference/` directory and is not modified by the port.

## Toolchain

- Minecraft: 1.20.1
- Loader: NeoForge 1.20.1-47.1.106
- Java: 17
- Build plugin: ModDevGradle Legacy (NeoForge 1.20.1 mode)

## Implemented content

The current port includes the mod entrypoint, deferred registries, creative tab, English names, original block assets where available, and initial implementations of:

- Tainted terrain, sandstone, stone and wood building blocks.
- Stairs, slabs, walls, fences, gates, doors, trapdoors, buttons and pressure plates.
- Tainted glass, glass panes, torches and signs.
- Tainted leaves, dust block, flesh variants, veins, phlegm, bone/decorative remains, mushroom and pumpkin families.
- Block items, recipes and loot tables for the implemented slice.

Some properties and behaviours are provisional and still require comparison against the reference. The list above is not a claim of full parity.

## Build

Run from this directory:

```powershell
.\gradlew.bat build
.\gradlew.bat runClient
```

The first build downloads the NeoForge/Minecraft toolchain. Java 17 is required. A successful build and in-game launch have not yet been confirmed for this branch.

## Remaining work

- Finish the remaining block families, including hanging signs, potted mushroom and redstone-like tainted dust.
- Implement and validate block entities, menus and their client screens (including the Super Beacon and phlegm interfaces).
- Port supported entity variants, sounds, particles, world interactions and world-generation systems.
- Compare block properties, loot, recipes, assets and runtime behaviour against the reference.
- Run a clean Gradle build, launch the client, and resolve any registry, resource or runtime errors.

The old 1.21.1 workspace, its dependencies, generated outputs and unrelated helper scripts were intentionally removed from this branch so the reference and the new 1.20.1 project stay separate.
