/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import java.util.Iterator;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.PlayDeadManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.WitherStormHead;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.packet.RemoveSoundLoopMessage;
import nonamecrackers2.witherstormmod.common.util.DebrisCluster;

public enum PlayDeadManager$State {
    public static final PlayDeadManager.State NORMAL_BEHAVIOR = new PlayDeadManager.State.1("NORMAL_BEHAVIOR", 0);
    public static final PlayDeadManager.State FALLING = new PlayDeadManager.State.2("FALLING", 1);
    public static final PlayDeadManager.State PLAYING_DEAD = new PlayDeadManager.State.3("PLAYING_DEAD", 2);
    public static final PlayDeadManager.State REVIVING = new PlayDeadManager.State.4("REVIVING", 3);
    private static final /* synthetic */ PlayDeadManager.State[] $VALUES;

    public static PlayDeadManager.State[] values() {
        return (PlayDeadManager.State[])$VALUES.clone();
    }

    public static PlayDeadManager.State valueOf(String name) {
        return (PlayDeadManager.State)Enum.valueOf(PlayDeadManager.State.class, name);
    }

    private PlayDeadManager$State() {
    }

    public void tick(Level world, WitherStormEntity entity, PlayDeadManager manager) {
        block292: {
            manager.ticksSinceInitO = manager.ticksSinceInit;
            manager.ticksSinceInit = manager.ticksSinceInit + 1;
            if (!this.disablesAi()) {
                manager.revivalTicks = manager.revivalTicks + 1;
            }
            if (this.isPastInterval(world, entity, manager)) {
                manager.nextState();
            }
            if (this.disablesAi()) {
                if (manager.ticksSinceInit % 5 != 0) break block292;
                int size = Math.max(10, entity.m_217043_().m_188503_(15));
                int i = 0;
                while (true) {
                    if (i >= size) break;
                    Iterator var6 = entity.getDebrisClusters().iterator();
                    while (true) {
                        if (!var6.hasNext()) break;
                        DebrisCluster cluster = (DebrisCluster)var6.next();
                        if (cluster.isDisabled()) {
                            continue;
                        }
                        cluster.setDisabled(!(entity.m_217043_().m_188503_(entity.getDebrisClusters().size()) != 0));
                        continue;
                    }
                    i++;
                    continue;
                }
            } else {
                if (manager.ticksSinceInit % 10 != 0) break block292;
                int size = Math.max(10, entity.m_217043_().m_188503_(15));
                int i = 0;
                while (true) {
                    if (i >= size) break;
                    Iterator var6 = entity.getDebrisClusters().iterator();
                    while (true) {
                        if (!var6.hasNext()) break;
                        DebrisCluster cluster = (DebrisCluster)var6.next();
                        if (!cluster.isDisabled()) {
                            continue;
                        }
                        if (entity.m_217043_().m_188503_(entity.getDebrisClusters().size()) != 0) {
                            continue;
                        }
                        cluster.setDisabled(false);
                        continue;
                    }
                    i++;
                    continue;
                }
            }
        }
    }

    public void init(Level world, WitherStormEntity entity, PlayDeadManager manager) {
        manager.ticksSinceInit = 0;
        manager.ticksSinceInitO = 0;
        if (this.disablesAi()) {
            manager.revivalTicks = 0;
            manager.setRecentlyRevived(false);
        }
        if (!world.f_46443_) {
            if (this.disablesAi()) {
                entity.getTrackedEntities().clearAndMakeAllFall();
                if (entity.shouldPlaySoundLoop) {
                    RemoveSoundLoopMessage message = new RemoveSoundLoopMessage(entity);
                    WitherStormModPacketHandlers.MAIN.send(PacketDistributor.DIMENSION.with(PlayDeadManager.State::lambda$init$0 /* captured: world */), message);
                }
            } else {
                Iterator var4 = entity.getHeadManager().getHeads().iterator();
                while (true) {
                    if (!var4.hasNext()) break;
                    WitherStormHead head = (WitherStormHead)var4.next();
                    head.doRoar(entity.m_217043_().m_188499_());
                }
            }
            entity.getBossInfo().ifPresent(this::lambda$init$1);
        }
        entity.m_6210_();
    }

    public void finish(Level world, WitherStormEntity entity, PlayDeadManager manager, PlayDeadManager.State next) {
    }

    public boolean disablesAi() {
        return false;
    }

    public boolean isPastInterval(Level world, WitherStormEntity entity, PlayDeadManager manager) {
        return false;
    }

    public void sendAdditionalPackets(Level world, WitherStormEntity entity, PlayDeadManager manager) {
    }

    private static /* synthetic */ PlayDeadManager.State[] $values() {
        PlayDeadManager.State[] tmp0 = new PlayDeadManager.State[4];
        tmp0[0] = NORMAL_BEHAVIOR;
        tmp0[1] = FALLING;
        tmp0[2] = PLAYING_DEAD;
        tmp0[3] = REVIVING;
        return tmp0;
    }

    static {
        $VALUES = PlayDeadManager.State.$values();
    }
}
