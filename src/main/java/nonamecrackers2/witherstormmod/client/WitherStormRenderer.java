package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.world.phys.Vec3;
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
   }

   private AbstractWitherStormModel<WitherStormEntity> fetchModel(WitherStormEntity entity) {
      int consumed = entity.getConsumedEntities();
      return switch (entity.getPhase()) {
         case 1 -> consumed >= 250 ? p1_2 : consumed >= 150 ? p1_1 : p1;
         case 2 -> consumed >= 800 ? p2_1 : p2;
         case 3 -> consumed >= 3500 ? p3_2 : consumed >= 2350 ? p3_1 : p3;
         case 4 -> consumed <= WitherStormEntity.getSubPhaseRequirement(4) ? p4 : p4_5;
         case 5 -> WitherStormEntity.getConsumptionAmountForPhase(5) < consumed ? p6
            : consumed <= WitherStormEntity.getSubPhaseRequirement(5) ? p5 : p5_5;
         case 6 -> consumed <= WitherStormEntity.getSubPhaseRequirement(6) ? pd : p6_5;
         case 7 -> p7;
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
      float yHeadRot = Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot);
      float xRot = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
      float bob = entity.tickCount + partialTicks;
      stack.pushPose();
      stack.mulPose(Axis.YP.rotationDegrees(180.0F - yBodyRot));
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
      model.render(entity, stack, buffer, RenderType.entityCutoutNoCull(texture), RenderType.entityCutout(EMISSIVE), RenderType.eyes(EMISSIVE),
         packedLight, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
      stack.popPose();
      renderBeams(entity, stack, buffer, partialTicks);
   }

   private void renderBeams(WitherStormEntity entity, PoseStack stack, MultiBufferSource buffer, float partialTicks) {
      if (entity.isDeadOrDying()) return;
      VertexConsumer consumer = buffer.getBuffer(RenderType.lightning());
      Vec3 origin = entity.position();
      for (int head = 0; head < 3; head++) {
         if (!entity.tractorBeamActive(head)) continue;
         Vec3 start = entity.getHeadPos(head).subtract(origin);
         Vec3 dir = entity.getHeadViewVector(head).normalize();
         double length = entity.getTractorBeamLength(head, 160.0);
         Vec3 up = Math.abs(dir.y) > 0.99 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
         Vec3 right = dir.cross(up).normalize();
         Vec3 vertical = right.cross(dir).normalize();
         double startSize = 0.6;
         double endSize = startSize + length * (5.0 / 90.0);
         Vec3 end = start.add(dir.scale(length));
         Vec3[] a = corners(start, right, vertical, startSize);
         Vec3[] b = corners(end, right, vertical, endSize);
         Matrix4f matrix = stack.last().pose();
         for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            quad(consumer, matrix, a[i], a[j], b[j], b[i], 0.5F);
         }
      }
   }

   private static Vec3[] corners(Vec3 center, Vec3 right, Vec3 vertical, double size) {
      return new Vec3[]{
         center.add(right.scale(size)).add(vertical.scale(size)), center.add(right.scale(-size)).add(vertical.scale(size)),
         center.add(right.scale(-size)).add(vertical.scale(-size)), center.add(right.scale(size)).add(vertical.scale(-size))
      };
   }

   /** Draws both faces, since the beam has no culling guarantees. Near end is purple, far end fades out. */
   private static void quad(VertexConsumer consumer, Matrix4f matrix, Vec3 a, Vec3 b, Vec3 c, Vec3 d, float alpha) {
      Vec3[] points = {a, b, c, d, d, c, b, a};
      for (int i = 0; i < 8; i++) {
         boolean near = (i % 4) < 2;
         Vec3 p = points[i];
         consumer.addVertex(matrix, (float) p.x, (float) p.y, (float) p.z).setColor(0.55F, 0.3F, 0.75F, near ? alpha : 0.0F);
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
