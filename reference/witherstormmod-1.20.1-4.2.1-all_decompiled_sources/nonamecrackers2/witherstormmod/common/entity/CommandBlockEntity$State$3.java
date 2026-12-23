/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.packet.PlayerMotionMessage;
import nonamecrackers2.witherstormmod.common.packet.ShakeScreenMessage;

final class CommandBlockEntity$State$3
extends CommandBlockEntity.State {
    public void tick(CommandBlockEntity entity) {
        super.tick(entity);
        if (this.modeTickDelay() < entity.getStateTicks()) {
            entity.getMode().idleTick(entity);
        }
        if (!entity.m_9236_().f_46443_) {
            Player player = entity.getLuringPlayer();
            if (player != null && entity.searchablePlayersPredicate().m_26883_(12.0).m_26885_(entity, player) && entity.getStateTicks() < 240) {
                double speed = 0.025;
                Vec3 motion = entity.m_20182_().m_82546_(player.m_20182_()).m_82541_().m_82542_(speed, speed, speed);
                player.m_20334_(motion.f_82479_, player.m_20184_().f_82480_, motion.f_82481_);
                WitherStormModPacketHandlers.MAIN.send(PacketDistributor.PLAYER.with(CommandBlockEntity.State.3::lambda$tick$0 /* captured: player */), new PlayerMotionMessage(new Vec3(motion.f_82479_, player.m_20184_().f_82480_, motion.f_82481_)));
                if ((double)player.m_20270_(entity) < 3.0) {
                    entity.setLuringPlayer(null);
                    entity.nextState();
                }
                for (int i = 0; i < 4; i++) {
                    double x = player.m_20185_() + CommandBlockEntity.access$200(entity).m_188583_() * player.m_20191_().m_82362_() * 0.4;
                    double y = player.m_20191_().m_82399_().m_7098_() + CommandBlockEntity.access$300(entity).m_188583_() * player.m_20191_().m_82376_() * 0.4;
                    double z = player.m_20189_() + CommandBlockEntity.access$400(entity).m_188583_() * player.m_20191_().m_82385_() * 0.4;
                    Vec3 delta = entity.m_20299_(1f).m_82492_(x, y, z).m_82541_().m_82490_(0.1);
                    entity.m_9236_().m_7106_((ParticleOptions)WitherStormModParticleTypes.COMMAND_BLOCK.get(), x, y, z, delta.m_7096_(), delta.m_7098_(), delta.m_7094_());
                }
            } else {
                entity.nextState();
            }
        }
    }

    public void init(CommandBlockEntity entity) {
        super.init(entity);
        entity.m_9236_().m_5594_(null, (BlockPos)entity.m_20183_(), (SoundEvent)WitherStormModSoundEvents.COMMAND_BLOCK_ACTIVATES.get(), SoundSource.HOSTILE, 5f, 1f);
        entity.m_9236_().m_5594_(null, (BlockPos)entity.m_20183_(), (SoundEvent)WitherStormModSoundEvents.TREMBLE.get(), SoundSource.AMBIENT, 10f, 1f);
        if (!entity.m_9236_().f_46443_) {
            ShakeScreenMessage message = new ShakeScreenMessage(40f, 5f);
            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.TRACKING_ENTITY.with(CommandBlockEntity.State.3::lambda$init$1 /* captured: entity */), message);
        }
        for (int i = 0; i < 10; i++) {
            entity.m_9236_().m_7106_((ParticleOptions)WitherStormModParticleTypes.COMMAND_BLOCK.get(), entity.m_20185_(), entity.m_20188_(), entity.m_20189_(), CommandBlockEntity.access$500(entity).m_188583_() * 0.5, CommandBlockEntity.access$600(entity).m_188583_() * 0.5, CommandBlockEntity.access$700(entity).m_188583_() * 0.5);
        }
    }

    public boolean shouldShowOwnerBossBar() {
        return true;
    }

    public int modeTickDelay() {
        return 40;
    }
}
