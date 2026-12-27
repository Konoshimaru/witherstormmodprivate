/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.event;

import java.util.Iterator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.capability.WitherStormAutoSpawner;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.item.EyeOfTheStormItem;
import nonamecrackers2.witherstormmod.common.packet.ShakeScreenMessage;
import nonamecrackers2.witherstormmod.common.world.tainting.WorldTainting;

public class WitherStormModUtilEvents {
    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (event.getProjectile() instanceof FishingHook) {
            HitResult var4 = event.getRayTraceResult();
            if (var4 instanceof EntityHitResult) {
                EntityHitResult hit = (EntityHitResult)var4;
                if (hit.m_82443_() instanceof CommandBlockEntity || hit.m_82443_() instanceof WitherStormEntity) {
                    event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
                }
            }
        } else {
            if (!event.getProjectile().m_9236_().m_5776_()) {
                Projectile var3 = event.getProjectile();
                if (var3 instanceof ThrownPotion) {
                    ThrownPotion projectile = (ThrownPotion)var3;
                    var3 = event.getRayTraceResult();
                    if (var3 instanceof BlockHitResult) {
                        BlockHitResult hit = (BlockHitResult)var3;
                        Potion potion = PotionUtils.m_43579_(projectile.m_7846_());
                        BoundingBox box = new BoundingBox(hit.m_82425_()).m_191961_(1);
                        WorldTainting.getInstance().convertBlocks(box, (Level)projectile.m_9236_(), potion);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void modifyItemAttributes(ItemAttributeModifierEvent event) {
        if (event.getSlotType() == EquipmentSlot.MAINHAND) {
            ItemStack stack = event.getItemStack();
            if (stack.m_150930_((Item)WitherStormModItems.EYE_OF_THE_STORM.get())) {
                if (stack.m_41782_()) {
                    CompoundTag tag = stack.m_41783_();
                    float ratio = tag.m_128457_("EntityHealthRatio");
                    if (ratio > 0f) {
                        event.addModifier(Attributes.f_22281_, new AttributeModifier(EyeOfTheStormItem.DAMAGE_MODIFIER_ID, "Health damage modifier", (double)(-ratio * 5f), AttributeModifier.Operation.ADDITION));
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            event.level.getCapability(WitherStormModCapabilities.WITHER_STORM_AUTO_SPAWNER).ifPresent(WitherStormAutoSpawner::tick);
        }
    }

    @SubscribeEvent
    public static void onPlayerAttack(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (!player.m_9236_().m_5776_()) {
            ItemStack stack = player.m_21205_();
            if (stack.m_150930_((Item)WitherStormModItems.FORMIDI_BLADE.get())) {
                if (!player.m_36335_().m_41519_((Item)stack.m_41720_())) {
                    Entity hit = event.getTarget();
                    CompoundTag tag = stack.m_41784_();
                    float power = Math.min(1f, tag.m_128457_("Power"));
                    if (power > 0f) {
                        tag.m_128379_("IsCharged", false);
                        tag.m_128350_("Power", 2f);
                        player.m_9236_().m_6263_(null, player.m_20185_(), player.m_20186_(), player.m_20189_(), (SoundEvent)WitherStormModSoundEvents.FORMIDI_BLADE_DECHARGE.get(), SoundSource.PLAYERS, 1f, 1f);
                        player.m_36335_().m_41524_((Item)stack.m_41720_(), 100);
                        player.m_9236_().m_254849_(player, hit.m_20185_(), hit.m_20186_(), hit.m_20189_(), 4f * power, Level.ExplosionInteraction.NONE);
                        Iterator var6 = player.m_9236_().m_45976_(ServerPlayer.class, player.m_20191_().m_82400_(32.0)).iterator();
                        while (true) {
                            if (!var6.hasNext()) break;
                            ServerPlayer nearby = (ServerPlayer)var6.next();
                            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.PLAYER.with(WitherStormModUtilEvents::lambda$onPlayerAttack$0 /* captured: nearby */), new ShakeScreenMessage(40f, 2.5f));
                        }
                    }
                }
            }
        }
    }
}
