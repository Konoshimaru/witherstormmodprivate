/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.items.IItemHandler;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.capability.PlayerWitherStormData;
import nonamecrackers2.witherstormmod.common.capability.WitherStormBowelsManager;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.FormidibombEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.item.FormidibombItem;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModItemTags;
import nonamecrackers2.witherstormmod.common.util.WorldUtil;

public class SymbiontSummoningManager {
    protected final WitherStormEntity entity;
    protected int timeTillCanSummonSymbiont;

    public SymbiontSummoningManager(WitherStormEntity entity) {
        this.entity = entity;
    }

    public void tick() {
        if (this.timeTillCanSummonSymbiont > 0) {
            this.timeTillCanSummonSymbiont = this.timeTillCanSummonSymbiont - 1;
        }
        if (((Boolean)WitherStormModConfig.SERVER.canSummonSymbiont.get()).booleanValue()) {
            int delay = Mth.m_14045_(((Integer)WitherStormModConfig.SERVER.minimumSpawnCheckInterval.get()).intValue(), 1, 240) * 20;
            if (this.entity.f_19797_ % delay * (this.entity.m_217043_().m_188503_(3) + 1) == 0) {
                List<Player> players = (List<Player>)(List)this.entity.m_9236_().m_45955_(TargetingConditions.f_26872_, null, this.entity.getSearchBox());
                Collections.sort(players, this::lambda$tick$0);
                Player player = null;
                Iterator var4 = players.iterator();
                while (true) {
                    if (!var4.hasNext()) break;
                    Player playerToCheck = (Player)var4.next();
                    if (this.playerApplicable(playerToCheck)) {
                        player = playerToCheck;
                        break;
                    }
                }
                if (this.canSummonSymbiont()) {
                    if (player != null) {
                        this.summonSymbiont(player);
                    }
                }
            }
        }
    }

    protected boolean canSummonSymbiont() {
        boolean flag = true;
        if (this.entity.isDeadOrPlayingDead() || !this.entity.m_6084_()) {
            flag = false;
        }
        if (this.entity.getPhase() < 5 || this.entity.getConsumedEntities() < this.entity.getConsumptionAmountForPhase(5)) {
            flag = false;
        }
        AABB searchBox = this.entity.getSearchBox().m_82400_(50.0);
        List<Entity> entities = (List<Entity>)(List)WorldUtil.getPerformantEntitiesOfClass((ServerLevel)this.entity.m_9236_(), Entity.class, searchBox);
        Iterator var4 = entities.iterator();
        while (true) {
            if (!var4.hasNext()) break;
            Entity entity = (Entity)var4.next();
            if (entity.m_6084_()) {
                if (entity instanceof FormidibombEntity) {
                    FormidibombEntity formidibomb = (FormidibombEntity)entity;
                    if (formidibomb.getStartFuse() > 0) {
                        flag = false;
                        break;
                    }
                } else {
                    if (entity instanceof WitheredSymbiontEntity) {
                        flag = false;
                        break;
                    }
                }
            }
        }
        if (this.entity.isAttractingFormidibomb()) {
            flag = false;
        }
        if (this.timeTillCanSummonSymbiont > 0) {
            flag = false;
        }
        if (this.entity.hasRecentlyBeenRevived()) {
            flag = false;
        }
        CommandBlockEntity commandBlock = this.entity.getBowelsCommandBlock();
        if (commandBlock != null && commandBlock.m_21223_() < commandBlock.m_21233_()) {
            flag = false;
        }
        ServerLevel bowels = WitherStormMod.bowels((ServerLevel)this.entity.m_9236_());
        WitherStormBowelsManager manager = (WitherStormBowelsManager)bowels.getCapability(WitherStormModCapabilities.BOWELS_MANAGER).orElse(null);
        if (manager != null) {
            WitherStormBowelsManager.BowelsInstance instance = this.entity.getBowelsInstance();
            if (instance != null) {
                AABB box = new AABB(instance.getPos()).m_82400_(50.0);
                Iterator var9 = bowels.m_45976_(Player.class, box).iterator();
                while (true) {
                    if (!var9.hasNext()) break;
                    Player entity = (Player)var9.next();
                    if (manager.getInstanceFromEntity(entity) == instance) {
                        flag = false;
                        break;
                    }
                }
            }
        }
        return flag;
    }

    protected boolean playerApplicable(Player player) {
        if ((!EntitySelector.f_20408_.test(player)) || (!(EntitySelector.f_20403_.test(player)))) {
            return false;
        }
        if (player.m_20182_().m_82546_(this.entity.m_20182_()).m_165924_() > this.entity.m_21133_(Attributes.f_22277_)) {
            return false;
        }
        IItemHandler handler = (IItemHandler)player.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        if (handler != null) {
            int i = 0;
            while (true) {
                if (i >= handler.getSlots()) break;
                ItemStack stack = handler.getStackInSlot(i);
                if (stack.m_150930_((Item)WitherStormModItems.COMMAND_BLOCK_BOOK.get())) {
                    return false;
                }
                if (stack.m_41720_() instanceof FormidibombItem) {
                    FormidibombItem item = (FormidibombItem)stack.m_41720_();
                    if (item.getStartFuse(stack) > 0) {
                        return false;
                    }
                    i++;
                    continue;
                }
                if (!(this.entity.getPhase() <= 5) && (!(!stack.m_204117_(WitherStormModItemTags.COMMAND_BLOCK_TOOLS)))) {
                    return false;
                }
                i++;
            }
        }
        PlayerWitherStormData data = (PlayerWitherStormData)player.getCapability(WitherStormModCapabilities.PLAYER_WITHER_STORM_DATA).orElse(null);
        if (data != null) {
            if (data.hasKilledSymbiontRecently()) {
                return false;
            }
            if (!(data.hasChangedPhase(this.entity)) && (!(!data.hasRecentlySummonedSymbiont(this.entity)))) {
                return false;
            }
        }
        return true;
    }

