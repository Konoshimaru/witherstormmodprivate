/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.ForgeRegistries;

public class WitherSickened$Data {
    protected int conversionTime;
    protected UUID conversionStarter;
    @Nullable
    protected EntityType<?> original;
    @Nullable
    protected CompoundTag originalData;

    public final @Nullable String encodeOriginalId() {
        if (this.original != null) {
            EntityType<?> type = (EntityType<?>)(EntityType)this.original;
            ResourceLocation location = ForgeRegistries.ENTITY_TYPES.getKey((EntityType)type);
            return type.m_20584_() && location != null ? location.toString() : null;
        }
        return null;
    }

    public UUID getConversionStarter() {
        return this.conversionStarter;
    }

    public int getConversionTime() {
        return this.conversionTime;
    }

    public EntityType<?> getStoredOriginalType() {
        return (EntityType<?>)(EntityType)this.original;
    }

    protected @Nullable CompoundTag getOriginalData() {
        return this.originalData;
    }

    public void setOriginal(EntityType<?> originalType, CompoundTag originalData) {
        this.original = originalType;
        this.originalData = originalData;
    }
}
