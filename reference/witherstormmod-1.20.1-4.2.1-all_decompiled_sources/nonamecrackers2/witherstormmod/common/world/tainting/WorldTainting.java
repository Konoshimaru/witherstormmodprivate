/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.world.tainting;

import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import nonamecrackers2.witherstormmod.common.resources.BlockTainting;
import nonamecrackers2.witherstormmod.common.resources.MobConversions;
import nonamecrackers2.witherstormmod.common.resources.taint.MobConversion;
import nonamecrackers2.witherstormmod.common.resources.taint.TaintRecipe;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.apache.commons.lang3.mutable.MutableInt;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WorldTainting {
    private static final Logger LOGGER = LogManager.getLogger("witherstormmod/WorldTainting");
    @Nullable
    public static WorldTainting instance;
    private final BlockTainting blockTainting = new BlockTainting();
    private final MobConversions mobConversions = new MobConversions();

    private void addReloadListeners(Consumer<PreparableReloadListener> addListener) {
        addListener.accept(this.blockTainting);
        addListener.accept(this.mobConversions);
    }

    public Map<ResourceLocation, TaintRecipe> getBlockTaintingRecipes() {
        return (Map<ResourceLocation, TaintRecipe>)(Map)this.blockTainting.getRecipes();
    }

    public Map<ResourceLocation, MobConversion> getMobConversions() {
        return (Map<ResourceLocation, MobConversion>)(Map)this.mobConversions.getConversions();
    }

    public Optional<MobConversion> getMobConversionFor(EntityType<?> type) {
        return (Optional<MobConversion>)(Optional)((Map<ResourceLocation, MobConversion>)(Map)this.getMobConversions()).values().stream().filter(WorldTainting::lambda$getMobConversionFor$0 /* captured: type */).findFirst();
    }

    public @Nullable EntityType<?> getOriginalTypeFromConvertedType(EntityType<?> converted) {
        return (EntityType<?>)(EntityType)((MobConversion)((Map<ResourceLocation, MobConversion>)(Map)this.getMobConversions()).values().stream().filter(WorldTainting::lambda$getOriginalTypeFromConvertedType$1 /* captured: converted */).findFirst().orElseThrow()).from();
    }

    public boolean canConvertBlock(BlockPos pos, Level level) {
        Iterator var3 = ((Map<ResourceLocation, TaintRecipe>)(Map)this.getBlockTaintingRecipes()).values().iterator();
        while (true) {
            if (!var3.hasNext()) break;
            TaintRecipe recipe = (TaintRecipe)var3.next();
            if (!recipe.canConvertBlock((BlockState)level.m_8055_(pos))) {
                continue;
            }
            return true;
        }
        return false;
    }

    public int convertBlocks(BoundingBox box, Level level) {
        return this.convertBlocks(box, level, (Predicate<TaintRecipe>)WorldTainting::lambda$convertBlocks$2);
    }

    public int convertBlocks(BoundingBox box, Level level, MobEffect effect) {
        return this.convertBlocks(box, level, (Predicate<TaintRecipe>)WorldTainting::lambda$convertBlocks$3 /* captured: effect */);
    }

    public int convertBlocks(BoundingBox box, Level level, Potion potion) {
        return this.convertBlocks(box, level, (Predicate<TaintRecipe>)WorldTainting::lambda$convertBlocks$4 /* captured: potion */);
    }

    public int convertBlocks(BoundingBox box, Level level, Predicate<TaintRecipe> canConvert) {
        MutableInt count = new MutableInt();
        BlockPos.m_121919_(box).forEach(WorldTainting::lambda$convertBlocks$5 /* captured: level, canConvert, count */);
        return count.getValue().intValue();
    }

    public boolean convertBlock(BlockPos pos, Level level) {
        Iterator var3 = ((Map<ResourceLocation, TaintRecipe>)(Map)WorldTainting.getInstance().getBlockTaintingRecipes()).values().iterator();
        while (true) {
            if (!var3.hasNext()) break;
            TaintRecipe recipe = (TaintRecipe)var3.next();
            BlockState state = level.m_8055_(pos);
            if (!recipe.canConvertBlock(state)) {
                continue;
            }
            BlockState replacement = recipe.replacement();
            Iterator var7 = recipe.propertiesToCopy().iterator();
            while (var7.hasNext()) {
                Property<?> property = (Property<?>)(Property)(Property)var7.next();
                replacement = WorldTainting.copyProperty((Property)property, state, replacement);
            }
            return level.m_7731_(pos, replacement, 3);
        }
        return false;
    }

    private static <T extends Comparable<T>> BlockState copyProperty(Property<T> property, BlockState from, BlockState to) {
        if (from.m_61138_(property)) {
            return (BlockState)to.m_61124_(property, from.m_61143_(property));
        }
        return to;
    }

    public boolean canConvertMob(Entity entity, boolean fromWitherSickness) {
        if (entity instanceof Mob) {
            MutableBoolean result = new MutableBoolean();
            ((Optional<MobConversion>)(Optional)this.getMobConversionFor((EntityType<?>)(EntityType)entity.m_6095_())).ifPresent(WorldTainting::lambda$canConvertMob$6 /* captured: result, fromWitherSickness */);
            return result.getValue().booleanValue();
        }
        return false;
    }

    public boolean convertMob(Mob mob, boolean fromWitherSickness) {
        EntityType<?> type = (EntityType<?>)(EntityType)mob.m_6095_();
        MutableBoolean result = new MutableBoolean();
        ((Optional<MobConversion>)(Optional)this.getMobConversionFor((EntityType<?>)(EntityType)(EntityType)type)).ifPresent(WorldTainting::lambda$convertMob$7 /* captured: fromWitherSickness, mob, type, result */);
        return result.getValue().booleanValue();
    }

    public static void copyExtraData(Mob from, Mob to) {
        to.f_20883_ = from.f_20883_;
        to.f_20885_ = from.f_20885_;
    }

    public static void initializeOrAddListeners(Consumer<PreparableReloadListener> addListener) {
        if (instance == null) {
            instance = new WorldTainting();
        }
        instance.addReloadListeners(addListener);
    }

    public static WorldTainting getInstance() {
        return (WorldTainting)Objects.requireNonNull(instance, "WorldTainting has not been initialized yet");
    }
}
