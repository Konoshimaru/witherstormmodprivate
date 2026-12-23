/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.symbiont;

public class PulseSpell
extends nonamecrackers2.witherstormmod.api.common.ai.symbiont.SymbiontSpell {
    public static final java.util.function.Predicate<net.minecraft.world.level.block.state.BlockState> CAN_BE_THROWN = (java.util.function.Predicate<net.minecraft.world.level.block.state.BlockState>)(java.util.function.Predicate)nonamecrackers2.witherstormmod.common.predicate.BlockPredicateBuilder.and().isNotAir().isNotAFluid().isNotTag(nonamecrackers2.witherstormmod.common.tags.WitherStormModBlockTags.TAINTED_BLOCKS).isNotTag(nonamecrackers2.witherstormmod.common.tags.WitherStormModBlockTags.WITHER_STORM_BLOCK_BLACKLIST).isNotTag(nonamecrackers2.witherstormmod.common.tags.WitherStormModBlockTags.SMALL_CLUSTER_BLACKLIST).isNotTag(net.minecraft.tags.BlockTags.f_278394_).isNotTag(net.minecraft.tags.BlockTags.f_13079_).isNotTag(nonamecrackers2.witherstormmod.common.tags.WitherStormModBlockTags.RED_SUPPORT_BASE).isNotTag(nonamecrackers2.witherstormmod.common.tags.WitherStormModBlockTags.GREEN_SUPPORT_BASE).isNotTag(nonamecrackers2.witherstormmod.common.tags.WitherStormModBlockTags.AQUA_SUPPORT_BASE).isNotTag(nonamecrackers2.witherstormmod.common.tags.WitherStormModBlockTags.GRAY_SUPPORT_BASE).isNotTag(nonamecrackers2.witherstormmod.common.tags.WitherStormModBlockTags.WITHERED_BEACON_BASE).build();

    public PulseSpell(nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity symbiont, nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType type) {
        super(symbiont, type);
    }

    public void start(net.minecraft.world.entity.LivingEntity target) {
    }

    public void cast(net.minecraft.world.entity.LivingEntity target) {
        java.util.List<net.minecraft.world.entity.LivingEntity> nearbyEntities = (java.util.List<net.minecraft.world.entity.LivingEntity>)(java.util.List)this.entity.getNearbyTargets(nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.PULSE_PREDICATE).toList();
        java.util.List<net.minecraft.core.BlockPos> nearbyBlocks = (java.util.List<net.minecraft.core.BlockPos>)(java.util.List)this.getNearbyBlocks();
        this.entity.m_5496_((net.minecraft.sounds.SoundEvent)nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents.COMMAND_BLOCK_ACTIVATES.get(), 4f, 2f);
        Iterator var4 = nearbyBlocks.iterator();
        while (true) {
            if (!var4.hasNext()) break;
            net.minecraft.core.BlockPos pos = (net.minecraft.core.BlockPos)var4.next();
            nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity cluster = (nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity)((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.BLOCK_CLUSTER.get()).m_20615_(this.entity.m_9236_());
            if (cluster == null) {
                continue;
            }
            cluster.populateWithRadius(pos, 1f, nonamecrackers2.witherstormmod.common.entity.ai.symbiont.PulseSpell::lambda$cast$0);
            cluster.setTime(100);
            cluster.setShouldCrumble(false);
            int rotationDelta = this.entity.m_217043_().m_188503_(129) - 64;
            cluster.setRotationDelta(new net.minecraft.world.phys.Vec2((float)rotationDelta * 0.0625f, (float)rotationDelta * 0.0625f));
            cluster.m_20242_(false);
            cluster.setPhysics(true);
            double deltaX = (double)(pos.m_123341_() + this.entity.m_217043_().m_188503_(4)) - this.entity.m_20185_();
            double deltaY = (double)(pos.m_123342_() + this.entity.m_217043_().m_188503_(4)) - this.entity.m_20186_();
            double deltaZ = (double)(pos.m_123343_() + this.entity.m_217043_().m_188503_(4)) - this.entity.m_20189_();
            net.minecraft.world.phys.Vec3 deltaMovement = new net.minecraft.world.phys.Vec3(deltaX, deltaY, deltaZ).m_82541_().m_82490_(2.0);
            cluster.m_20256_(deltaMovement);
            this.entity.m_9236_().m_7967_(cluster);
        }
        var4 = nearbyEntities.iterator();
        while (true) {
            if (!var4.hasNext()) break;
            net.minecraft.world.entity.Entity entity = (net.minecraft.world.entity.Entity)var4.next();
            if (!entity.m_6084_()) {
                continue;
            }
            if (entity == this.entity) {
                continue;
            }
            double deltaX = entity.m_20185_() - this.entity.m_20185_();
            double deltaY = entity.m_20186_() + 1.0 - this.entity.m_20186_();
            double deltaZ = entity.m_20189_() - this.entity.m_20189_();
            net.minecraft.world.phys.Vec3 deltaMovement = new net.minecraft.world.phys.Vec3(deltaX, deltaY, deltaZ).m_82541_().m_82490_(3.0);
            entity.m_20256_(deltaMovement);
            if (!(entity instanceof net.minecraft.server.level.ServerPlayer)) {
                continue;
            }
            nonamecrackers2.witherstormmod.common.packet.PlayerMotionMessage message = new nonamecrackers2.witherstormmod.common.packet.PlayerMotionMessage(deltaMovement);
            nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers.MAIN.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(nonamecrackers2.witherstormmod.common.entity.ai.symbiont.PulseSpell::lambda$cast$1 /* captured: entity */), message);
        }
    }

    public void doCasting(net.minecraft.world.entity.LivingEntity target) {
        java.util.List<net.minecraft.world.entity.LivingEntity> nearbyEntities = (java.util.List<net.minecraft.world.entity.LivingEntity>)(java.util.List)this.entity.getNearbyTargets(nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.PULSE_PREDICATE).toList();
        net.minecraft.world.phys.Vec3 entityDelta = this.entity.m_20299_(1f).m_82520_(this.entity.m_20185_(), this.entity.m_20188_(), this.entity.m_20189_()).m_82541_().m_82542_(0.1, 0.1, 0.1);
        ((net.minecraft.server.level.ServerLevel)this.entity.m_9236_()).m_8767_((net.minecraft.core.particles.SimpleParticleType)nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes.COMMAND_BLOCK.get(), this.entity.m_20185_(), this.entity.m_20188_(), this.entity.m_20189_(), 3, entityDelta.m_7096_(), entityDelta.m_7098_(), entityDelta.m_7094_(), 1.0);
        Iterator var4 = nearbyEntities.iterator();
        while (true) {
            if (!var4.hasNext()) break;
            net.minecraft.world.entity.Entity entity = (net.minecraft.world.entity.Entity)var4.next();
            double x = entity.m_20185_() + this.entity.m_217043_().m_188583_() * 1.0;
            double y = entity.m_20188_() + this.entity.m_217043_().m_188583_() * 1.0;
            double z = entity.m_20189_() + this.entity.m_217043_().m_188583_() * 1.0;
            net.minecraft.world.phys.Vec3 delta = entity.m_20299_(1f).m_82492_(x, y, z).m_82541_().m_82542_(0.1, 0.1, 0.1);
            ((net.minecraft.server.level.ServerLevel)this.entity.m_9236_()).m_8767_((net.minecraft.core.particles.SimpleParticleType)nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes.COMMAND_BLOCK.get(), x, y, z, 0, delta.m_7096_(), delta.m_7098_(), delta.m_7094_(), 1.0);
        }
        if (this.entity.f_19797_ % java.lang.Math.max(2, 16) == 0) {
            this.entity.m_5496_((net.minecraft.sounds.SoundEvent)nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents.COMMAND_BLOCK_ACTIVATES.get(), 4f, 0.75f);
        }
    }

    private java.util.List<net.minecraft.core.BlockPos> getNearbyBlocks() {
        java.util.List<net.minecraft.core.BlockPos> nearbyBlocks = new java.util.ArrayList();
        net.minecraft.core.BlockPos entityPos = this.entity.m_20183_();
        int horizontalRange = 16;
        int verticalRange = 8;
        int maxCount = 1024;
        int blockCount = 0;
        int x = -horizontalRange;
        while (x <= horizontalRange) {
            int y = -verticalRange;
            while (y <= verticalRange) {
                int z = -horizontalRange;
                while (z <= horizontalRange) {
                    net.minecraft.core.BlockPos searchPos = entityPos.m_7918_(x, y, z);
                    if (blockCount >= maxCount) break;
                    if (!CAN_BE_THROWN.test(this.entity.m_9236_().m_8055_(searchPos))) {
                        z++;
                        continue;
                    }
                    nearbyBlocks.add(searchPos);
                    blockCount++;
                    z++;
                }
                y++;
            }
            x++;
        }
        return (java.util.List<net.minecraft.core.BlockPos>)(java.util.List)nearbyBlocks;
    }

    public int getDelay(net.minecraft.util.RandomSource random, float modifier) {
        return java.lang.Math.max(480, random.m_188503_(600)) - net.minecraft.util.Mth.m_14143_(modifier) * 10;
    }
}
