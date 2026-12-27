/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.blockentity;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.blockentity.AbstractSuperBeaconBlockEntity;

public enum AbstractSuperBeaconBlockEntity$Color {
    public static final AbstractSuperBeaconBlockEntity.Color AQUA = new AbstractSuperBeaconBlockEntity.Color("AQUA", 0, ImmutableSet.of(MobEffects.f_19611_, MobEffects.f_19608_, MobEffects.f_19598_), AbstractSuperBeaconBlockEntity.Color::lambda$static$0, 5, 255, 255);
    public static final AbstractSuperBeaconBlockEntity.Color GREEN = new AbstractSuperBeaconBlockEntity.Color("GREEN", 1, ImmutableSet.of(MobEffects.f_19596_, MobEffects.f_19593_, MobEffects.f_19603_), AbstractSuperBeaconBlockEntity.Color::lambda$static$1, 26, 255, 0);
    public static final AbstractSuperBeaconBlockEntity.Color GRAY = new AbstractSuperBeaconBlockEntity.Color("GRAY", 2, ImmutableSet.of(MobEffects.f_19600_, MobEffects.f_19609_, MobEffects.f_19607_), AbstractSuperBeaconBlockEntity.Color::lambda$static$2, 255, 255, 255);
    public static final AbstractSuperBeaconBlockEntity.Color RED = new AbstractSuperBeaconBlockEntity.Color("RED", 3, ImmutableSet.of(MobEffects.f_19606_, MobEffects.f_19605_, MobEffects.f_19618_), AbstractSuperBeaconBlockEntity.Color::lambda$static$3, 240, 39, 7);
    private final Set<MobEffect> validEffects;
    private final Predicate<BlockState> block;
    private final int r;
    private final int g;
    private final int b;
    private static final /* synthetic */ AbstractSuperBeaconBlockEntity.Color[] $VALUES;

    public static AbstractSuperBeaconBlockEntity.Color[] values() {
        return (AbstractSuperBeaconBlockEntity.Color[])$VALUES.clone();
    }

    public static AbstractSuperBeaconBlockEntity.Color valueOf(String name) {
        return (AbstractSuperBeaconBlockEntity.Color)Enum.valueOf(AbstractSuperBeaconBlockEntity.Color.class, name);
    }

    private AbstractSuperBeaconBlockEntity$Color(Set<MobEffect> effects, Predicate<BlockState> block, int r, int g, int b) {
        this.validEffects = effects;
        this.block = block;
        this.r = r;
        this.g = g;
        this.b = b;
    }

    public boolean isValidBaseBlock(BlockState block) {
        return this.block.test(block);
    }

    public int getRed() {
        return this.r;
    }

    public int getGreen() {
        return this.g;
    }

    public int getBlue() {
        return this.b;
    }

    public Set<MobEffect> getValidEffects() {
        return (Set<MobEffect>)(Set)this.validEffects;
    }

    private static /* synthetic */ AbstractSuperBeaconBlockEntity.Color[] $values() {
        AbstractSuperBeaconBlockEntity.Color[] tmp0 = new AbstractSuperBeaconBlockEntity.Color[4];
        tmp0[0] = AQUA;
        tmp0[1] = GREEN;
        tmp0[2] = GRAY;
        tmp0[3] = RED;
        return tmp0;
    }

    static {
        $VALUES = AbstractSuperBeaconBlockEntity.Color.$values();
    }
}
