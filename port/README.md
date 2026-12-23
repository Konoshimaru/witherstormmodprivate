# Wither Storm — NeoForge 1.20.1 port

Private port workspace targeting Minecraft 1.20.1, NeoForge 47.1.106 and Java 17. The decompiled reference remains in the separate private `reference/` directory.

## Implemented

- Mod entrypoint, registries and creative tab.
- Tainted terrain, sandstone, stone and wood families, plus their supported building variants.
- Tainted glass, panes, torches, signs, hanging signs, buttons, doors, fences and pressure plates.
- Organic/decorative blocks, multiface waterlogged tainted flesh veins, correctly oriented bone/skull/zombie statues, non-growing tainted mushroom, potted mushroom and pumpkin family; tainted pumpkins can be carved with shears.
- Withered Bone and Withered Flesh material items and their assets (their original Super Beacon crafting/food effects remain outstanding).
- Tainted dust redstone wire/block with custom maroon tint and particle color, axe-strippable tainted logs/wood, models, loot tables, block tags, recipe advancements and vanilla crafting/stonecutting recipes for supported blocks.
- Withered Phlegm 25-slot inventory block entity with saved contents, item attraction/suction, redstone disable, comparator output, menu data synchronization, opener tracking and sounds, custom naming, stored-XP display/drop hook, original animated particle texture/provider, and original GUI texture.

## Verification

Run from this directory with Java 17:

```powershell
.\gradlew.bat clean build
.\gradlew.bat runClient
```

A successful build and client launch have not yet been verified. Treat this as work in progress, not a tested release.

## Remaining work

- Complete Withered Phlegm XP accumulation/production (the original reference only exposes persisted XP through menu data and block drops).
- Add the original sickened golem spawning behavior to the carved tainted pumpkin once its entity types are ported.
- Complete exact tainted dust connection/particle parity and validate the new custom block subclasses against a local NeoForge build.
- Implement remaining non-combat block entities, recipe serializers, screens, status/utility systems, and supported entity variants.
- Compare block properties, drops, states, sounds, models and recipes against the reference.
- Run a clean build and in-game smoke test; fix all compile, registry and runtime errors.
- Combat/weapon/projectile/bite/grab/boss-startup systems are outside this implementation scope.
