/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredPhlegmBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredPhlegmMenu;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

class WitheredPhlegmBlockEntity$1
extends ContainerOpenersCounter {
    WitheredPhlegmBlockEntity$1() {
    }

    protected void m_142148_(Level level, BlockPos pos, BlockState state, int i, int i2) {
    }

    protected void m_142292_(Level level, BlockPos pos, BlockState state) {
        WitheredPhlegmBlockEntity.this.playSound((SoundEvent)WitherStormModSoundEvents.WITHERED_PHLEGM_BLOCK_OPEN.get());
    }

    protected void m_142289_(Level level, BlockPos pos, BlockState state) {
        WitheredPhlegmBlockEntity.this.playSound((SoundEvent)WitherStormModSoundEvents.WITHERED_PHLEGM_BLOCK_CLOSE.get());
    }

    protected boolean m_142718_(Player player) {
        AbstractContainerMenu var3 = player.f_36096_;
        if (var3 instanceof WitheredPhlegmMenu) {
            WitheredPhlegmMenu menu = (WitheredPhlegmMenu)var3;
            return menu.getContainer() == WitheredPhlegmBlockEntity.this;
        }
        return false;
    }
}
