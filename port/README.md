# Wither Storm — NeoForge 1.20.1 port

This is the clean NeoForge 1.20.1 project. The original 1.20.1 reference is kept separately in the repository's `reference/` directory.

## Toolchain

- Minecraft: 1.20.1
- Loader: NeoForge 1.20.1-47.1.106
- Java: 17
- Build plugin: ModDevGradle Legacy (NeoForge 1.20.1 mode)

## Current port slice

- Mod entrypoint and registry wiring.
- Six decorative terrain blocks: Tainted Flesh, Tainted Stone, Tainted Dirt, Tainted Sand, Tainted Cobblestone, and Tainted Planks.
- Block items, creative-tab entries, blockstates, models, English names, and textures for that slice.

This is an incremental port, not a claim that the full original mod is already implemented. The old 1.21.1 workspace, its dependencies, generated outputs, and unrelated helper scripts were intentionally removed from this branch so the reference and the new 1.20.1 project are kept separate.

## Build

Run from this directory:

```powershell
.\gradlew.bat build
.\gradlew.bat runClient
```

The first build downloads the NeoForge/Minecraft toolchain. Java 17 is required.

## Scope

This branch is for the NeoForge 1.20.1 port. Current implementation work is focused on non-combat blocks, items, menus, client rendering, data, and world systems.