    public void summonSymbiont(Player player) {
        float angle = -(float)Math.atan2(player.m_20185_() - this.entity.m_20185_(), player.m_20189_() - this.entity.m_20189_());
        float spawnX = Mth.m_14089_(angle) * 30f + (float)this.entity.m_20185_();
        float spawnZ = Mth.m_14031_(angle) * 30f + (float)this.entity.m_20189_();
        double y = this.entity.m_20188_();
        for (int i = 0; i < 10; i++) {
            int randomX = Mth.m_14143_(spawnX) + (int)(10.0 * this.entity.m_217043_().m_188583_()) + 5;
            int randomZ = Mth.m_14143_(spawnZ) + (int)(10.0 * this.entity.m_217043_().m_188583_()) + 5;
            int radius = 5;
            Integer highest = null;
            BlockPos pos = null;
            for (int ax = -radius; ax <= radius; ax++) {
                for (int az = -radius; az <= radius; az++) {
                    int x = ax + randomX;
                    int z = az + randomZ;
                    int height = player.m_9236_().m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
                    if (highest == null || height > highest.intValue()) {
                        highest = height;
                        pos = new BlockPos(x, highest.intValue(), z);
                    }
                }
            }
            BlockState state = this.entity.m_9236_().m_8055_(pos);
            if (state.m_60783_((BlockGetter)this.entity.m_9236_(), pos, Direction.UP) && state.m_60643_((BlockGetter)this.entity.m_9236_(), pos, (EntityType)this.entity.m_6095_())) {
                VoxelShape shape = state.m_60812_(this.entity.m_9236_(), pos);
                if (!shape.m_83281_()) {
                    y = shape.m_83297_(Direction.Axis.Y) + (double)pos.m_123342_();
                }
                if (NaturalSpawner.m_47051_(SpawnPlacements.Type.ON_GROUND, (LevelReader)this.entity.m_9236_(), (BlockPos)BlockPos.m_274561_((double)pos.m_123341_() + 0.5, y, (double)pos.m_123343_() + 0.5), (EntityType)WitherStormModEntityTypes.WITHERED_SYMBIONT.get())) {
                    WitheredSymbiontEntity entity = (WitheredSymbiontEntity)((EntityType)WitherStormModEntityTypes.WITHERED_SYMBIONT.get()).m_20615_(this.entity.m_9236_());
                    entity.m_6034_((double)pos.m_123341_() + 0.5, y, (double)pos.m_123343_() + 0.5);
                    double deltaX = player.m_20185_() - entity.m_20185_();
                    double deltaY = player.m_20188_() - entity.m_20188_();
                    double deltaZ = player.m_20189_() - entity.m_20189_();
                    double sqrt = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
                    float yRot = (float)(Mth.m_14136_(deltaZ, deltaX) * 57.2957763671875) - 90f;
                    float xRot = (float)-(Mth.m_14136_(deltaY, sqrt) * 57.2957763671875);
                    entity.f_20883_ = yRot;
                    entity.m_146922_(yRot);
                    entity.m_146926_(xRot);
                    entity.setOwner(this.entity);
                    this.entity.m_9236_().m_7967_(entity);
                    ServerLevel world = (ServerLevel)this.entity.m_9236_();
                    Iterator var27 = world.m_45955_(TargetingConditions.f_26872_, null, this.entity.getSearchBox()).iterator();
                    while (true) {
                        if (!var27.hasNext()) break;
                        Player nearbyPlayers = (Player)var27.next();
                        CriteriaTriggers.f_10580_.m_68256_((ServerPlayer)nearbyPlayers, entity);
                    }
                    ForgeEventFactory.onFinalizeSpawn(entity, world, world.m_6436_(entity.m_20183_()), MobSpawnType.TRIGGERED, null, null);
                    entity.m_21373_();
                    world.m_8767_((SimpleParticleType)WitherStormModParticleTypes.COMMAND_BLOCK.get(), entity.m_20185_(), entity.m_20188_(), entity.m_20189_(), 20, this.entity.m_217043_().m_188583_(), this.entity.m_217043_().m_188583_(), this.entity.m_217043_().m_188583_(), 0.2);
                    world.m_8767_(ParticleTypes.f_123755_, entity.m_20185_(), entity.m_20188_(), entity.m_20189_(), 20, this.entity.m_217043_().m_188583_(), this.entity.m_217043_().m_188583_(), this.entity.m_217043_().m_188583_(), 0.01);
                    this.timeTillCanSummonSymbiont = Mth.m_14045_(((Integer)WitherStormModConfig.SERVER.witherStormSummoningDelay.get()).intValue(), 1, 20) * 1200 + this.entity.m_217043_().m_188503_(12000);
                    player.getCapability(WitherStormModCapabilities.PLAYER_WITHER_STORM_DATA).ifPresent(this::lambda$summonSymbiont$1);
                    this.entity.m_5496_((SoundEvent)WitherStormModSoundEvents.COMMAND_BLOCK_SUMMON.get(), 15f, 1f);
                    entity.m_5496_((SoundEvent)WitherStormModSoundEvents.WITHERED_SYMBIONT_SPAWN.get(), 12f, 1f);
                    break;
                }
            }
        }
    }

    public int getSummoningDelay() {
        return this.timeTillCanSummonSymbiont;
    }

    public void setSummoningDelay(int delay) {
        this.timeTillCanSummonSymbiont = delay;
    }
}
