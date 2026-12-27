/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerDataHolder;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.common.BasicItemListing;
import nonamecrackers2.witherstormmod.common.entity.SickenedZombie;
import nonamecrackers2.witherstormmod.common.entity.WitherSickened;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import nonamecrackers2.witherstormmod.mixin.IMixinZombieVillager;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;

public class SickenedVillager
extends SickenedZombie
implements VillagerDataHolder {
    public static final Map<VillagerProfession, VillagerTrades.ItemListing[]> SICKENED_TRADES = (Map)Util.m_137469_(Maps.newHashMap(), SickenedVillager::lambda$static$0);
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final EntityDataAccessor<VillagerData> VILLAGER_DATA = (EntityDataAccessor<VillagerData>)(EntityDataAccessor)SynchedEntityData.m_135353_(SickenedVillager.class, EntityDataSerializers.f_135043_);
    @Nullable
    private Tag gossips;
    private CompoundTag tradeOffers;
    private int villagerXp;
    private final SickenedData data = new SickenedData();

    public SickenedVillager(EntityType<? extends SickenedVillager> type, Level world) {
        super(type, world);
        BuiltInRegistries.f_256735_.m_213642_(this.f_19796_).ifPresent(this::lambda$new$1);
    }

    private static VillagerTrades.ItemListing[] makeDefaultWitheredItems() {
        VillagerTrades.ItemListing[] tmp0 = new VillagerTrades.ItemListing[3];
        tmp0[0] = new BasicItemListing(1, new ItemStack((ItemLike)WitherStormModItems.WITHERED_FLESH.get()), 16, 5);
        tmp0[1] = new BasicItemListing(1, new ItemStack((ItemLike)WitherStormModItems.WITHERED_BONE.get()), 16, 5);
        tmp0[2] = new BasicItemListing(1, new ItemStack((ItemLike)WitherStormModItems.WITHERED_SPIDER_EYE.get()), 16, 5);
        return tmp0;
    }

    private static VillagerTrades.ItemListing[] makeDefaultWitheredItems(VillagerTrades.ItemListing ... and) {
        return (VillagerTrades.ItemListing[])ArrayUtils.addAll(SickenedVillager.makeDefaultWitheredItems(), and);
    }

    private static VillagerTrades.ItemListing[] makeDefaultMobStatues() {
        VillagerTrades.ItemListing[] tmp0 = new VillagerTrades.ItemListing[6];
        tmp0[0] = new BasicItemListing(2, new ItemStack((ItemLike)WitherStormModItems.TAINTED_ZOMBIE_SITTING.get()), 12, 20);
        tmp0[1] = new BasicItemListing(2, new ItemStack((ItemLike)WitherStormModItems.TAINTED_ZOMBIE_WALL.get()), 12, 20);
        tmp0[2] = new BasicItemListing(2, new ItemStack((ItemLike)WitherStormModItems.TAINTED_ZOMBIE_LYING.get()), 12, 20);
        tmp0[3] = new BasicItemListing(2, new ItemStack((ItemLike)WitherStormModItems.TAINTED_BONE_PILE.get()), 12, 20);
        tmp0[4] = new BasicItemListing(2, new ItemStack((ItemLike)WitherStormModItems.TAINTED_SKELETON_WALL.get()), 12, 20);
        tmp0[5] = new BasicItemListing(2, new ItemStack((ItemLike)WitherStormModItems.TAINTED_SKULL_CEILING.get()), 12, 20);
        return tmp0;
    }

    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(VILLAGER_DATA, new VillagerData(VillagerType.f_35821_, VillagerProfession.f_35585_, 1));
    }

    public void m_7380_(CompoundTag compound) {
        super.m_7380_(compound);
        Objects.requireNonNull(LOGGER);
        VillagerData.f_35550_.encodeStart(NbtOps.f_128958_, this.m_7141_()).resultOrPartial(LOGGER::error).ifPresent(SickenedVillager::lambda$addAdditionalSaveData$2 /* captured: compound */);
        if (this.tradeOffers != null) {
            compound.m_128365_("Offers", this.tradeOffers);
        }
        if (this.gossips != null) {
            compound.m_128365_("Gossips", this.gossips);
        }
        compound.m_128405_("Xp", this.villagerXp);
    }

    public void m_7378_(CompoundTag compound) {
        super.m_7378_(compound);
        if (compound.m_128425_("VillagerData", 10)) {
            DataResult<VillagerData> result = (DataResult<VillagerData>)(DataResult)VillagerData.f_35550_.parse(new Dynamic(NbtOps.f_128958_, compound.m_128423_("VillagerData")));
            Objects.requireNonNull(LOGGER);
            result.resultOrPartial(LOGGER::error).ifPresent(this::m_34375_);
        }
        if (compound.m_128425_("Offers", 10)) {
            this.tradeOffers = compound.m_128469_("Offers");
        }
        if (compound.m_128425_("Gossips", 10)) {
            this.gossips = compound.m_128437_("Gossips", 10);
        }
        if (compound.m_128425_("Xp", 3)) {
            this.villagerXp = compound.m_128451_("Xp");
        }
    }

    public void doExtraHandling(Mob mob) {
        Villager villager = (Villager)mob;
        villager.m_34375_((VillagerData)this.m_7141_());
        if (this.gossips != null) {
            villager.m_35455_(this.gossips);
        }
        if (this.tradeOffers != null) {
            villager.m_35476_(new MerchantOffers(this.tradeOffers));
        }
        villager.m_35546_(this.villagerXp);
        if (this.getData().getConversionStarter() != null) {
            Player player = this.m_9236_().m_46003_(this.getData().getConversionStarter());
            ((ServerLevel)this.m_9236_()).m_8670_(ReputationEventType.f_26985_, player, villager);
        }
        VillagerTrades.ItemListing[] listings = (VillagerTrades.ItemListing[])SICKENED_TRADES.get(villager.m_7141_().m_35571_());
        if (listings != null) {
            for (VillagerTrades.ItemListing listing : listings) {
                MerchantOffers offers = villager.m_6616_();
                offers.add(listing.m_213663_(villager, villager.m_217043_()));
            }
        }
    }

    public void convertFrom(Mob mob) {
        if (mob instanceof VillagerDataHolder) {
            VillagerDataHolder holder = (VillagerDataHolder)mob;
            this.m_34375_((VillagerData)holder.m_7141_());
        }
        if (mob instanceof Villager) {
            Villager villager = (Villager)mob;
            this.setGossips((Tag)villager.m_35517_().m_262795_(NbtOps.f_128958_));
            this.setTradeOffers((CompoundTag)villager.m_6616_().m_45388_());
            this.setVillagerXp(villager.m_7809_());
        } else {
            if (mob instanceof ZombieVillager) {
                ZombieVillager villager = (ZombieVillager)mob;
                IMixinZombieVillager mixinVillager = (IMixinZombieVillager)villager;
                this.setGossips((Tag)mixinVillager.getGossips());
                this.setTradeOffers((CompoundTag)mixinVillager.getTradeOffers());
                this.setVillagerXp(villager.m_149889_());
            }
        }
    }

    public SoundEvent m_7515_() {
        return SoundEvents.f_12615_;
    }

    public SoundEvent m_7975_(DamageSource source) {
        return SoundEvents.f_12646_;
    }

    public SoundEvent m_5592_() {
        return SoundEvents.f_12645_;
    }

    public SoundEvent m_7660_() {
        return SoundEvents.f_12647_;
    }

    public void setTradeOffers(CompoundTag tag) {
        this.tradeOffers = tag;
    }

    public void setGossips(Tag tag) {
        this.gossips = tag;
    }

    public SpawnGroupData m_6518_(ServerLevelAccessor world, DifficultyInstance instance, MobSpawnType reason, SpawnGroupData data, CompoundTag compound) {
        this.m_34375_((VillagerData)this.m_7141_().m_35567_(VillagerType.m_204073_(world.m_204166_(this.m_20183_()))));
        return super.m_6518_(world, instance, reason, data, compound);
    }

    public VillagerData m_7141_() {
        return (VillagerData)this.f_19804_.m_135370_(VILLAGER_DATA);
    }

    public void m_34375_(VillagerData data) {
        VillagerData villagerdata = this.m_7141_();
        if (villagerdata.m_35571_() != data.m_35571_()) {
            this.tradeOffers = null;
        }
        this.f_19804_.m_135381_(VILLAGER_DATA, data);
    }

    public int getVillagerXp() {
        return this.villagerXp;
    }

    public void setVillagerXp(int xp) {
        this.villagerXp = xp;
    }

    public WitherSickened.Data getData() {
        return this.data;
    }

    public boolean m_6785_(double dist) {
        return !(this.isConverting()) && (!(this.villagerXp != 0));
    }
}
