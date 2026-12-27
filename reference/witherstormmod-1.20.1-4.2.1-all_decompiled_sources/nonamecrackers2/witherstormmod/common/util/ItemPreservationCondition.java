/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.util;

import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public enum ItemPreservationCondition {
    public static final ItemPreservationCondition ANY_WITHER_STORM_DEATH = new ItemPreservationCondition("ANY_WITHER_STORM_DEATH", 0, ItemPreservationCondition::lambda$static$0, false);
    public static final ItemPreservationCondition CHOMPED_OR_KILLED_NEAR_HEAD = new ItemPreservationCondition("CHOMPED_OR_KILLED_NEAR_HEAD", 1, ItemPreservationCondition::lambda$static$1, false);
    public static final ItemPreservationCondition CHOMPED = new ItemPreservationCondition("CHOMPED", 2, ItemPreservationCondition::lambda$static$2, true);
    public static final ItemPreservationCondition DISABLED = new ItemPreservationCondition("DISABLED", 3, ItemPreservationCondition::lambda$static$3, true);
    private final BiFunction<WitherStormEntity, LivingEntity, Vec3> posGetter;
    private boolean useDirectEntity;
    private static final /* synthetic */ ItemPreservationCondition[] $VALUES;

    public static ItemPreservationCondition[] values() {
        return (ItemPreservationCondition[])$VALUES.clone();
    }

    public static ItemPreservationCondition valueOf(String name) {
        return (ItemPreservationCondition)Enum.valueOf(ItemPreservationCondition.class, name);
    }

    private ItemPreservationCondition(BiFunction<WitherStormEntity, LivingEntity, Vec3> posGetter, boolean useDirectEntity) {
        this.posGetter = posGetter;
        this.useDirectEntity = useDirectEntity;
    }

    public @Nullable Vec3 getPos(WitherStormEntity storm, LivingEntity entity) {
        return (Vec3)this.posGetter.apply(storm, entity);
    }

    public boolean useDirectEntity() {
        return this.useDirectEntity;
    }

    private static @Nullable Vec3 pos(WitherStormEntity storm, LivingEntity entity, boolean entityPosIfTooFarAway) {
        Vec3 closest = null;
        double distance = -1.0;
        Vec3 eyePos = entity.m_146892_();
        int i = 0;
        while (true) {
            if (i >= storm.getTotalHeads()) break;
            Vec3 pos = storm.getHeadPos(i);
            double d = pos.m_82554_(eyePos);
            if (distance == -1.0 || distance > d) {
                if (d >= 30.0) {
                    i++;
                    continue;
                }
                distance = d;
                closest = pos;
            }
            i++;
        }
        if (!(!entityPosIfTooFarAway) && (!(closest != null))) {
            return eyePos;
        }
        return closest;
    }

    private static /* synthetic */ ItemPreservationCondition[] $values() {
        ItemPreservationCondition[] tmp0 = new ItemPreservationCondition[4];
        tmp0[0] = ANY_WITHER_STORM_DEATH;
        tmp0[1] = CHOMPED_OR_KILLED_NEAR_HEAD;
        tmp0[2] = CHOMPED;
        tmp0[3] = DISABLED;
        return tmp0;
    }

    static {
        $VALUES = ItemPreservationCondition.$values();
    }
}
