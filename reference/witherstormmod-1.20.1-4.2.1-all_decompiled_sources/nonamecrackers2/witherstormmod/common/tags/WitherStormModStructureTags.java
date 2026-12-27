/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import nonamecrackers2.witherstormmod.WitherStormMod;

public class WitherStormModStructureTags {
    public static final TagKey<Structure> WITHER_STORM_DISTRACTABLE = (TagKey<Structure>)(TagKey)TagKey.m_203882_(Registries.f_256944_, new ResourceLocation("witherstormmod", "wither_storm_distractable"));
    public static final TagKey<Structure> STORM_SPAWN_PLATFORMS = (TagKey<Structure>)(TagKey)TagKey.m_203882_(Registries.f_256944_, WitherStormMod.id("storm_spawn_platforms"));
}
