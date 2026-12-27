/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head;

import com.google.common.collect.ImmutableList;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.AdditionalHead;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.MainHead;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.WitherStormHead;
import nonamecrackers2.witherstormmod.common.util.HeadConfiguration;

public class HeadManager {
    public static final int TOTAL_HEADS = 3;
    public static final List<EntityDataAccessor<Boolean>> HEAD_ROARS = HeadManager.createDataAccessors(HeadManager::lambda$static$1);
    public static final List<EntityDataAccessor<Boolean>> HEADS_BITING = HeadManager.createDataAccessors(HeadManager::lambda$static$3);
    public static final List<EntityDataAccessor<Optional<Vec3>>> TARGETS = HeadManager.createDataAccessors(HeadManager::lambda$static$4);
    public static final List<EntityDataAccessor<Integer>> HURT_HEAD_TIME = HeadManager.createDataAccessors(HeadManager::lambda$static$6);
    public static final List<EntityDataAccessor<Integer>> INJURE_ATTEMPT_COOLDOWN = HeadManager.createDataAccessors(HeadManager::lambda$static$8);
    public static final List<EntityDataAccessor<Integer>> LOOK_STEPS = HeadManager.createDataAccessors(HeadManager::lambda$static$10);
    public static final EntityDataAccessor<Integer> INJURY_TIME = WitherStormEntity.registerDataAccessor(EntityDataSerializers.f_135028_, HeadManager::lambda$static$11);
    private static final EntityDataAccessor<Boolean> OTHER_HEADS_DISABLED = WitherStormEntity.registerDataAccessor(EntityDataSerializers.f_135035_, HeadManager::lambda$static$12);
    private final List<HeadConfiguration> configurations;
    private final WitherStormEntity storm;
    private final Int2ObjectMap<WitherStormHead> heads = new Int2ObjectOpenHashMap();

    public HeadManager(WitherStormEntity storm, List<HeadConfiguration> configurations) {
        this.storm = storm;
        if (configurations.isEmpty()) {
            throw new IllegalArgumentException("Head configurations cannot be empty!");
        }
        this.configurations = configurations;
        this.heads.put(0, new MainHead(storm, 0));
        int i = 1;
        while (true) {
            if (i >= storm.getTotalHeads()) break;
            this.heads.put(i, new AdditionalHead(storm, i));
            i++;
        }
    }

    private static <T> List<EntityDataAccessor<T>> createDataAccessors(Supplier<EntityDataAccessor<T>> registrar) {
        ImmutableList.Builder<EntityDataAccessor<T>> list = (ImmutableList.Builder<EntityDataAccessor<T>>)(ImmutableList.Builder)ImmutableList.builderWithExpectedSize(3);
        for (int i = 0; i < 3; i++) {
            list.add((EntityDataAccessor)registrar.get());
        }
        return (List<EntityDataAccessor<T>>)(List)list.build();
    }

    public void update(int phase) {
        if (phase > 3) {
            this.setHeadInjuryTime(720);
        } else {
            this.setHeadInjuryTime(180);
        }
        this.heads.forEach(HeadManager::lambda$update$13 /* captured: phase */);
    }

    public void baseTick() {
        this.heads.forEach(this::lambda$baseTick$14);
    }

    public void tick() {
        this.heads.forEach(HeadManager::lambda$tick$15);
    }

    public void aiStep() {
        this.heads.forEach(HeadManager::lambda$aiStep$16);
    }

    public void customServerAiStep() {
        this.heads.forEach(HeadManager::lambda$customServerAiStep$17);
    }

    private HeadConfiguration findCurrentConfig() {
        Iterator var1 = this.configurations.iterator();
        while (true) {
            if (!var1.hasNext()) break;
            HeadConfiguration configuration = (HeadConfiguration)var1.next();
            if (!configuration.predicate().test(this.storm)) {
                continue;
            }
            return configuration;
        }
        return (HeadConfiguration)this.configurations.get(0);
    }

    public WitherStormHead getHead(int index) {
        return (WitherStormHead)Objects.requireNonNull((WitherStormHead)this.heads.get(index), "No head exists with index " + index);
    }

    public List<WitherStormHead> getHeads() {
        return (List<WitherStormHead>)(List)ImmutableList.copyOf(this.heads.values());
    }

    public List<AdditionalHead> getOtherHeads() {
        return (List<AdditionalHead>)(List)this.heads.values().stream().filter(HeadManager::lambda$getOtherHeads$18).map(HeadManager::lambda$getOtherHeads$19).toList();
    }

    public PackedHeadRots packHeadRotations() {
        byte[] xHeadsRot = new byte[this.heads.size()];
        byte[] yHeadsRot = new byte[this.heads.size()];
        Iterator var3 = ((List<WitherStormHead>)(List)this.getHeads()).iterator();
        while (true) {
            if (!var3.hasNext()) break;
            WitherStormHead head = (WitherStormHead)var3.next();
            if (!head.syncHeadRotations()) {
                continue;
            }
            xHeadsRot[head.getIndex()] = (byte)Mth.m_14143_(head.getHeadXRot() * 256f / 360f);
            yHeadsRot[head.getIndex()] = (byte)Mth.m_14143_(head.getHeadYRot() * 256f / 360f);
        }
        return new PackedHeadRots(xHeadsRot, yHeadsRot);
    }

    public void updateHeadsFromPacked(PackedHeadRots rots) {
        int i = 0;
        while (true) {
            if (i >= this.heads.size()) break;
            WitherStormHead head = (WitherStormHead)this.heads.get(i);
            if (!head.syncHeadRotations()) {
                i++;
                continue;
            }
            float xRot = PackedHeadRots.unpack(rots.xRots[i]);
            float yRot = PackedHeadRots.unpack(rots.yRots[i]);
            head.setHeadXRot(xRot);
            head.setHeadYRot(yRot);
            i++;
        }
    }

    public boolean areOtherHeadsDisabled() {
        return ((Boolean)this.storm.m_20088_().m_135370_(OTHER_HEADS_DISABLED)).booleanValue();
    }

    public void setOtherHeadsDisabled(boolean value) {
        this.storm.m_20088_().m_135381_(OTHER_HEADS_DISABLED, Boolean.valueOf(value));
        this.storm.getSegmentsManager().ifPresent(HeadManager::lambda$setOtherHeadsDisabled$20 /* captured: value */);
    }

    public void setHeadInjuryTime(int time) {
        this.storm.m_20088_().m_135381_(INJURY_TIME, Integer.valueOf(time));
    }

    public int getHeadInjuryTime() {
        return ((Integer)this.storm.m_20088_().m_135370_(INJURY_TIME)).intValue();
    }

    public static void bootstrap() {
    }
}
