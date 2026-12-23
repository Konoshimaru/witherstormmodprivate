/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.util.StructureAnimationHelper;

public enum CommandBlockEntity$Mode {
    public static final CommandBlockEntity.Mode NONE = new CommandBlockEntity.Mode("NONE", 0);
    public static final CommandBlockEntity.Mode RIBS = new CommandBlockEntity.Mode.1("RIBS", 1);
    public static final CommandBlockEntity.Mode TENTACLES = new CommandBlockEntity.Mode.2("TENTACLES", 2);
    private static final /* synthetic */ CommandBlockEntity.Mode[] $VALUES;

    public static CommandBlockEntity.Mode[] values() {
        return (CommandBlockEntity.Mode[])$VALUES.clone();
    }

    public static CommandBlockEntity.Mode valueOf(String name) {
        return (CommandBlockEntity.Mode)Enum.valueOf(CommandBlockEntity.Mode.class, name);
    }

    private CommandBlockEntity$Mode() {
    }

    public void tick(CommandBlockEntity entity, CommandBlockEntity.State state) {
        entity.modeAnim = entity.modeAnim + 1;
        if (!entity.m_9236_().f_46443_ && entity.f_19797_ % 120 == 0) {
            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.TRACKING_ENTITY.with(CommandBlockEntity.Mode::lambda$tick$0 /* captured: entity */), new CommandBlockEntity.ModeAnimationMessage(entity.m_19879_(), entity.modeAnim));
        }
    }

    public void idleTick(CommandBlockEntity entity) {
    }

    public void playingDeadTick(CommandBlockEntity entity) {
    }

    public void protectTick(CommandBlockEntity entity) {
    }

    public void init(CommandBlockEntity entity, CommandBlockEntity.State state) {
        entity.modeAnim = 0;
        if (!entity.m_9236_().f_46443_) {
            if (entity.isAddedToWorld()) {
                if (this == TENTACLES) {
                    entity.tentacleStructure.readdTentacles();
                } else {
                    entity.tentacleStructure.removeTentacles();
                }
            }
        }
    }

    public List<StructureAnimationHelper> getStructure(CommandBlockEntity entity) {
        return (List<StructureAnimationHelper>)(List)Lists.newArrayList();
    }

    public void playMovementSound(CommandBlockEntity entity) {
    }

    private static /* synthetic */ CommandBlockEntity.Mode[] $values() {
        CommandBlockEntity.Mode[] tmp0 = new CommandBlockEntity.Mode[3];
        tmp0[0] = NONE;
        tmp0[1] = RIBS;
        tmp0[2] = TENTACLES;
        return tmp0;
    }

    static {
        $VALUES = CommandBlockEntity.Mode.$values();
    }
}
