/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.util;

import com.mojang.datafixers.util.Pair;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.entity.WitherStormBase;

public class TractorBeamHelper {
    public static <T extends LivingEntity & WitherStormBase> Pair<Boolean, Integer> isInsideTractorBeam(Entity target, T entity, double radius) {
        return (Pair<Boolean, Integer>)(Pair)TractorBeamHelper.isInsideTractorBeam((Vec3)target.m_20182_(), entity, radius);
    }

    public static <T extends LivingEntity & WitherStormBase> Pair<Boolean, Integer> isInsideTractorBeam(Vec3 target, T entity, double radius) {
        int i = 0;
        while (true) {
            if (i >= ((WitherStormBase)entity).getTotalHeads()) break;
            if (TractorBeamHelper.isInsideTractorBeam((Vec3)target, entity, radius, i)) {
                return (Pair<Boolean, Integer>)(Pair)Pair.of(Boolean.valueOf(true), Integer.valueOf(i));
            }
            i++;
        }
        return (Pair<Boolean, Integer>)(Pair)Pair.of(Boolean.valueOf(false), Integer.valueOf(-1));
    }

    public static <T extends LivingEntity & WitherStormBase> boolean isInsideTractorBeam(Entity target, T entity, double radius, int head) {
        return TractorBeamHelper.isInsideTractorBeam((Vec3)target.m_20182_(), entity, radius, head);
    }

    public static <T extends LivingEntity & WitherStormBase> boolean isInsideTractorBeam(Vec3 target, T entity, double radius, int head) {
        if (!((WitherStormBase)entity).tractorBeamActive(head)) {
            return false;
        }
        Vec3 pos = TractorBeamHelper.calculateClosestPoint(target, entity, head);
        double distance = Math.sqrt(target.m_82557_(pos));
        double distanceFromHead = Math.sqrt(target.m_82557_((Vec3)((WitherStormBase)entity).getHeadPos(head)));
        if (distance > radius * ((distanceFromHead + 30.0) * 0.014)) {
            return false;
        }
        return true;
    }

    public static <T extends LivingEntity & WitherStormBase> Vec3 calculateClosestPoint(Vec3 target, T entity, int head) {
        return TractorBeamHelper.calculateClosestPoint(target, entity, head, 0.0);
    }

    public static <T extends LivingEntity & WitherStormBase> Vec3 calculateClosestPoint(Vec3 target, T entity, int head, double distanceOffset) {
        float x = ((WitherStormBase)entity).getHeadXRot(head);
        float y = ((WitherStormBase)entity).getHeadYRot(head);
        Vec3 headPos = ((WitherStormBase)entity).getHeadPos(head);
        double cutoff = ((WitherStormBase)entity).getTractorBeamCutoffDistance(head);
        float distanceToHead = (float)(headPos.m_82554_(target) + distanceOffset);
        if (cutoff != -1.0) {
            distanceToHead = Mth.m_14036_(distanceToHead, 0f, (float)cutoff);
        }
        return headPos.m_82549_(((WitherStormBase)entity).getViewVector(x, y, distanceToHead));
    }

    public static Vec3 calculateClosestPoint(Entity target, LivingEntity entity) {
        Vec3 headPos = entity.m_146892_();
        float distanceToHead = (float)headPos.m_82554_((Vec3)target.m_20182_());
        Vec3 closest = headPos.m_82549_(TractorBeamHelper.getViewVector(entity).m_82490_((double)distanceToHead));
        BlockHitResult ray = target.m_9236_().m_45547_(new ClipContext(headPos, closest, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null));
        return ray.m_82450_();
    }

    private static Vec3 getViewVector(LivingEntity entity) {
        float xRot = entity.m_146909_() * 0.017453292f;
        float yRot = -entity.f_20885_ * 0.017453292f;
        float cosY = Mth.m_14089_(yRot);
        float sinY = Mth.m_14031_(yRot);
        float cosX = Mth.m_14089_(xRot);
        float sinX = Mth.m_14031_(xRot);
        return new Vec3((double)(sinY * cosX), (double)-sinX, (double)(cosY * cosX));
    }
}
