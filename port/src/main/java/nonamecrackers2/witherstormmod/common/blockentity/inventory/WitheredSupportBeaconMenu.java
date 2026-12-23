package nonamecrackers2.witherstormmod.common.blockentity.inventory;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredSupportBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMenuTypes;

import java.util.List;

public class WitheredSupportBeaconMenu extends AbstractContainerMenu {
    private final WitheredSupportBeaconBlockEntity beacon;
    private final ContainerData data;

    public WitheredSupportBeaconMenu(int id, Inventory inventory, WitheredSupportBeaconBlockEntity beacon,
                                     ContainerData data) {
        super(WitherStormModMenuTypes.SUPER_SUPPORT_BEACON.get(), id);
        this.beacon = beacon;
        this.data = data;
        addDataSlots(data);
    }

    public WitheredSupportBeaconMenu(int id, Inventory inventory) {
        this(id, inventory, null, new SimpleContainerData(4));
    }

    @Override public boolean stillValid(Player player) {
        return beacon != null && !beacon.isRemoved()
            && player.distanceToSqr(beacon.getBlockPos().getX() + 0.5D,
                beacon.getBlockPos().getY() + 0.5D, beacon.getBlockPos().getZ() + 0.5D) <= 64.0D;
    }

    @Override public boolean clickMenuButton(Player player, int id) {
        if (beacon == null)
            return false;
        if (id >= 5 && id < 5 + beacon.getValidEffects().size()) {
            if (!player.level().isClientSide)
                beacon.setSelectedEffect(beacon.getValidEffects().get(id - 5));
            return true;
        }
        if (id == 3) {
            if (!player.level().isClientSide) beacon.clearSelectedEffect();
            return true;
        }
        if (id == 4) {
            if (!player.level().isClientSide) beacon.toggleWorkingArea();
            return true;
        }
        return false;
    }

    public int getBeaconLevel() { return data.get(0); }
    public int getCooldown() { return data.get(3); }
    public int getSelectedEffectId() { return data.get(1); }
    public boolean isShowingWorkingArea() { return data.get(2) != 0; }
    public int getColor() { return beacon == null ? -1 : beacon.getColor(); }
    public List<MobEffect> getValidEffects() { return beacon == null ? List.of() : beacon.getValidEffects(); }

    public MobEffect getSelectedEffect() {
        int id = getSelectedEffectId();
        return id < 0 ? null : BuiltInRegistries.MOB_EFFECT.byId(id);
    }

    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
}
