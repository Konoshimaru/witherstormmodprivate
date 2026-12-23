/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Iterator;
import java.util.function.BiConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import nonamecrackers2.witherstormmod.client.renderer.entity.AbstractWitherStormRenderer;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.AbstractWitherStormModel;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public class WitherStormModRenderEvents {
    @SubscribeEvent
    public static void renderWitherStormPost(RenderLevelStageEvent event) {
        if (event.getStage().equals(RenderLevelStageEvent.Stage.AFTER_PARTICLES)) {
            Minecraft mc = Minecraft.m_91087_();
            ClientLevel world = mc.f_91073_;
            PoseStack stack = event.getPoseStack();
            MultiBufferSource.BufferSource buffer = mc.m_91269_().m_110104_();
            Vec3 pos = mc.f_91063_.m_109153_().m_90583_();
            Vec3 negPos = new Vec3(-pos.f_82479_, -pos.f_82480_, -pos.f_82481_);
            float partialTicks = event.getPartialTick();
            EntityRenderDispatcher manager = mc.m_91290_();
            boolean flag = (mc.f_91073_.m_104583_().m_5781_(Mth.m_14107_(pos.f_82479_), Mth.m_14107_(pos.f_82480_))) || (!(!mc.f_91065_.m_93090_().m_93715_()));
            FogRenderer.m_109018_((Camera)mc.f_91063_.m_109153_(), partialTicks, world, ((Integer)mc.f_91066_.m_231984_().m_231551_()).intValue(), mc.f_91063_.m_109131_(partialTicks));
            FogRenderer.m_109036_();
            if (((Integer)mc.f_91066_.m_231984_().m_231551_()).intValue() >= 4) {
                FogRenderer.m_234172_((Camera)mc.f_91063_.m_109153_(), FogRenderer.FogMode.FOG_TERRAIN, Math.max(mc.f_91063_.m_109152_() - 16f, 32f), flag, partialTicks);
            }
            WitherStormModRenderEvents.renderStorms(manager, world, stack, partialTicks, negPos, (MultiBufferSource)buffer, WitherStormModRenderEvents::lambda$renderWitherStormPost$0 /* captured: stack, buffer, partialTicks, manager */);
            buffer.m_109911_();
            FogRenderer.m_109017_();
            WitherStormModRenderEvents.renderStorms(manager, world, stack, partialTicks, negPos, (MultiBufferSource)buffer, WitherStormModRenderEvents::lambda$renderWitherStormPost$1 /* captured: manager, partialTicks, stack, buffer */);
            buffer.m_109911_();
            WitherStormModRenderEvents.renderStorms(manager, world, stack, partialTicks, negPos, (MultiBufferSource)buffer, WitherStormModRenderEvents::lambda$renderWitherStormPost$2 /* captured: stack, partialTicks, mc, buffer */);
            buffer.m_109911_();
        }
    }

    private static <T extends WitherStormEntity, M extends AbstractWitherStormModel<T>> void renderStorms(EntityRenderDispatcher manager, ClientLevel world, PoseStack stack, float partialTicks, Vec3 negPos, MultiBufferSource buffer, BiConsumer<T, AbstractWitherStormRenderer<T, M>> action) {
        Iterator var7 = world.m_104735_().iterator();
        while (true) {
            if (!var7.hasNext()) break;
            Entity entity = (Entity)var7.next();
            if (!(entity instanceof WitherStormEntity)) {
                continue;
            }
            T storm = (T)(WitherStormEntity)entity;
            AbstractWitherStormRenderer<T, M> renderer = (AbstractWitherStormRenderer<T, M>)(AbstractWitherStormRenderer)AbstractWitherStormRenderer.getRenderer(storm, manager);
            if (renderer == null) {
                continue;
            }
            stack.m_85836_();
            double x = Mth.m_14139_((double)partialTicks, storm.f_19790_, storm.m_20185_());
            double y = Mth.m_14139_((double)partialTicks, storm.f_19791_, storm.m_20186_());
            double z = Mth.m_14139_((double)partialTicks, storm.f_19792_, storm.m_20189_());
            stack.m_85837_(negPos.f_82479_, negPos.f_82480_, negPos.f_82481_);
            stack.m_85837_(x, y, z);
            renderer.updateModel(storm);
            action.accept(storm, renderer);
            stack.m_85849_();
        }
    }
}
