undefined
## Resource-pack rendering configuration (2026-12-30)
The existing client config reload listener reads all four original per-phase texture slots from `config/textures.json` (`main`, `invulnerable`, `emissive_decal`, `debris_ring`) plus per-phase `night_shine` RGBA values from `config/colors.json`. Missing values retain the original default debris texture and purple shine color. Rainbow `jeb_` shine coloring and death-sequence alpha remain separate gaps; visual resource-pack testing is outstanding.
