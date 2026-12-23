/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;

public enum CommandBlockEntity$State {
    public static final CommandBlockEntity.State IDLE = new CommandBlockEntity.State.1("IDLE", 0);
    public static final CommandBlockEntity.State PLAYING_DEAD = new CommandBlockEntity.State.2("PLAYING_DEAD", 1);
    public static final CommandBlockEntity.State LURING = new CommandBlockEntity.State.3("LURING", 2);
    public static final CommandBlockEntity.State REACTIVATING = new CommandBlockEntity.State.4("REACTIVATING", 3);
    public static final CommandBlockEntity.State BOSSFIGHT = new CommandBlockEntity.State.5("BOSSFIGHT", 4);
    private static final /* synthetic */ CommandBlockEntity.State[] $VALUES;

    public static CommandBlockEntity.State[] values() {
        return (CommandBlockEntity.State[])$VALUES.clone();
    }

    public static CommandBlockEntity.State valueOf(String name) {
        return (CommandBlockEntity.State)Enum.valueOf(CommandBlockEntity.State.class, name);
    }

    private CommandBlockEntity$State() {
    }

    public void tick(CommandBlockEntity entity) {
        entity.getMode().tick(entity, (CommandBlockEntity.State)entity.getState());
        entity.stateTicks = entity.stateTicks + 1;
        if (this != PLAYING_DEAD) {
            for (int i = 0; i < 5; i++) {
                double x = entity.m_20185_() + CommandBlockEntity.access$800(entity).m_188583_();
                double y = entity.m_20188_() + CommandBlockEntity.access$900(entity).m_188583_();
                double z = entity.m_20189_() + CommandBlockEntity.access$1000(entity).m_188583_();
                float particleSpeed = (entity.m_21233_() - entity.m_21223_()) / entity.m_21233_() + 1f;
                Vec3 delta = entity.m_20299_(1f).m_82492_(x, y, z).m_82541_().m_82490_(0.1 * (double)particleSpeed);
                entity.m_9236_().m_7106_((ParticleOptions)WitherStormModParticleTypes.COMMAND_BLOCK.get(), x, y, z, delta.m_7096_(), delta.m_7098_(), delta.m_7094_());
            }
        }
    }

    public void init(CommandBlockEntity entity) {
        entity.stateTicks = 0;
        entity.getMode().init(entity, (CommandBlockEntity.State)entity.getState());
        entity.setProtectionYOffset(0f);
        if (entity.getOwner() != null) {
            this.initWithOwner((WitherStormEntity)entity.getOwner(), entity);
        }
        entity.bossInfo.m_8321_(false);
    }

    public int modeTickDelay() {
        return 0;
    }

    public boolean shouldShowOwnerBossBar() {
        return false;
    }

    public void initWithOwner(WitherStormEntity owner, CommandBlockEntity entity) {
        if (owner.m_6084_()) {
            if (this.shouldShowOwnerBossBar()) {
                owner.getBossInfo().ifPresent(CommandBlockEntity.State::lambda$initWithOwner$0);
            } else {
                owner.getBossInfo().ifPresent(CommandBlockEntity.State::lambda$initWithOwner$1 /* captured: owner */);
            }
        }
    }

    private static /* synthetic */ CommandBlockEntity.State[] $values() {
        CommandBlockEntity.State[] tmp0 = new CommandBlockEntity.State[5];
        tmp0[0] = IDLE;
        tmp0[1] = PLAYING_DEAD;
        tmp0[2] = LURING;
        tmp0[3] = REACTIVATING;
        tmp0[4] = BOSSFIGHT;
        return tmp0;
    }

    static {
        $VALUES = CommandBlockEntity.State.$values();
    }
}
