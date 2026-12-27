/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.ultimatetarget;

import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.ultimatetarget.UltimateTargetManager;

public enum UltimateTargetManager$TargetingType {
    public static final UltimateTargetManager.TargetingType NEAREST = new UltimateTargetManager.TargetingType.1("NEAREST", 0);
    public static final UltimateTargetManager.TargetingType FARTHEST = new UltimateTargetManager.TargetingType.2("FARTHEST", 1);
    public static final UltimateTargetManager.TargetingType GROUP = new UltimateTargetManager.TargetingType.3("GROUP", 2);
    public static final UltimateTargetManager.TargetingType NONE = new UltimateTargetManager.TargetingType.4("NONE", 3);
    public static final UltimateTargetManager.TargetingType RANDOM_STROLL = new UltimateTargetManager.TargetingType.5("RANDOM_STROLL", 4);
    public static final UltimateTargetManager.TargetingType RANDOM_PLAYER = new UltimateTargetManager.TargetingType.6("RANDOM_PLAYER", 5);
    public static final UltimateTargetManager.TargetingType RANDOMIZED = new UltimateTargetManager.TargetingType.7("RANDOMIZED", 6);
    public static final UltimateTargetManager.TargetingType RANDOM_STROLL_NEAR_PLAYER = new UltimateTargetManager.TargetingType.8("RANDOM_STROLL_NEAR_PLAYER", 7);
    private static final /* synthetic */ UltimateTargetManager.TargetingType[] $VALUES;

    public static UltimateTargetManager.TargetingType[] values() {
        return (UltimateTargetManager.TargetingType[])$VALUES.clone();
    }

    public static UltimateTargetManager.TargetingType valueOf(String name) {
        return (UltimateTargetManager.TargetingType)Enum.valueOf(UltimateTargetManager.TargetingType.class, name);
    }

    private UltimateTargetManager$TargetingType() {
    }

    public abstract @Nullable ServerPlayer getPlayer(UltimateTargetManager var1, WitherStormEntity var2, List<ServerPlayer> var3, Predicate<Entity> var4);

    private static /* synthetic */ UltimateTargetManager.TargetingType[] $values() {
        UltimateTargetManager.TargetingType[] tmp0 = new UltimateTargetManager.TargetingType[8];
        tmp0[0] = NEAREST;
        tmp0[1] = FARTHEST;
        tmp0[2] = GROUP;
        tmp0[3] = NONE;
        tmp0[4] = RANDOM_STROLL;
        tmp0[5] = RANDOM_PLAYER;
        tmp0[6] = RANDOMIZED;
        tmp0[7] = RANDOM_STROLL_NEAR_PLAYER;
        return tmp0;
    }

    static {
        $VALUES = UltimateTargetManager.TargetingType.$values();
    }
}
