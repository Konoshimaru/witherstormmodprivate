package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import org.joml.Matrix4f;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.WitherBossRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormCommandBlockModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormHunchbackModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormHunchback1_1Model;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormHunchback1_2Model;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormGrowingHunchbackModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormHunchback2_1Model;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormPregnantHunchbackModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormHunchback3_1Model;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormHunchback3_2Model;import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormDestroyerModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormIntermediateEvolvedDestroyerModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormEvolvedDestroyerModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormIntermediateDevourerModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormDevourerModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormIntermediateEvolvedDevourerModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormEvolvedDevourerModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormDismantledModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.AbstractWitherStormModel;
import nonamecrackers2.witherstormmod.common.config.FormidibombClientConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/**
 * Every phase uses the real storm models. The phase 4+ meshes are loaded from recorded data files (see MassModelData).
 */
public class WitherStormRenderer extends WitherBossRenderer {
   private static final String DIR = "textures/entity/wither_storm/";
   private static final ResourceLocation MAIN = tex("wither_storm.png");
   private static final ResourceLocation INVULNERABLE = tex("wither_storm_invulnerable.png");
   private static final ResourceLocation EMISSIVE = tex("wither_storm_emissive_decal.png");

   private final WitherStormCommandBlockModel<WitherStormEntity> p0;
   private final WitherStormHunchbackModel<WitherStormEntity> p1;
   private final WitherStormHunchback1_1Model<WitherStormEntity> p1_1;
   private final WitherStormHunchback1_2Model<WitherStormEntity> p1_2;
   private final WitherStormGrowingHunchbackModel<WitherStormEntity> p2;
   private final WitherStormHunchback2_1Model<WitherStormEntity> p2_1;
   private final WitherStormPregnantHunchbackModel<WitherStormEntity> p3;
   private final WitherStormHunchback3_1Model<WitherStormEntity> p3_1;
   private final WitherStormHunchback3_2Model<WitherStormEntity> p3_2;
   private final WitherStormDestroyerModel<WitherStormEntity> p4;
   private final WitherStormIntermediateEvolvedDestroyerModel<WitherStormEntity> p4_5;
   private final WitherStormEvolvedDestroyerModel<WitherStormEntity> p5;
   private final WitherStormIntermediateDevourerModel<WitherStormEntity> p5_5;
   private final WitherStormDevourerModel<WitherStormEntity> p6;
   private final WitherStormIntermediateEvolvedDevourerModel<WitherStormEntity> p6_5;
   private final WitherStormEvolvedDevourerModel<WitherStormEntity> p7;
   private final WitherStormDismantledModel<WitherStormEntity> pd;
   private final nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormSegmentModel<WitherStormEntity> segment;
   private final nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormTornEvolvedDevourerModel<WitherStormEntity> torn;

   private static ResourceLocation tex(String name) {
      return ResourceLocation.fromNamespaceAndPath("witherstormmod", DIR + name);
   }

