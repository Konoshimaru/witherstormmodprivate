/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowlFoodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;

public class GoldenAppleStewItem
extends BowlFoodItem {
    public GoldenAppleStewItem(Item.Properties properties) {
        super(properties);
    }

    public InteractionResult m_6880_(ItemStack stack, Player player, LivingEntity entity, InteractionHand hand) {
        boolean[] tmp0 = new boolean[1];
        tmp0[0] = false;
        boolean[] flag = tmp0;
        entity.getCapability(WitherStormModCapabilities.WITHER_SICKNESS_TRACKER).ifPresent(GoldenAppleStewItem::lambda$interactLivingEntity$0 /* captured: entity, flag */);
        if (flag[0]) {
            if (!player.m_150110_().f_35937_) {
                stack.m_41774_(1);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    public ItemStack m_5922_(ItemStack stack, Level world, LivingEntity entity) {
        entity.getCapability(WitherStormModCapabilities.WITHER_SICKNESS_TRACKER).ifPresent(GoldenAppleStewItem::lambda$finishUsingItem$1 /* captured: entity */);
        return super.m_5922_(stack, world, entity);
    }
}
