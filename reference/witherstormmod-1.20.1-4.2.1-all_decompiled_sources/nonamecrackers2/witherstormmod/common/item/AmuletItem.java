/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCriteriaTriggers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.util.WorldUtil;

public class AmuletItem
extends Item {
    private static final Predicate<Entity> BINDABLE = AmuletItem::lambda$static$0;
    public static final String TRACKING_BLUE = "TrackingBlue";
    public static final String TRACKING_AQUA = "TrackingAqua";
    public static final String TRACKING_GREEN = "TrackingGreen";
    public static final String TRACKING_GRAY = "TrackingGray";
    public static final String TRACKING_RED = "TrackingRed";
    public static final String[] TRACKING = new String[]{"TrackingBlue", "TrackingAqua", "TrackingGreen", "TrackingGray", "TrackingRed"};
    public static final String SELECTED_INDEX = "SelectedIndex";
    public static final String LOCKED = "Locked";
    public static final String TRACK_ENTITY_TYPES = "TrackEntityTypes";
    public static final int DEFAULT_SCAN_DISTANCE = 1000;

    public AmuletItem(Item.Properties properties) {
        super(properties);
    }

    public void m_6883_(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            if (entity instanceof Player) {
                Player player = (Player)entity;
                CompoundTag tag = stack.m_41784_();
                if (tag.m_128451_("SelectedIndex") <= 0) {
                    tag.m_128405_("SelectedIndex", 1);
                }
                String[] var9 = TRACKING;
                int var10 = var9.length;
                int var11 = 0;
                while (var11 < var10) {
                    String id = var9[var11];
                    if (id.equals("TrackingBlue")) {
                        List<WitherStormEntity> storms = (List<WitherStormEntity>)(List)Lists.newArrayList();
                        Iterator var14 = serverLevel.m_8583_().iterator();
                        while (true) {
                            if (!var14.hasNext()) break;
                            Entity e = (Entity)var14.next();
                            if (!(e instanceof WitherStormEntity)) {
                                continue;
                            }
                            WitherStormEntity storm = (WitherStormEntity)e;
                            if (e instanceof WitherStormSegmentEntity) {
                                continue;
                            }
                            storms.add(storm);
                        }
                        WitherStormEntity nearest = (WitherStormEntity)WorldUtil.getNearest(storms, player.m_20182_(), Entity::m_20182_);
                        if (nearest != null) {
                            tag.m_128359_(id + "Type", (String)ForgeRegistries.ENTITY_TYPES.getKey(nearest.m_6095_()).toString());
                            tag.m_128362_(id, (UUID)nearest.m_20148_());
                            tag.m_128405_(id + "Dist", (int)player.m_20270_(nearest));
                            tag.m_128359_(id + "Name", (String)nearest.m_5446_().getString());
                            tag.m_128365_(id + "Pos", NbtUtils.m_129224_(nearest.m_20183_()));
                        } else {
                            tag.m_128405_(id + "Dist", -1);
                        }
                        var11++;
                        continue;
                    }
                    if (tag.m_128441_(id)) {
                        this.saveDistFor(serverLevel, tag, player, (UUID)tag.m_128342_(id), id);
                        var11++;
                        continue;
                    }
                    tag.m_128405_(id + "Dist", -1);
                    var11++;
                }
            }
        }
    }

    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (!level.f_46443_) {
            if (player.m_6144_()) {
                if (stack.m_41720_() instanceof AmuletItem) {
                    CompoundTag tag = stack.m_41784_();
                    int index = tag.m_128451_("SelectedIndex");
                    index++;
                    if (index < TRACKING.length) {
                        tag.m_128405_("SelectedIndex", index);
                    } else {
                        tag.m_128405_("SelectedIndex", 1);
                    }
                    player.m_6330_((SoundEvent)WitherStormModSoundEvents.AMULET_SWAPS.get(), SoundSource.PLAYERS, 1f, 2f);
                }
            }
        }
        return (InteractionResultHolder<ItemStack>)(InteractionResultHolder)InteractionResultHolder.m_19098_(stack);
    }

    public InteractionResult m_6880_(ItemStack stack, Player player, LivingEntity entity, InteractionHand hand) {
        if (BINDABLE.test(entity)) {
            if (!(entity instanceof WitherStormEntity)) {
                if (!player.m_6144_()) {
                    ItemStack item = player.m_21120_(hand);
                    if (item.m_41720_() instanceof AmuletItem) {
                        CompoundTag tag = item.m_41784_();
                        if (!tag.m_128471_(LOCKED)) {
                            int index = tag.m_128451_("SelectedIndex");
                            if (index >= 1) {
                                if (index < TRACKING.length) {
                                    if (!player.m_9236_().f_46443_) {
                                        String id = TRACKING[index];
                                        if (!tag.m_128441_(id) || !tag.m_128342_(id).equals(entity.m_20148_())) {
                                            tag.m_128359_(id + "Type", (String)ForgeRegistries.ENTITY_TYPES.getKey(entity.m_6095_()).toString());
                                            tag.m_128362_(id, (UUID)entity.m_20148_());
                                            player.m_6330_((SoundEvent)WitherStormModSoundEvents.AMULET_BIND.get(), SoundSource.PLAYERS, 1f, 0f);
                                            if (player instanceof ServerPlayer) {
                                                ServerPlayer serverPlayer = (ServerPlayer)player;
                                                WitherStormModCriteriaTriggers.LINK_AMULET.trigger(serverPlayer, entity, this.getTotalUniqueLinked(stack));
                                            }
                                        } else {
                                            tag.m_128473_(id);
                                            tag.m_128473_(id + "Type");
                                            tag.m_128473_(id + "Name");
                                            tag.m_128473_(id + "Pos");
                                            tag.m_128405_(id + "Dist", -1);
                                            player.m_6330_((SoundEvent)WitherStormModSoundEvents.AMULET_UNBIND.get(), SoundSource.PLAYERS, 1f, 1f);
                                        }
                                    }
                                    return InteractionResult.m_19078_(player.m_9236_().f_46443_);
                                }
                            }
                        }
                    }
                }
            }
        }
        return InteractionResult.PASS;
    }

    private void saveDistFor(ServerLevel level, CompoundTag tag, Player player, UUID uuid, String id) {
        Entity tracking = null;
        if (tag.m_128471_("TrackEntityTypes")) {
            EntityType<?> type = (EntityType<?>)(EntityType)(EntityType)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(tag.m_128461_(id + "Type")));
            List<Entity> entities = level.m_6443_(Entity.class, player.m_20191_().m_82400_(500.0), AmuletItem::lambda$saveDistFor$1 /* captured: type, player */);
            tracking = (Entity)WorldUtil.getNearest(entities, player.m_20182_(), Entity::m_20182_);
        } else {
            if (tag.m_128441_(id)) {
                tracking = level.m_8791_(tag.m_128342_(id));
            }
        }
        if (tracking != null) {
            tag.m_128405_(id + "Dist", (int)player.m_20270_(tracking));
            tag.m_128359_(id + "Name", (String)tracking.m_5446_().getString());
            tag.m_128365_(id + "Pos", NbtUtils.m_129224_(tracking.m_20183_()));
        } else {
            tag.m_128405_(id + "Dist", -1);
        }
    }

    public void m_7373_(ItemStack stack, Level level, List<Component> text, TooltipFlag flag) {
        super.m_7373_(stack, level, text, flag);
        CompoundTag tag = stack.m_41784_();
        boolean locked = tag.m_128471_(LOCKED);
        if (((Boolean)WitherStormModConfig.SERVER.amuletOverride.get()).booleanValue()) {
            text.add(Component.m_237115_("description.amulet.mainUse").m_130940_(ChatFormatting.DARK_GRAY));
        }
        text.add(Component.m_237115_("description.amulet.trackingDesc").m_130940_(ChatFormatting.DARK_GRAY));
        text.add(Component.m_237115_("description.amulet.swap").m_130940_(ChatFormatting.DARK_GRAY));
        if (!locked) {
            text.add(Component.m_237115_("description.amulet.bind").m_130940_(ChatFormatting.DARK_GRAY));
        }
        Object[] tmp0 = new Object[2];
        tmp0[0] = AmuletItem.getTrackingName("TrackingBlue", tag);
        tmp0[1] = AmuletItem.getDistString("TrackingBlue", tag);
        text.add(Component.m_237110_("description.amulet.tracking", tmp0).m_130940_(ChatFormatting.BLUE));
        Object[] tmp1 = new Object[2];
        tmp1[0] = AmuletItem.getTrackingName("TrackingAqua", tag);
        tmp1[1] = AmuletItem.getDistString("TrackingAqua", tag);
        text.add(Component.m_237110_("description.amulet.tracking", tmp1).m_130940_(ChatFormatting.AQUA));
        Object[] tmp2 = new Object[2];
        tmp2[0] = AmuletItem.getTrackingName("TrackingGreen", tag);
        tmp2[1] = AmuletItem.getDistString("TrackingGreen", tag);
        text.add(Component.m_237110_("description.amulet.tracking", tmp2).m_130940_(ChatFormatting.GREEN));
        Object[] tmp3 = new Object[2];
        tmp3[0] = AmuletItem.getTrackingName("TrackingGray", tag);
        tmp3[1] = AmuletItem.getDistString("TrackingGray", tag);
        text.add(Component.m_237110_("description.amulet.tracking", tmp3).m_130940_(ChatFormatting.GRAY));
        Object[] tmp4 = new Object[2];
        tmp4[0] = AmuletItem.getTrackingName("TrackingRed", tag);
        tmp4[1] = AmuletItem.getDistString("TrackingRed", tag);
        text.add(Component.m_237110_("description.amulet.tracking", tmp4).m_130940_(ChatFormatting.RED));
        if (locked) {
            text.add(Component.m_237115_("description.amulet.locked").m_130940_(ChatFormatting.YELLOW));
        }
        if (tag.m_128471_("TrackEntityTypes")) {
            text.add(Component.m_237115_("description.amulet.tracksEntityTypes").m_130940_(ChatFormatting.GOLD));
        }
    }

    private static String getDistString(String id, CompoundTag tag) {
        int dist = tag.m_128451_(id + "Dist");
        if (dist >= 0) {
            return String.valueOf(dist);
        }
        if (tag.m_128441_(id + "Name")) {
            return "Could not find nearby";
        }
        return "";
    }

    private static String getTrackingName(String id, CompoundTag tag) {
        if (!tag.m_128441_(id + "Name")) {
            if (id == "TrackingBlue") {
                return "No Nearby Wither Storm";
            }
            return "Empty";
        }
        return tag.m_128461_(id + "Name");
    }

    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged ? super.shouldCauseReequipAnimation(oldStack, newStack, slotChanged) : false;
    }

    public int getTotalUniqueLinked(ItemStack stack) {
        CompoundTag tag = stack.m_41784_();
        List<UUID> ids = (List<UUID>)(List)Lists.newArrayList();
        int i = 0;
        while (i < TRACKING.length) {
            String id = TRACKING[i];
            if (id.equals("TrackingBlue")) {
                i++;
                continue;
            }
            if (!tag.m_128441_(id)) {
                i++;
                continue;
            }
            UUID uuid = tag.m_128342_(id);
            if (ids.contains(uuid)) {
                i++;
                continue;
            }
            ids.add(uuid);
            i++;
        }
        return ids.size();
    }

    public boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
        if (!newStack.m_150930_((Item)oldStack.m_41720_())) {
            return true;
        }
        return false;
    }
}
