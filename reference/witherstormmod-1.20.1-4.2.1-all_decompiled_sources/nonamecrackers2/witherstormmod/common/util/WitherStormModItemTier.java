/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.util;

import java.util.function.Supplier;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

public enum WitherStormModItemTier
implements Tier {
    public static final WitherStormModItemTier WOOD_CMD = new WitherStormModItemTier("WOOD_CMD", 0, 5, 0, 3.5f, 3.75f, 32, WitherStormModItemTier::lambda$static$0);
    public static final WitherStormModItemTier STONE_CMD = new WitherStormModItemTier("STONE_CMD", 1, 3, 0, 16f, 5.25f, 5, WitherStormModItemTier::lambda$static$1);
    public static final WitherStormModItemTier IRON_CMD = new WitherStormModItemTier("IRON_CMD", 2, 5, 0, 8f, 6.5f, 10, WitherStormModItemTier::lambda$static$2);
    public static final WitherStormModItemTier GOLD_CMD = new WitherStormModItemTier("GOLD_CMD", 3, 1, 0, 32f, 2.5f, 64, WitherStormModItemTier::lambda$static$3);
    public static final WitherStormModItemTier COMMAND_BLOCK = new WitherStormModItemTier("COMMAND_BLOCK", 4, 5, 0, 14f, 6f, 15, WitherStormModItemTier::lambda$static$4);
    public static final WitherStormModItemTier EYE_OF_THE_STORM = new WitherStormModItemTier("EYE_OF_THE_STORM", 5, 5, 0, 12f, 7.5f, 25, WitherStormModItemTier::lambda$static$5);
    public static final WitherStormModItemTier FORMIDI_BLADE = new WitherStormModItemTier("FORMIDI_BLADE", 6, 5, 0, 12f, 6f, 15, WitherStormModItemTier::lambda$static$6);
    private final int level;
    private final int uses;
    private final float speed;
    private final float damage;
    private final int enchantmentValue;
    private final Supplier<Ingredient> repairIngredient;
    private static final /* synthetic */ WitherStormModItemTier[] $VALUES;

    public static WitherStormModItemTier[] values() {
        return (WitherStormModItemTier[])$VALUES.clone();
    }

    public static WitherStormModItemTier valueOf(String name) {
        return (WitherStormModItemTier)Enum.valueOf(WitherStormModItemTier.class, name);
    }

    private WitherStormModItemTier(int level, int uses, float speed, float damage, int enchantmentValue, Supplier<Ingredient> ingredient) {
        this.level = level;
        this.uses = uses;
        this.speed = speed;
        this.damage = damage;
        this.enchantmentValue = enchantmentValue;
        this.repairIngredient = ingredient;
    }

    public int m_6609_() {
        return this.uses;
    }

    public float m_6624_() {
        return this.speed;
    }

    public float m_6631_() {
        return this.damage;
    }

    public int m_6604_() {
        return this.level;
    }

    public int m_6601_() {
        return this.enchantmentValue;
    }

    public Ingredient m_6282_() {
        return (Ingredient)this.repairIngredient.get();
    }

    private static /* synthetic */ WitherStormModItemTier[] $values() {
        WitherStormModItemTier[] tmp0 = new WitherStormModItemTier[7];
        tmp0[0] = WOOD_CMD;
        tmp0[1] = STONE_CMD;
        tmp0[2] = IRON_CMD;
        tmp0[3] = GOLD_CMD;
        tmp0[4] = COMMAND_BLOCK;
        tmp0[5] = EYE_OF_THE_STORM;
        tmp0[6] = FORMIDI_BLADE;
        return tmp0;
    }

    static {
        $VALUES = WitherStormModItemTier.$values();
    }
}
