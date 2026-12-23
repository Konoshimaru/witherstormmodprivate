/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import java.util.Objects;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.TentacleEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.util.TentacleOffsets;

public class CommandBlockEntity$TentacleManager {
    private static final UUID KNOCKBACK_MODIFIER;
    private final CommandBlockEntity entity;
    public final int tentacles;
    public TentacleEntity[] tentacleStructure;
    private final UUID[] savedTentacleStructure;
    private final TentacleOffsets[] offsets;
    static final /* synthetic */ boolean $assertionsDisabled;

    public CommandBlockEntity$TentacleManager(CommandBlockEntity entity, int amount, TentacleOffsets[] offsets) {
        this.entity = entity;
        this.tentacles = amount;
        this.tentacleStructure = new TentacleEntity[this.tentacles];
        this.savedTentacleStructure = new UUID[this.tentacles];
        this.offsets = offsets;
    }

    public void createTentacles() {
        for (int i = 0; i < this.tentacleStructure.length; i++) {
            this.createTentacle(i);
        }
    }

    private void createTentacle(int index) {
        if (this.tentacleStructure[index] == null || !this.tentacleStructure[index].m_6084_()) {
            TentacleEntity tentacle = (TentacleEntity)((EntityType)WitherStormModEntityTypes.TENTACLE.get()).m_20615_(this.entity.m_9236_());
            this.getOffsetsForTentacle(index).apply(this.entity, tentacle);
            if (!($assertionsDisabled) && (!(tentacle != null))) {
                throw new AssertionError();
            }
            tentacle.setDormant(true);
            tentacle.lerpCurlTo(0f, 0f, 1);
            tentacle.m_20331_(true);
            tentacle.m_20242_(true);
            tentacle.setAnimationOffset(CommandBlockEntity.access$1100(this.entity).m_188503_(35) * 10000);
            tentacle.setCanStrangle(false);
            ((AttributeInstance)Objects.requireNonNull(tentacle.m_21051_(Attributes.f_22282_))).m_22125_(new AttributeModifier(KNOCKBACK_MODIFIER, "Command block's tentacles knockback modifier", 5.0, AttributeModifier.Operation.ADDITION));
            this.tentacleStructure[index] = tentacle;
        }
    }

    public void removeTentacles() {
        TentacleEntity[] var1 = this.tentacleStructure;
        int var2 = var1.length;
        int var3 = 0;
        while (var3 < var2) {
            TentacleEntity tentacle = var1[var3];
            if (tentacle == null) {
                var3++;
                continue;
            }
            if (!tentacle.m_6084_()) {
                var3++;
                continue;
            }
            tentacle.m_146870_();
            var3++;
        }
    }

    public void readdTentacles() {
        this.createTentacles();
        this.addTentacles();
    }

    public void addTentacles() {
        if (this.entity.isAddedToWorld()) {
            if (this.entity.m_6084_()) {
                for (int i = 0; i < this.tentacleStructure.length; i++) {
                    this.addTentacle(i);
                }
            }
        }
    }

    private void addTentacle(int index) {
        TentacleEntity tentacle = this.tentacleStructure[index];
        if (tentacle != null && !tentacle.isAddedToWorld() && tentacle.m_6084_()) {
            this.getOffsetsForTentacle(index).apply(this.entity, tentacle);
            this.entity.m_9236_().m_7967_(tentacle);
        }
    }

    public void updateTentacles() {
        int i = 0;
        while (i < this.tentacleStructure.length) {
            TentacleEntity tentacle = this.tentacleStructure[i];
            if (tentacle == null) {
                i++;
                continue;
            }
            if (!tentacle.m_6084_()) {
                i++;
                continue;
            }
            this.getOffsetsForTentacle(i).apply(this.entity, tentacle);
            i++;
        }
    }

    public void killTentacles() {
        TentacleEntity[] var1 = this.tentacleStructure;
        int var2 = var1.length;
        int var3 = 0;
        while (var3 < var2) {
            TentacleEntity tentacle = var1[var3];
            if (tentacle == null) {
                var3++;
                continue;
            }
            tentacle.m_6074_();
            var3++;
        }
    }

    public void findTentacles(ServerLevel world) {
        int i = 0;
        while (i < this.savedTentacleStructure.length) {
            UUID uuid = this.savedTentacleStructure[i];
            TentacleEntity preexisting = this.tentacleStructure[i];
            if (uuid == null || preexisting == null || preexisting.m_20148_().equals(uuid)) {
                if (preexisting != null) {
                    i++;
                    continue;
                }
            }
            if (!($assertionsDisabled) && (!(uuid != null))) {
                throw new AssertionError();
            }
            Entity entity = world.m_8791_(uuid);
            if (!(entity instanceof TentacleEntity)) {
                i++;
                continue;
            }
            TentacleEntity found = (TentacleEntity)entity;
            if (preexisting != null) {
                preexisting.m_146870_();
            }
            this.tentacleStructure[i] = found;
            this.savedTentacleStructure[i] = null;
            i++;
        }
    }

    public TentacleOffsets getOffsetsForTentacle(int index) {
        return this.offsets[index];
    }

    public void addSaveData(CompoundTag compound) {
        ListTag list = new ListTag();
        for (TentacleEntity tentacle : this.tentacleStructure) {
            CompoundTag tentacleCompound = new CompoundTag();
            if (tentacle != null) {
                tentacleCompound.m_128362_("UUID", (UUID)tentacle.m_20148_());
            }
            list.add(tentacleCompound);
        }
        compound.m_128365_("Tentacles", list);
    }

    public void readSaveData(CompoundTag compound) {
        ListTag list = compound.m_128437_("Tentacles", 10);
        int i = 0;
        while (i < this.tentacleStructure.length) {
            CompoundTag tentacleCompound = list.m_128728_(i);
            if (!tentacleCompound.m_128441_("UUID")) {
                i++;
                continue;
            }
            if (this.savedTentacleStructure[i] != null) {
                i++;
                continue;
            }
            this.savedTentacleStructure[i] = tentacleCompound.m_128342_("UUID");
            i++;
        }
    }

    static {
        $assertionsDisabled = !CommandBlockEntity.class.desiredAssertionStatus();
        KNOCKBACK_MODIFIER = UUID.fromString("72aeccbe-cdfe-41c9-9d21-261f29f6da60");
    }
}
