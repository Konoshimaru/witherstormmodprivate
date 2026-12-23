package nonamecrackers2.witherstormmod.common.entity;

import com.mojang.serialization.Dynamic;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerDataHolder;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Zombie-based Sickened Villager retaining the original villager identity and trade state. */
public class SickenedVillager extends SickenedZombie implements VillagerDataHolder {
   private static final Logger LOGGER = LoggerFactory.getLogger(SickenedVillager.class);
   private static final EntityDataAccessor<VillagerData> VILLAGER_DATA =
      SynchedEntityData.defineId(SickenedVillager.class, EntityDataSerializers.VILLAGER_DATA);

   private Tag gossips;
   private CompoundTag tradeOffers;
   private int villagerXp;

   public SickenedVillager(EntityType<? extends SickenedVillager> type, Level level) {
      super(type, level);
   }

   public static AttributeSupplier.Builder createSickenedAttributes() {
      return SickenedZombie.createSickenedAttributes();
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(VILLAGER_DATA,
         new VillagerData(VillagerType.PLAINS, VillagerProfession.NONE, 1));
   }

   @Override
   public VillagerData getVillagerData() {
      return this.entityData.get(VILLAGER_DATA);
   }

   @Override
   public void setVillagerData(VillagerData data) {
      VillagerData previous = this.getVillagerData();
      if (previous.getProfession() != data.getProfession()) {
         this.tradeOffers = null;
      }
      this.entityData.set(VILLAGER_DATA, data);
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      VillagerData.CODEC.encodeStart(NbtOps.INSTANCE, this.getVillagerData())
         .resultOrPartial(LOGGER::error)
         .ifPresent(tag -> compound.put("VillagerData", tag));
      if (this.tradeOffers != null) {
         compound.put("Offers", this.tradeOffers.copy());
      }
      if (this.gossips != null) {
         compound.put("Gossips", this.gossips.copy());
      }
      compound.putInt("Xp", this.villagerXp);
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("VillagerData")) {
         VillagerData.CODEC.parse(new Dynamic<>(NbtOps.INSTANCE, compound.get("VillagerData")))
            .resultOrPartial(LOGGER::error).ifPresent(this::setVillagerData);
      }
      this.tradeOffers = compound.contains("Offers") ? compound.getCompound("Offers").copy() : null;
      this.gossips = compound.contains("Gossips") ? compound.get("Gossips").copy() : null;
      this.villagerXp = compound.getInt("Xp");
   }

   /** Copies the original villager-only payload captured before infection conversion. */
   public void readOriginalVillagerData(CompoundTag original) {
      if (original.contains("VillagerData")) {
         VillagerData.CODEC.parse(new Dynamic<>(NbtOps.INSTANCE, original.get("VillagerData")))
            .resultOrPartial(LOGGER::error).ifPresent(this::setVillagerData);
      }
      this.tradeOffers = original.contains("Offers") ? original.getCompound("Offers").copy() : null;
      this.gossips = original.contains("Gossips") ? original.get("Gossips").copy() : null;
      this.villagerXp = original.getInt("Xp");
   }

   public Tag getStoredGossips() {
      return this.gossips == null ? null : this.gossips.copy();
   }

   public CompoundTag getStoredTradeOffers() {
      return this.tradeOffers == null ? null : this.tradeOffers.copy();
   }

   public int getStoredVillagerXp() {
      return this.villagerXp;
   }

   @Override
   public boolean removeWhenFarAway(double distance) {
      return !this.isConverting() && this.villagerXp == 0;
   }

   /** The original renderer shakes the zombie-villager body during the cure timer. */
   public boolean isConverting() {
      return this.getPersistentData().contains("witherstormmod_cure_time");
   }
}
