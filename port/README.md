# Wither Storm — NeoForge 1.20.1 port

Private port workspace targeting Minecraft 1.20.1, NeoForge 47.1.106 and Java 17. The decompiled reference is retained under the repository's separate `reference/` directory for private parity work.

## Current implementation

- Mod entrypoint, registries and creative tab.
- Tainted terrain, sandstone, stone and wood block families.
- Building variants: stairs, slabs, walls, fences, gates, doors, trapdoors, buttons and pressure plates.
- Tainted glass, panes, torches, standing signs and hanging signs.
- Organic/decorative blocks, flesh variants, veins, phlegm, bone remains, mushrooms, potted mushroom and pumpkin family.
- Withered Bone and Withered Flesh material items (basic item registration and assets; their Super Beacon crafting and food effects are not implemented).
- Tainted dust wire/block, block items, loot tables and vanilla crafting/stonecutting recipes for supported blocks.
- English item/block translations and original textures/models where the reference contains them.

## Build and verification

Run from this directory with Java 17:

```powershell
.\gradlew.bat clean build
.\gradlew.bat runClient
```

The Gradle wrapper is included. A successful compile and client launch have **not** yet been verified; do not treat the current source as a tested release.

## Remaining work

- Compare every registered block's properties, drops, models, states and crafting behaviour against the original.
- Complete and validate entity variants, sounds, particles, status effects, block entities, menus/screens and world-generation systems.
- Run a clean build and in-game smoke test, then fix all registry, resource and runtime errors.
- Combat/weapon/projectile/bite/grab/boss-startup systems are intentionally not part of this implementation batch.
