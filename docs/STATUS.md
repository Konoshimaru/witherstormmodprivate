undefined
## Resource-pack rendering configuration (2026-12-30)
The existing client config reload listener reads all four original per-phase texture slots from `config/textures.json` (`main`, `invulnerable`, `emissive_decal`, `debris_ring`) plus the root-level `night_shine` RGBA value from `config/colors.json`, inherited by each phase as in the original. Missing values retain the original default debris texture and purple shine color. Rainbow `jeb_` shine coloring and death-sequence alpha remain separate gaps; visual resource-pack testing is outstanding.
