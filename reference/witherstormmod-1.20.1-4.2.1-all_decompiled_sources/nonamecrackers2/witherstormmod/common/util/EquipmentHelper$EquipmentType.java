/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.util;

import net.minecraft.world.item.Item;

class EquipmentHelper$EquipmentType {
    private final Item item;
    private final int rarity;

    public EquipmentHelper$EquipmentType(Item item, int rarity) {
        this.item = item;
        this.rarity = rarity;
    }

    public Item getItem() {
        return this.item;
    }

    public int getRarity() {
        return this.rarity;
    }
}
