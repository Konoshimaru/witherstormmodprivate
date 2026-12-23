package nonamecrackers2.witherstormmod.common.blockentity.inventory;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMenuTypes;

public class WitheredBeaconMenu extends AbstractContainerMenu {
    private final WitheredBeaconBlockEntity beacon;
    private final ContainerData data;

    public WitheredBeaconMenu(int id, Inventory inventory, WitheredBeaconBlockEntity beacon, ContainerData data) {
        super(WitherStormModMenuTypes.SUPER_BEACON.get(), id);
        this.beacon = beacon;
        this.data = data;
        addDataSlots(data);
    }

    public WitheredBeaconMenu(int id, Inventory inventory) {
        this(id, inventory, null, new SimpleContainerData(4));
    }

    @Override public boolean stillValid(Player player) {
        return beacon != null && beacon.stillValid(player);
    }

    @Override public boolean clickMenuButton(Player player, int id) {
        if (beacon == null) return false;
        if (id >= 8 && id < 8 + WitheredBeaconBlockEntity.getValidEffects().length) {
            if (!player.level().isClientSide)
                beacon.setSelectedEffect(WitheredBeaconBlockEntity.getValidEffects()[id - 8]);
            return true;
        }
        if (id == 16) {
            if (!player.level().isClientSide) beacon.clearSelectedEffect();
            return true;
        }
        if (id == 17) {
            if (!player.level().isClientSide) beacon.toggleWorkingArea();
            return true;
        }
        return false;
    }

    public int getBeaconLevel() { return data.get(0); }
    public int getSelectedEffectId() { return data.get(1); }
    public boolean isShowingWorkingArea() { return data.get(2) != 0; }
    public int getEffectCooldown() { return data.get(3); }
    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
}