/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item.crafting;

import com.google.gson.JsonObject;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.StringRepresentable;
import nonamecrackers2.witherstormmod.common.blockentity.SuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.item.crafting.SuperBeaconRecipe;

public enum SuperBeaconRecipe$Condition
implements StringRepresentable {
    public static final SuperBeaconRecipe.Condition NONE = new SuperBeaconRecipe.Condition("NONE", 0, "none", null, SuperBeaconRecipe.Condition::lambda$static$0);
    public static final SuperBeaconRecipe.Condition MAIN_ACTIVATED = new SuperBeaconRecipe.Condition("MAIN_ACTIVATED", 1, "main_activated", "witherstormmod.jei.super_beacon.requiresMainActivated", SuperBeaconRecipe.Condition::lambda$static$1);
    public static final SuperBeaconRecipe.Condition FULL_SUPPORTS = new SuperBeaconRecipe.Condition("FULL_SUPPORTS", 2, "all_supports", "witherstormmod.jei.super_beacon.requiresAllSupports", SuperBeaconRecipe.Condition::lambda$static$2);
    public static final SuperBeaconRecipe.Condition FULLY_COMLETED = new SuperBeaconRecipe.Condition("FULLY_COMLETED", 3, "fully_completed", "witherstormmod.jei.super_beacon.requiresFullBeacon", SuperBeaconRecipe.Condition::lambda$static$3);
    private final String name;
    @Nullable
    private final String description;
    private final Predicate<SuperBeaconBlockEntity> predicate;
    private static final /* synthetic */ SuperBeaconRecipe.Condition[] $VALUES;

    public static SuperBeaconRecipe.Condition[] values() {
        return (SuperBeaconRecipe.Condition[])$VALUES.clone();
    }

    public static SuperBeaconRecipe.Condition valueOf(String name) {
        return (SuperBeaconRecipe.Condition)Enum.valueOf(SuperBeaconRecipe.Condition.class, name);
    }

    private SuperBeaconRecipe$Condition(String name, String description, Predicate<SuperBeaconBlockEntity> predicate) {
        this.name = name;
        this.description = description;
        this.predicate = predicate;
    }

    public String m_7912_() {
        return this.name;
    }

    public boolean canCraft(SuperBeaconBlockEntity entity) {
        return this.predicate.test(entity);
    }

    public String getDescription() {
        return this.description;
    }

    public static SuperBeaconRecipe.Condition fromJson(JsonObject object, String name) {
        if (object.has(name)) {
            String id = GsonHelper.m_13906_(object, name);
            for (SuperBeaconRecipe.Condition value : SuperBeaconRecipe.Condition.values()) {
                if (!(value.name.equals(id))) continue;
                return value;
            }
        }
        return NONE;
    }

    private static /* synthetic */ SuperBeaconRecipe.Condition[] $values() {
        SuperBeaconRecipe.Condition[] tmp0 = new SuperBeaconRecipe.Condition[4];
        tmp0[0] = NONE;
        tmp0[1] = MAIN_ACTIVATED;
        tmp0[2] = FULL_SUPPORTS;
        tmp0[3] = FULLY_COMLETED;
        return tmp0;
    }

    static {
        $VALUES = SuperBeaconRecipe.Condition.$values();
    }
}
