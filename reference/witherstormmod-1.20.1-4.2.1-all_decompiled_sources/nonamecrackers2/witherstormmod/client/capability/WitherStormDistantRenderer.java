/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.capability;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.server.timings.TimeTracker;
import nonamecrackers2.witherstormmod.client.init.WitherStormModClientCapabilities;
import nonamecrackers2.witherstormmod.client.renderer.blockentity.AbstractSuperBeaconRenderer;
import nonamecrackers2.witherstormmod.client.renderer.entity.AbstractWitherStormRenderer;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.AbstractWitherStormModel;
import nonamecrackers2.witherstormmod.client.util.SuperBeaconDistantInstance;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import org.joml.Matrix4f;

public class WitherStormDistantRenderer {
    private final Int2ObjectMap<WitherStormEntity> stormsToRender = new Int2ObjectOpenHashMap();
    private final Minecraft minecraft;
    private final EntityRenderDispatcher manager;
    private final Map<BlockPos, SuperBeaconDistantInstance> superBeacons = (Map<BlockPos, SuperBeaconDistantInstance>)(Map)Maps.newHashMap();

    public WitherStormDistantRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.manager = minecraft.m_91290_();
    }

    public WitherStormDistantRenderer() {
        this.minecraft = null;
        this.manager = null;
    }

    public void tick() {
        ClientLevel world = this.minecraft.f_91073_;
        if (world != null) {
            world.m_46473_().m_6180_("distantWitherStorms");
            this.stormsToRender.forEach(this::lambda$tick$0);
            this.removeAllPendingEntityRemovals();
            world.m_46473_().m_7238_();
        }
    }

    public void tickEntity(WitherStormEntity entity) {
        entity.m_146867_();
        entity.f_19797_ = entity.f_19797_ + 1;
        this.minecraft.f_91073_.m_46473_().m_6521_(WitherStormDistantRenderer::lambda$tickEntity$1 /* captured: entity */);
        if (entity.canUpdate() && entity.m_9236_().m_6815_(entity.m_19879_()) == null) {
            entity.m_8119_();
        }
        this.minecraft.f_91073_.m_46473_().m_7238_();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void guardEntityTick(Consumer<WitherStormEntity> consumer, WitherStormEntity entity) {
        try {
            TimeTracker.ENTITY_UPDATE.trackStart(entity);
            consumer.accept(entity);
        }
        catch (Throwable t) {
            CrashReport report = CrashReport.m_127521_(t, "Distant Ticking WitherStormEntity");
            CrashReportCategory category = report.m_127514_("Trying to tick distant WitherStormEntity on client");
            entity.m_7976_(category);
            throw new ReportedException(report);
        }
        finally {
            TimeTracker.ENTITY_UPDATE.trackEnd(entity);
        }
        TimeTracker.ENTITY_UPDATE.trackEnd(entity);
    }

    public void removeAllPendingEntityRemovals() {
        ObjectIterator<Int2ObjectMap.Entry<WitherStormEntity>> iterator = (ObjectIterator<Int2ObjectMap.Entry<WitherStormEntity>>)(ObjectIterator)this.stormsToRender.int2ObjectEntrySet().iterator();
        while (true) {
            if (!iterator.hasNext()) break;
            Int2ObjectMap.Entry<WitherStormEntity> entry = (Int2ObjectMap.Entry<WitherStormEntity>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)iterator.next();
            WitherStormEntity entity = (WitherStormEntity)entry.getValue();
            if (!entity.m_213877_()) {
                continue;
            }
            iterator.remove();
        }
    }

    public void renderTick(PoseStack stack, MultiBufferSource.BufferSource buffer, float partialTicks, Frustum clippinghelper) {
        if (this.minecraft.f_91073_ != null) {
            GameRenderer renderer = this.minecraft.f_91063_;
            Camera camera = renderer.m_109153_();
            boolean distantFog = ((Boolean)WitherStormModConfig.CLIENT.distantFog.get()).booleanValue();
            Vec3 pos = camera.m_90583_();
            if (distantFog) {
                boolean flag = (this.minecraft.f_91073_.m_104583_().m_5781_(Mth.m_14107_(pos.f_82479_), Mth.m_14107_(pos.f_82480_))) || (!(!this.minecraft.f_91065_.m_93090_().m_93715_()));
                float f = renderer.m_109152_();
                FogRenderer.m_109018_(camera, partialTicks, this.minecraft.f_91073_, ((Integer)this.minecraft.f_91066_.m_231984_().m_231551_()).intValue(), 1f);
                FogRenderer.m_109036_();
                FogRenderer.m_234172_(camera, FogRenderer.FogMode.FOG_TERRAIN, Math.max(f - 16f, 32f), flag, partialTicks);
            }
            this.minecraft.f_91073_.m_46473_().m_6182_("distant_wither_storms");
            ObjectIterator var9 = this.stormsToRender.int2ObjectEntrySet().iterator();
            while (true) {
                if (!var9.hasNext()) break;
                Int2ObjectMap.Entry<WitherStormEntity> entry = (Int2ObjectMap.Entry<WitherStormEntity>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)var9.next();
                WitherStormEntity entity = (WitherStormEntity)entry.getValue();
                if (!this.manager.m_114397_(entity, clippinghelper, pos.f_82479_, pos.f_82480_, pos.f_82481_)) {
                    continue;
                }
                if (this.minecraft.f_91073_.m_6815_(entity.m_19879_()) != null) {
                    continue;
                }
                float f1 = Mth.m_14179_(partialTicks, entity.f_19859_, entity.m_146908_());
                double x = Mth.m_14139_((double)partialTicks, entity.f_19790_, entity.m_20185_());
                double y = Mth.m_14139_((double)partialTicks, entity.f_19791_, entity.m_20186_());
                double z = Mth.m_14139_((double)partialTicks, entity.f_19792_, entity.m_20189_());
                int packedLight = this.manager.m_114394_(entity, partialTicks);
                this.manager.m_114384_(entity, x - pos.f_82479_, y - pos.f_82480_, z - pos.f_82481_, f1, partialTicks, stack, buffer, packedLight);
            }
            this.renderStorms(clippinghelper, pos, partialTicks, stack, (MultiBufferSource)buffer, this::lambda$renderTick$2 /* captured: stack, buffer, partialTicks */);
            buffer.m_109911_();
            if (distantFog) {
                FogRenderer.m_109017_();
            }
            this.renderStorms(clippinghelper, pos, partialTicks, stack, (MultiBufferSource)buffer, this::lambda$renderTick$3 /* captured: partialTicks, stack, buffer */);
            this.renderStorms(clippinghelper, pos, partialTicks, stack, (MultiBufferSource)buffer, this::lambda$renderTick$4 /* captured: stack, partialTicks, buffer */);
            Iterator var9Reuse0 = this.superBeacons.entrySet().iterator();
            while (true) {
                if (!var9Reuse0.hasNext()) break;
                Map.Entry<BlockPos, SuperBeaconDistantInstance> entry = (Map.Entry<BlockPos, SuperBeaconDistantInstance>)(Map.Entry)(Map.Entry)var9Reuse0.next();
                SuperBeaconDistantInstance instance = (SuperBeaconDistantInstance)entry.getValue();
                stack.m_85836_();
                stack.m_85837_((double)instance.pos.m_123341_() - pos.f_82479_, (double)instance.pos.m_123342_() - pos.f_82480_, (double)instance.pos.m_123343_() - pos.f_82481_);
                float camDist = (float)(pos.m_82554_((Vec3)Vec3.m_82512_(instance.pos)) - (double)((float)((Integer)this.minecraft.f_91066_.m_231984_().m_231551_()).intValue() * 16f));
                float widthMul = (float)Math.max(1.0, (double)camDist * 0.01);
                AbstractSuperBeaconRenderer.renderBeam(instance.active, stack, instance.color, buffer, camDist > 0f ? 0f : partialTicks, camDist > 0f ? 0L : this.minecraft.f_91073_.m_46467_(), instance.beaconHeight, instance.beamWidth * widthMul, instance.outerBeamWidth * widthMul);
                stack.m_85849_();
            }
        }
    }

    private <T extends WitherStormEntity, M extends AbstractWitherStormModel<T>> void renderStorms(Frustum frustum, Vec3 cameraPos, float partialTicks, PoseStack stack, MultiBufferSource buffer, BiConsumer<T, AbstractWitherStormRenderer<T, M>> action) {
        ObjectIterator var7 = this.stormsToRender.int2ObjectEntrySet().iterator();
        while (true) {
            if (!var7.hasNext()) break;
            Int2ObjectMap.Entry<WitherStormEntity> entry = (Int2ObjectMap.Entry<WitherStormEntity>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)var7.next();
            T entity = (T)(WitherStormEntity)entry.getValue();
            if (!this.manager.m_114397_(entity, frustum, cameraPos.f_82479_, cameraPos.f_82480_, cameraPos.f_82481_)) {
                continue;
            }
            if (this.minecraft.f_91073_.m_6815_(entity.m_19879_()) != null) {
                continue;
            }
            AbstractWitherStormRenderer<T, M> renderer = (AbstractWitherStormRenderer<T, M>)(AbstractWitherStormRenderer)AbstractWitherStormRenderer.getRenderer(entity, this.manager);
            if (renderer == null) {
                continue;
            }
            double x = Mth.m_14139_((double)partialTicks, entity.f_19790_, entity.m_20185_());
            double y = Mth.m_14139_((double)partialTicks, entity.f_19791_, entity.m_20186_());
            double z = Mth.m_14139_((double)partialTicks, entity.f_19792_, entity.m_20189_());
            stack.m_85836_();
            stack.m_85837_(x - cameraPos.f_82479_, y - cameraPos.f_82480_, z - cameraPos.f_82481_);
            renderer.updateModel(entity);
            action.accept(entity, renderer);
            stack.m_85849_();
        }
    }

    public void addWitherStorm(int id, WitherStormEntity entity) {
        this.stormsToRender.put(id, entity);
    }

    public WitherStormEntity get(int id) {
        return (WitherStormEntity)this.stormsToRender.get(id);
    }

    public boolean contains(int id) {
        return this.stormsToRender.containsKey(id);
    }

    public Iterable<WitherStormEntity> getKnown() {
        return (Iterable<WitherStormEntity>)(Iterable)Iterables.unmodifiableIterable(this.stormsToRender.values());
    }

    public void addAndOrUpdateSuperBeacon(BlockPos pos, int[] color, boolean active, int beaconHeight, float beamWidth, float outerBeamWidth) {
        SuperBeaconDistantInstance instance = (SuperBeaconDistantInstance)this.superBeacons.computeIfAbsent(pos, WitherStormDistantRenderer::lambda$addAndOrUpdateSuperBeacon$5 /* captured: color */);
        instance.color = color;
        instance.active = active;
        instance.beaconHeight = beaconHeight;
        instance.beamWidth = beamWidth;
        instance.outerBeamWidth = outerBeamWidth;
    }

    public void removeSuperBeacon(BlockPos pos) {
        this.superBeacons.remove(pos);
    }

    public static List<WitherStormEntity> getAllStorms(ClientLevel level) {
        List<WitherStormEntity> storms = (List<WitherStormEntity>)(List)Lists.newArrayList();
        level.m_104735_().forEach(WitherStormDistantRenderer::lambda$getAllStorms$6 /* captured: storms */);
        level.getCapability(WitherStormModClientCapabilities.DISTANT_RENDERER).ifPresent(WitherStormDistantRenderer::lambda$getAllStorms$8 /* captured: storms */);
        return storms;
    }

    private static void setClipPlanes(Matrix4f mat, float near, float far) {
        mat.set(2, 2, -((far + near) / (far - near))).set(3, 2, -(2f * far * near / (far - near)));
    }
}
