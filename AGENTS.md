# Wither Storm port (Forge 1.20.1 -> NeoForge 1.21.1): handoff guide

Read this file first, then `docs/STATUS.md` (checklist) and `docs/API_NOTES.md` (1.20.1 -> 1.21.1 pitfalls).
`CLAUDE.md` only points here, so any AI tool or human can use this file.

## What this is
A private port of "Cracker's Wither Storm Mod" 4.2.1 (Forge 1.20.1) to NeoForge 1.21.1. Mod id `witherstormmod`,
package `nonamecrackers2.witherstormmod`. The original source was lost, so the port is rebuilt from the compiled jar.
- **Licence:** the original is "All Rights Reserved" (nonamecrackers2, Nazaru). A `read-me.txt` in the jar claims it may be
  edited and ported, but that conflicts with `mods.toml`. Treat the port as **private** and do not publish without the
  authors' permission. Do not add anything here that makes redistribution easier.
- **Dependency:** CrackersLib (author's own repo has a `1.21.1-NeoForge` branch). The built jar is in `libs/`; its
  `neoforge.mods.toml` Minecraft range was widened to `[1.21,1.21.2)` so it loads on 1.21.1.
- The owner tests in-game on Windows and sends back build errors or `run/logs/latest.log`. Be honest about what is untested.

## Build and run
- JDK 21. `gradlew build` (jar in `build/libs`) and `gradlew runClient`.
- NeoForge 21.1.197, ModDevGradle, Parchment mappings `2024.11.17` (see `gradle.properties`).
- **Whoever writes code may not be able to compile it.** The assistant sandbox used so far has no access to
  Minecraft or NeoForge downloads. If you cannot build, say so, write careful code, and ask for the compiler output.
  When fixing, work from the first `error:` line; later errors are often caused by it.

## Where the original lives (`reference/`)
- `original-1.20.1-remapped-source.zip`: Vineflower decompile of the original with SRG names (`m_123_`) already replaced by
  Mojang names. Same package layout as the port, so `common/entity/X.java` here maps to `mod/witherstormmod/common/entity/X.java` there.
  Imperfect: 7 giant body models failed to decompile (see "Mass models" below), and some code has decompiler artefacts.
- `original-1.20.1-data.zip`: the original `data/` folder (recipes, loot, tags). Input for `tools/convert_data.py`.
- The original `.jar`/`.rar` is not stored here; ask the owner if you need it.
- Name table used for the remap: github.com/Angina830/Luxium-decomp-and-remapped, `tools/mappings_1_20_1/srg_{methods,fields}.txt`.
- How the decompile was made: Vineflower 1.10.1 on the original `mod/` class folder, then regex-replace `m_NNN_`/`f_NNN_` with those tables.

## Tools (`tools/`)
- `convert_data.py`: converts recipes, block and entity loot, and tags to 1.21.1 formats. It only converts content already registered in
  the Java code, so re-run it after registering new blocks, items or entities. Steps are in its docstring.
- `mass_extractor/`: records cube geometry from original compiled classes that could not be decompiled, by running them against
  stub Minecraft classes (needs a JDK with `javac`). Output goes to `src/main/resources/assets/witherstormmod/mass_models/*.txt`,
  loaded by `MassModelData`. The original class root must look like `<dir>/nonamecrackers2/witherstormmod/...`.

## Code map (`src/main/java/nonamecrackers2/witherstormmod`)
- `WitherStormMod`: entry point, registers everything on the mod bus.
- `common/init`: `...Blocks`, `...Items` (also the creative tab), `...SoundEvents`, `...EntityTypes`.
- `common/block`, `common/entity`, `common/SickenedEvents` (shared infection/cure logic through NeoForge events, keyed on the
  `WitherSickened` marker interface).
- `common/entity/WitherStormEntity`: phases, consumption, absorption, head tracking, cluster spawning. Extends vanilla `WitherBoss` for now.
- `common/entity/BlockClusterEntity` + `client/BlockClusterRenderer`: terrain chunks pulled to the storm.
- `client/WitherStormRenderer`: renders every phase with the real models. `client/renderer/entity/model/witherstorm/**` are ported
  from the original (`AbstractWitherStormModel` is a simplified rewrite).
- `api/common/entity/WitherStormBase`: small interface the models read from the storm.

## Working rules that have worked
1. Port in small slices that can be tested in-game, ship each as a zip containing only changed files, and bump `mod_version`.
2. Keep behaviour faithful to the original where it was read; mark guesses in comments and in `docs/STATUS.md`.
3. Prefer data over giant Java (see mass models). Java methods are limited to 64 KB.
4. Update `docs/STATUS.md` and, for anything surprising, `docs/API_NOTES.md` in the same change.