   public WitherStormRenderer(EntityRendererProvider.Context context) {
      super(context);
      p0 = new WitherStormCommandBlockModel<>(context.bakeLayer(ClientEvents.P0));
      p1 = new WitherStormHunchbackModel<>(context.bakeLayer(ClientEvents.P1));
      p1_1 = new WitherStormHunchback1_1Model<>(context.bakeLayer(ClientEvents.P1_1));
      p1_2 = new WitherStormHunchback1_2Model<>(context.bakeLayer(ClientEvents.P1_2));
      p2 = new WitherStormGrowingHunchbackModel<>(context.bakeLayer(ClientEvents.P2));
      p2_1 = new WitherStormHunchback2_1Model<>(context.bakeLayer(ClientEvents.P2_1));
      p3 = new WitherStormPregnantHunchbackModel<>(context.bakeLayer(ClientEvents.P3));
      p3_1 = new WitherStormHunchback3_1Model<>(context.bakeLayer(ClientEvents.P3_1));
      p3_2 = new WitherStormHunchback3_2Model<>(context.bakeLayer(ClientEvents.P3_2));
      p4 = new WitherStormDestroyerModel<>(context.bakeLayer(ClientEvents.P4));
      p4_5 = new WitherStormIntermediateEvolvedDestroyerModel<>(context.bakeLayer(ClientEvents.P4_5));
      p5 = new WitherStormEvolvedDestroyerModel<>(context.bakeLayer(ClientEvents.P5));
      p5_5 = new WitherStormIntermediateDevourerModel<>(context.bakeLayer(ClientEvents.P5_5));
      p6 = new WitherStormDevourerModel<>(context.bakeLayer(ClientEvents.P6));
      p6_5 = new WitherStormIntermediateEvolvedDevourerModel<>(context.bakeLayer(ClientEvents.P6_5));
      p7 = new WitherStormEvolvedDevourerModel<>(context.bakeLayer(ClientEvents.P7));
      pd = new WitherStormDismantledModel<>(context.bakeLayer(ClientEvents.PD));
      segment = new nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormSegmentModel<>(context.bakeLayer(ClientEvents.SEGMENT));
      torn = new nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormTornEvolvedDevourerModel<>(context.bakeLayer(ClientEvents.TORN));
   }

   private AbstractWitherStormModel<WitherStormEntity> fetchModel(WitherStormEntity entity) {
      int consumed = entity.getConsumedEntities();
      if (entity instanceof nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity) return segment;
      return switch (entity.getPhase()) {
         case 1 -> consumed >= 250 ? p1_2 : consumed >= 150 ? p1_1 : p1;
         case 2 -> consumed >= 800 ? p2_1 : p2;
         case 3 -> consumed >= 3500 ? p3_2 : consumed >= 2350 ? p3_1 : p3;
         case 4 -> consumed <= entity.getSubRequirement(4) ? p4 : p4_5;
         case 5 -> entity.getRequirement(5) < consumed ? p6
            : consumed <= entity.getSubRequirement(5) ? p5 : p5_5;
         case 6 -> consumed <= entity.getSubRequirement(6) ? pd : p6_5;
         case 7 -> entity.isBeingTornApart() ? torn : p7;
         default -> p0;
      };
   }

   @Override
   public void render(WitherBoss boss, float yaw, float partialTicks, PoseStack stack, MultiBufferSource buffer, int packedLight) {
      if (!(boss instanceof WitherStormEntity entity)) {
         super.render(boss, yaw, partialTicks, stack, buffer, packedLight);
         return;
      }
      AbstractWitherStormModel<WitherStormEntity> model = fetchModel(entity);
      float yBodyRot = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
      float xBodyRot = Mth.lerp(partialTicks, entity.getXBodyRotO(), entity.getXBodyRot());
      float yHeadRot = Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot);
      float xRot = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
      float bob = entity.tickCount + partialTicks;
      stack.pushPose();
      stack.mulPose(Axis.YP.rotationDegrees(180.0F - yBodyRot));
      // The original renderer applies the Wither Storm's independent body roll
      // before mirroring/scaling. Without this, the server can reach 90 degrees
      // while the rendered model remains standing upright.
      stack.mulPose(Axis.XP.rotationDegrees(xBodyRot));
      stack.scale(-1.0F, -1.0F, 1.0F);
      float scale = 2.0F;
      int invulnerable = entity.getInvulnerableTicks();
      int growth = Math.max(0, invulnerable - 750);
      if (growth > 0) {
         scale -= (growth - partialTicks) / 1250.0F * 0.5F;
      }
      stack.scale(scale, scale, scale);
      stack.translate(0.0F, -1.501F, 0.0F);
      model.setupAnimations(entity, partialTicks, bob, yHeadRot - yBodyRot, xRot);
      int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
      ResourceLocation texture = invulnerable <= 0 || invulnerable <= 80 && invulnerable / 5 % 2 == 1 ? MAIN : INVULNERABLE;
      model.render(entity, stack, buffer, RenderType.entityCutoutNoCull(texture),
         FormidibombClientConfig.RENDER_EMISSIVE_DECAL_FOR_HEADS.get()
            ? RenderType.entityTranslucentEmissive(EMISSIVE) : RenderType.entityCutout(EMISSIVE),
         RenderType.eyes(EMISSIVE),
         packedLight, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
      model.renderInjuredHeads(entity, stack, buffer.getBuffer(RenderType.entityDecal(tex("wither_storm_hurt_overlay.png"))),
         overlay, packedLight, 1.0F, 1.0F, 1.0F, 1.0F);
      stack.popPose();
      DebrisCloudRenderer.render(entity, partialTicks, stack, buffer, packedLight);
      StormAuraRenderer.render(entity, partialTicks, stack, buffer, packedLight);
      renderBeams(model, entity, stack, buffer, partialTicks);
   }

