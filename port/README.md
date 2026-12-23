# Wither Storm — NeoForge 1.20.1 port

This is the clean NeoForge 1.20.1 project. The original 1.20.1 reference is kept separately in the repository's `reference/` directory.

## Toolchain

- Minecraft: 1.20.1
- Loader: NeoForge 1.20.1-47.1.106
- Java: 17
- Build plugin: ModDevGradle Legacy (NeoForge 1.20.1 mode)

## Current port slice

- Mod entrypoint and registry wiring.
- A first non-combat content slice: the Tainted Flesh Block, its block item, model, blockstate, and texture.

This is an incremental port, not a claim that the full original mod is already implemented. The old 1.21.1 workspace, its dependencies, generated outputs, and unrelated helper scripts were intentionally removed from this branch so the reference and the new 1.20.1 project are kept separate.

## Build

Run from this directory:

```powershell
.gradlew.bat build
.gradlew.bat runClient
```

The first build downloads the NeoForge/Minecraft toolchain. Java 17 is required.

## Scope

This branch is for the NeoForge 1.20.1 port. Combat, weapon, projectile, and attack behaviour are intentionally outside the implementation scope here. Continue with non-combat blocks, items, menus, client rendering, data, and world systems.
