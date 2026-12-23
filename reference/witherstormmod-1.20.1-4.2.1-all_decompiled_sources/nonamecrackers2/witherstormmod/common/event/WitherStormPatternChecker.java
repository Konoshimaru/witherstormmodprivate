/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.event;

import java.util.Iterator;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.AdditionalHead;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

public class WitherStormPatternChecker {
    private static BlockPattern WITHER_STORM_PATTERN;

    @SubscribeEvent
    public static void checkForWitherStormPattern(BlockEvent.EntityPlaceEvent event) {
        if (event.getPlacedBlock().m_60713_(Blocks.f_50312_) || event.getPlacedBlock().m_60713_(Blocks.f_50313_)) {
            Level world = (Level)event.getLevel();
            if (event.getPos().m_123342_() >= world.m_141937_()) {
                if (world.m_46791_() != Difficulty.PEACEFUL) {
                    BlockPattern blockPattern = WitherStormPatternChecker.getOrCreateWitherStorm();
                    BlockPattern.BlockPatternMatch patternHelper = blockPattern.m_61184_(world, event.getPos());
                    if (patternHelper != null) {
                        int i = 0;
                        while (true) {
                            if (i >= blockPattern.m_61203_()) break;
                            for (int j = 0; j < blockPattern.m_61202_(); j++) {
                                BlockInWorld cachedBlockInfo = patternHelper.m_61229_(i, j, 0);
                                world.m_7731_((BlockPos)cachedBlockInfo.m_61176_(), (BlockState)Blocks.f_50016_.m_49966_(), 2);
                                world.m_46796_(2001, (BlockPos)cachedBlockInfo.m_61176_(), Block.m_49956_((BlockState)cachedBlockInfo.m_61168_()));
                            }
                            i++;
                        }
                        WitherStormEntity witherStorm = (WitherStormEntity)((EntityType)WitherStormModEntityTypes.WITHER_STORM.get()).m_20615_(world);
                        BlockPos blockPos = patternHelper.m_61229_(1, 2, 0).m_61176_();
                        Vec3 vector = new Vec3((double)blockPos.m_123341_() + 0.5, (double)blockPos.m_123342_() + 0.55, (double)blockPos.m_123343_() + 0.5);
                        float rotation = patternHelper.m_61233_().m_122435_();
                        witherStorm.m_7678_(vector.f_82479_, vector.f_82480_, vector.f_82481_, rotation, 0f);
                        witherStorm.f_20883_ = rotation;
                        Iterator var8 = witherStorm.getHeadManager().getOtherHeads().iterator();
                        while (true) {
                            if (!var8.hasNext()) break;
                            AdditionalHead head = (AdditionalHead)var8.next();
                            head.setHeadYRot(rotation);
                        }
                        witherStorm.makeInvulnerable();
                        witherStorm.m_5496_((SoundEvent)WitherStormModSoundEvents.COMMAND_BLOCK_ACTIVATES.get(), 4f, 1f);
                        var8 = world.m_45976_(ServerPlayer.class, witherStorm.m_20191_().m_82400_(50.0)).iterator();
                        while (true) {
                            if (!var8.hasNext()) break;
                            ServerPlayer player = (ServerPlayer)var8.next();
                            CriteriaTriggers.f_10580_.m_68256_(player, witherStorm);
                        }
                        int k = 0;
                        while (true) {
                            if (k >= blockPattern.m_61203_()) break;
                            for (int l = 0; l < blockPattern.m_61202_(); l++) {
                                world.m_6289_((BlockPos)patternHelper.m_61229_(k, l, 0).m_61176_(), Blocks.f_50016_);
                            }
                            k++;
                        }
                        world.m_7967_(witherStorm);
                    }
                }
            }
        }
    }

    private static BlockPattern getOrCreateWitherStorm() {
        if (WITHER_STORM_PATTERN == null) {
            String[] tmp0 = new String[3];
            tmp0[0] = "^^^";
            tmp0[1] = "#$#";
            tmp0[2] = "~#~";
            WITHER_STORM_PATTERN = BlockPatternBuilder.m_61243_().m_61247_(tmp0).m_61244_('#', WitherStormPatternChecker::lambda$getOrCreateWitherStorm$0).m_61244_('^', BlockInWorld.m_61169_(BlockStatePredicate.m_61287_(Blocks.f_50312_).or(BlockStatePredicate.m_61287_(Blocks.f_50313_)))).m_61244_('~', BlockInWorld.m_61169_(BlockBehaviour.BlockStateBase::m_60795_)).m_61244_('$', WitherStormPatternChecker::lambda$getOrCreateWitherStorm$1).m_61249_();
        }
        return WITHER_STORM_PATTERN;
    }
}
