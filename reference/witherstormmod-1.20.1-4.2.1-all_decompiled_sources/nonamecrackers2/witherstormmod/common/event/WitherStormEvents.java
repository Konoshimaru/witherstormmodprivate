/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.event;

import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import nonamecrackers2.witherstormmod.api.common.entity.WitherStormBase;
import nonamecrackers2.witherstormmod.common.entity.FormidibombEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.WitherStormHead;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;

public class WitherStormEvents {
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        LivingEntity attacker = entity.m_21232_();
        if (!entity.m_9236_().f_46443_) {
            boolean flag = false;
            if (attacker instanceof WitherStormEntity) {
                WitherStormEntity storm = (WitherStormEntity)attacker;
                if (ForgeEventFactory.getMobGriefingEvent((Level)entity.m_9236_(), entity)) {
                    BlockPos pos = BlockPos.m_274446_(entity.m_20182_());
                    BlockState state = Blocks.f_50070_.m_49966_();
                    if (entity.m_9236_().m_46859_(pos)) {
                        if (state.m_60710_((LevelReader)entity.m_9236_(), pos)) {
                            entity.m_9236_().m_7731_(pos, state, 3);
                            flag = true;
                        }
                    }
                }
                if (!flag) {
                    ItemEntity item = new ItemEntity(entity.m_9236_(), entity.m_20185_(), entity.m_20186_(), entity.m_20189_(), new ItemStack(Items.f_41951_));
                    entity.m_9236_().m_7967_(item);
                }
                if (entity instanceof ServerPlayer) {
                    ServerPlayer player = (ServerPlayer)entity;
                    player.getCapability(WitherStormModCapabilities.PLAYER_WITHER_STORM_DATA).ifPresent(WitherStormEvents::lambda$onLivingDeath$0 /* captured: storm */);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        Player var2 = event.getEntity();
        if (var2 instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer)var2;
            if (!event.isEndConquered()) {
                player.getCapability(WitherStormModCapabilities.PLAYER_WITHER_STORM_DATA).ifPresent(WitherStormEvents::lambda$onPlayerRespawn$1 /* captured: player */);
            }
        }
    }

    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        Level world = event.getLevel();
        if (!world.f_46443_) {
            Entity source = event.getExplosion().getExploder();
            if (source != null) {
                if (!(source instanceof WitherStormEntity)) {
                    Iterator var3 = world.m_45971_(WitherStormEntity.class, TargetingConditions.f_26872_, null, source.m_20191_().m_82400_(100.0)).iterator();
                    while (true) {
                        if (!var3.hasNext()) break;
                        Entity entity = (Entity)var3.next();
                        if (!(entity instanceof WitherStormEntity)) {
                            continue;
                        }
                        WitherStormEntity storm = (WitherStormEntity)entity;
                        for (WitherStormHead head : storm.getHeadManager().getHeads()) {
                            if (!storm.tractorBeamActive(head.getIndex())) {
                                continue;
                            }
                            if (source instanceof PrimedTnt) {
                                if (!(source instanceof FormidibombEntity)) {
                                    if (storm.canBeDistracted(head.getIndex(), WitherStormBase.DistractionType.ENTITY_BASED)) {
                                        int chance = Math.max(1, Mth.m_14143_(storm.m_20270_(source) / 30f));
                                        if (head.canSee(source)) {
                                            if (storm.m_217043_().m_188503_(chance) == 0) {
                                                head.makeDistracted((Vec3)source.m_20182_(), storm.m_217043_().m_188503_(60) + 120);
                                            }
                                        }
                                    }
                                }
                            }
                            Entity exploder = event.getExplosion().getExploder();
                            Projectile projectile = (Projectile)exploder;
                            if (exploder == null || !(exploder instanceof Projectile) || projectile.m_19749_() != storm) {
                                Vec3 headPos = head.getHeadPos();
                                if (event.getExplosion().getPosition().m_82554_(headPos) >= (storm.getPhase() < 4 ? 5.0 : 12.0)) {
                                    continue;
                                }
                                if (storm.isDeadOrPlayingDead()) {
                                    continue;
                                }
                                if (head.isHeadInjured()) {
                                    continue;
                                }
                                if (!head.checkAndCountAttack()) {
                                    continue;
                                }
                                head.hurt(source, storm.getHeadManager().getHeadInjuryTime());
                            }
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEntityMount(EntityMountEvent event) {
        if (event.getEntityMounting() instanceof WitherStormEntity) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEntityUseItem(LivingEntityUseItemEvent.Start event) {
        ItemStack item = event.getItem();
        if (item.m_150930_(Items.f_220219_)) {
            Iterator var2 = event.getEntity().m_9236_().m_45976_(WitherStormEntity.class, event.getEntity().m_20191_().m_82377_(128.0, 256.0, 128.0)).iterator();
            while (true) {
                if (!var2.hasNext()) break;
                WitherStormEntity storm = (WitherStormEntity)var2.next();
                if (storm.isDeadOrPlayingDead()) {
                    continue;
                }
                for (WitherStormHead head : storm.getHeadManager().getHeads()) {
                    if (!storm.tractorBeamActive(head.getIndex())) {
                        continue;
                    }
                    if (!storm.canBeDistracted(head.getIndex(), WitherStormBase.DistractionType.ENTITY_BASED)) {
                        continue;
                    }
                    if (storm.m_217043_().m_188503_(3) != 0) {
                        continue;
                    }
                    head.makeDistracted((Vec3)event.getEntity().m_146892_(), 80);
                }
            }
        }
    }
}
