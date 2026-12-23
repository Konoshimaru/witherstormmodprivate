/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.capability.WitherStormBowelsManager;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;

public class BowelsInstanceManager {
    private final WitherStormEntity storm;
    @Nullable
    private WitherStormBowelsManager.BowelsInstance instance;
    @Nullable
    private CommandBlockEntity commandBlock;

    public BowelsInstanceManager(WitherStormEntity storm) {
        this.storm = storm;
    }

    public void loadInstance() {
        ServerLevel bowels = WitherStormMod.bowels((ServerLevel)this.storm.m_9236_());
        bowels.getCapability(WitherStormModCapabilities.BOWELS_MANAGER).ifPresent(this::lambda$loadInstance$0 /* captured: bowels */);
    }

    public void tick() {
        if (this.instance != null) {
            if (this.instance.isCompleted()) {
                this.commandBlock = null;
                this.instance = null;
                this.loadInstance();
            }
            if (this.commandBlock == null) {
                if (this.instance.hasPreparedArena()) {
                    ServerLevel bowels = WitherStormMod.bowels((ServerLevel)this.storm.m_9236_());
                    UUID uuid = this.instance.getCommandBlockUUID();
                    if (uuid != null) {
                        Entity entity = bowels.m_8791_(this.instance.getCommandBlockUUID());
                        if (entity instanceof CommandBlockEntity) {
                            this.commandBlock = (CommandBlockEntity)entity;
                        }
                    }
                }
            }
        }
    }

    public @Nullable CommandBlockEntity getCommandBlock() {
        return this.commandBlock;
    }

    public @Nullable WitherStormBowelsManager.BowelsInstance getBowelsInstance() {
        return this.instance;
    }
}