   /** The original draws each beam from the model's head, so models without beam heads (phases 0-1) draw none. */
   private void renderBeams(AbstractWitherStormModel<WitherStormEntity> model, WitherStormEntity entity, PoseStack stack,
                            MultiBufferSource buffer, float partialTicks) {
      if (entity.isDistantRenderReplica() || entity.isDeadOrDying()) return;
      for (var entry : model.heads.int2ObjectEntrySet()) {
         int index = entry.getIntKey();
         if (!entity.tractorBeamActive(index)) continue;
         var head = entry.getValue();
         var part = head.root();
         float s = head.scale;
         stack.pushPose();
         stack.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot)));
         stack.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partialTicks, entity.getXBodyRotO(), entity.getXBodyRot())));
         stack.translate((part.x + head.tractorBeamXOffset) / 8.0F * s, -((part.y - head.tractorBeamYOffset) / 8.0F) * s,
            -((part.z - head.tractorBeamZOffset) / 8.0F) * s);
         stack.scale(s, s, s);
         stack.mulPose(Axis.ZP.rotation(-part.zRot));
         stack.mulPose(Axis.YP.rotation(-part.yRot - (float) Math.toRadians(90.0)));
         stack.mulPose(Axis.ZP.rotation(-part.xRot));
         stack.translate(head.pivotOffsetX / 8.0F * s, head.pivotOffsetY / 8.0F * s, head.pivotOffsetZ / 8.0F * s);

         double blocked = entity.getTractorBeamLength(index, 160.0);
         float length = blocked >= 160.0 ? head.tractorBeamDistance : (float) (blocked / model.headScale + 10.0);
         float start = head.tractorBeamStartSize;
         float end = head.tractorBeamEndSize / head.tractorBeamDistance * length;
         VertexConsumer consumer = buffer.getBuffer(RenderType.lightning());
         Matrix4f matrix = stack.last().pose();
         float[][] near = {{0, start, start}, {0, -start, start}, {0, -start, -start}, {0, start, -start}};
         float[][] far = {{-length, end, end}, {-length, -end, end}, {-length, -end, -end}, {-length, end, -end}};
         for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            float[][] face = {near[i], near[j], far[j], far[i], far[i], far[j], near[j], near[i]};
            for (float[] v : face) {
               consumer.addVertex(matrix, v[0], v[1], v[2]).setColor(0.55F, 0.3F, 0.75F, v[0] == 0.0F ? 0.5F : 0.0F);
            }
         }
         stack.popPose();
      }
   }

   @Override
   public boolean shouldRender(WitherBoss boss, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
      if (boss instanceof WitherStormEntity entity) {
         // Head parts can extend beyond the body's AABB, especially at phase 4.
         // Tractor beams can extend up to 160 blocks from those head positions.
         net.minecraft.world.phys.AABB bounds = entity.getMultipartBoundingBox().inflate(2.0);
         for (int head = 0; head < 3; head++) {
            if (entity.tractorBeamActive(head)) {
               bounds = bounds.inflate(165.0);
               break;
            }
         }
         return frustum.isVisible(bounds);
      }
      return super.shouldRender(boss, frustum, x, y, z);
   }

   @Override
   protected void scale(WitherBoss entity, PoseStack stack, float partialTick) {
      float scale = 2.0F * entity.getBbHeight() / 3.5F;
      stack.scale(scale, scale, scale);
   }
}
