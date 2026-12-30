package nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.FastColor;
import nonamecrackers2.witherstormmod.common.config.FormidibombClientConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/** Storm mass/head/tentacle model base with the original optional low-res body selection. Buffer caching and distant-renderer lifecycle remain outside this class. */
public abstract class AbstractWitherStormModel<T extends WitherStormEntity> {
   public static final String MASS = "mass";
   public static final String LOWRESMASS = "lowResMass";
   public static final String TENTACLES = "tentacles";
   public static final String HEADSROOT = "heads";
   public static final String[] HEADS = new String[]{"head0", "head1", "head2"};
   protected ModelPart body;
   protected ModelPart lowResBody;
   protected TentacleModel[] tentacles = new TentacleModel[0];
   public final Int2ObjectMap<HeadModel<T>> heads = new Int2ObjectOpenHashMap<>();
   public final float headScale;

   protected AbstractWitherStormModel(ModelPart root, float headScale) {
      this.body = root.getChild(MASS);
      this.lowResBody = root.getChild(LOWRESMASS);
      this.configureTentacles(root.getChild(TENTACLES));
      this.configureHeads(root.getChild(HEADSROOT), headScale);
      this.headScale = headScale;
   }

   protected abstract void configureTentacles(ModelPart root);

   protected abstract void configureHeads(ModelPart root, float scale);

   protected static MeshDefinition createMesh() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      root.addOrReplaceChild(MASS, CubeListBuilder.create(), PartPose.ZERO);
      root.addOrReplaceChild(LOWRESMASS, CubeListBuilder.create(), PartPose.ZERO);
      root.addOrReplaceChild(TENTACLES, CubeListBuilder.create(), PartPose.ZERO);
      root.addOrReplaceChild(HEADSROOT, CubeListBuilder.create(), PartPose.ZERO);
      return mesh;
   }

   protected static int argb(float r, float g, float b, float a) {
      return FastColor.ARGB32.color((int) (a * 255.0F), (int) (r * 255.0F), (int) (g * 255.0F), (int) (b * 255.0F));
   }

   public void setupAnimations(T entity, float partialTicks, float tickCount, float yRot, float xRot) {
      for (Int2ObjectMap.Entry<HeadModel<T>> entry : this.heads.int2ObjectEntrySet()) {
         entry.getValue().setupAnimations(entity, partialTicks, tickCount, yRot, xRot, entry.getIntKey());
      }
      for (TentacleModel tentacle : this.tentacles) {
         tentacle.setupAnimations(entity.getTentacleAnimation(partialTicks), partialTicks);
      }
   }

   protected void renderHeads(T entity, PoseStack stack, VertexConsumer consumer, int overlay, int light, float r, float g, float b, float a) {
      for (Int2ObjectMap.Entry<HeadModel<T>> entry : this.heads.int2ObjectEntrySet()) {
         if (entity.areOtherHeadsDisabled() && entry.getIntKey() != 0) continue;
         HeadModel<T> head = entry.getValue();
         stack.pushPose();
         head.scale(stack);
         head.root().render(stack, consumer, light, overlay, argb(r, g, b, a));
         stack.popPose();
      }
   }

   /** The original draws the hurt overlay over broken heads. */
   public void renderInjuredHeads(T entity, PoseStack stack, VertexConsumer consumer, int overlay, int light, float r, float g, float b, float a) {
      for (Int2ObjectMap.Entry<HeadModel<T>> entry : this.heads.int2ObjectEntrySet()) {
         if (entity.areOtherHeadsDisabled() && entry.getIntKey() != 0) continue;
         if (!entity.isHeadInjured(entry.getIntKey())) continue;
         HeadModel<T> head = entry.getValue();
         stack.pushPose();
         head.scale(stack);
         head.root().render(stack, consumer, light, overlay, argb(r, g, b, a));
         stack.popPose();
      }
   }

   protected void renderExtra(PoseStack stack, VertexConsumer consumer, int packedLight, int overlayTexture, float r, float g, float b, float a) {
   }

   public void render(T entity, PoseStack stack, MultiBufferSource source, RenderType type, RenderType emissiveType, RenderType massEmissiveType,
         int packedLight, int overlayTexture, float r, float g, float b, float alpha) {
      stack.pushPose();
      VertexConsumer consumer = source.getBuffer(type);
      this.renderHeads(entity, stack, consumer, overlayTexture, packedLight, r, g, b, alpha);
      for (TentacleModel tentacle : this.tentacles) {
         stack.pushPose();
         this.scaleTentacles(stack, tentacle);
         tentacle.tentacle.render(stack, consumer, packedLight, overlayTexture, argb(1.0F, 1.0F, 1.0F, alpha));
         stack.popPose();
      }
      this.renderExtra(stack, consumer, packedLight, overlayTexture, r, g, b, alpha);
      if (emissiveType != null) {
         this.renderHeads(entity, stack, source.getBuffer(emissiveType), overlayTexture, packedLight, r, g, b, alpha);
      }
      if (massEmissiveType != null) {
         this.renderExtra(stack, source.getBuffer(massEmissiveType), 15728640, overlayTexture, r, g, b, alpha);
      }
      ModelPart mass = this.getMassModel(entity);
      if (mass != null && !mass.isEmpty()) {
         stack.pushPose();
         this.scaleMass(stack);
         mass.render(stack, consumer, packedLight, overlayTexture, argb(1.0F, 1.0F, 1.0F, alpha));
         if (massEmissiveType != null) {
            mass.render(stack, source.getBuffer(massEmissiveType), 15728640, overlayTexture, argb(1.0F, 1.0F, 1.0F, alpha));
         }
         stack.popPose();
      }
      stack.popPose();
   }

   /** Selects the original low-resolution body mesh when its client options require it. */
   public ModelPart getMassModel(T entity) {
      return this.lowResModelsEnabled(entity) ? this.lowResBody : this.body;
   }

   public boolean lowResModelsEnabled(T entity) {
      return this.lowResBody != null && !this.lowResBody.isEmpty()
         && (FormidibombClientConfig.LOW_RES_MODELS.get()
            || (FormidibombClientConfig.WITHER_STORM_LOD.get() && entity.isOnDistantRenderer()));
   }

   public boolean lowResMassPresent() {
      return this.lowResBody != null && !this.lowResBody.isEmpty();
   }

   public void scaleTentacles(PoseStack stack, TentacleModel model) {
      stack.scale(model.scale, model.scale, model.scale);
   }

   public void scaleMass(PoseStack stack) {
      stack.scale(10.0F, 10.0F, 10.0F);
   }
}
