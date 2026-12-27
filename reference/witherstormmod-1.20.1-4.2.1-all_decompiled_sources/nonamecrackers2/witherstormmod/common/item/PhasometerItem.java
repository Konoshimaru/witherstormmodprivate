/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpyglassItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.util.WorldUtil;

public class PhasometerItem
extends SpyglassItem {
    public static final String UPGRADED = "IsUpgraded";

    public PhasometerItem(Item.Properties properties) {
        super(properties);
    }

    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        PhasometerItem.clearDataTags((CompoundTag)player.m_21120_(hand).m_41784_(), new DataEntry[0]);
        return (InteractionResultHolder<ItemStack>)(InteractionResultHolder)super.m_7203_(level, player, hand);
    }

    public void m_5929_(Level level, LivingEntity entity, ItemStack item, int count) {
        if (!level.f_46443_) {
            Vec3 pos = entity.m_146892_();
            Vec3 view = entity.m_20252_(1f);
            Vec3 end = pos.m_82549_(view.m_82490_(10000.0));
            EntityHitResult result = ProjectileUtil.m_150175_(entity.m_9236_(), entity, pos, end, new AABB(pos, end).m_82400_(1.0), PhasometerItem::lambda$onUseTick$0, 0f);
            CompoundTag tag = item.m_41784_();
            if (result != null) {
                if (result.m_6662_() == HitResult.Type.ENTITY) {
                    Entity hit = result.m_82443_();
                    if (hit instanceof WitherStormEntity) {
                        WitherStormEntity storm = (WitherStormEntity)hit;
                        if (storm.m_6095_() == WitherStormModEntityTypes.WITHER_STORM.get()) {
                            BlockHitResult obstruction = WorldUtil.raycast(entity, storm, 150.0);
                            if (obstruction.m_6662_() == HitResult.Type.MISS) {
                                for (DataEntry entry : DataEntry.values()) {
                                    if (!(!entry.requiresUpgraded || this.isUpgraded(item))) continue;
                                    entry.apply(tag, storm);
                                }
                                tag.m_128379_(DataEntry.OBSTRUCTED.tagName, false);
                                return;
                            }
                            BlockState state = level.m_8055_(obstruction.m_82425_());
                            if (!state.m_60838_(level, (BlockPos)obstruction.m_82425_())) {
                                DataEntry[] tmp0 = new DataEntry[1];
                                tmp0[0] = DataEntry.OBSTRUCTED;
                                PhasometerItem.clearDataTags(tag, tmp0);
                                tag.m_128379_(DataEntry.OBSTRUCTED.tagName, true);
                                return;
                            }
                        }
                    }
                }
            }
            PhasometerItem.clearDataTags(tag, new DataEntry[0]);
        }
    }

    private static void clearDataTags(CompoundTag tag, DataEntry ... excluding) {
        DataEntry[] var2 = DataEntry.values();
        int var3 = var2.length;
        int var4 = 0;
        while (var4 < var3) {
            DataEntry entry = var2[var4];
            DataEntry[] var6 = excluding;
            int var7 = var6.length;
            int var8 = 0;
            while (var8 < var7) {
                DataEntry toExclude = var6[var8];
                if (entry != toExclude) {
                    var8++;
                    continue;
                }
            }
            tag.m_128473_(entry.tagName);
            var4++;
        }
    }

    public static List<DataEntry> getEntries(CompoundTag tag) {
        List<DataEntry> entries = (List<DataEntry>)(List)Lists.newArrayList();
        DataEntry[] var2 = DataEntry.values();
        int var3 = var2.length;
        int var4 = 0;
        while (var4 < var3) {
            DataEntry entry = var2[var4];
            if (!entry.hasData(tag)) {
                var4++;
                continue;
            }
            if (!entry.isInformational) {
                var4++;
                continue;
            }
            entries.add(entry);
            var4++;
        }
        return entries;
    }

    public ItemStack m_5922_(ItemStack item, Level level, LivingEntity entity) {
        PhasometerItem.clearDataTags((CompoundTag)item.m_41784_(), new DataEntry[0]);
        return super.m_5922_(item, level, entity);
    }

    public void m_7373_(ItemStack stack, Level level, List<Component> text, TooltipFlag flag) {
        CompoundTag tag = stack.m_41784_();
        text.add(Component.m_237115_("description.phasometer.use").m_130940_(ChatFormatting.DARK_GRAY));
        if (tag.m_128471_("IsUpgraded")) {
            text.add(Component.m_237115_("description.phasometer.use.upgraded").m_130940_(ChatFormatting.GOLD));
        }
    }

    public boolean isUpgraded(ItemStack stack) {
        return stack.m_41784_().m_128471_("IsUpgraded");
    }
}
