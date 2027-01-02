package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import nonamecrackers2.witherstormmod.common.item.AmuletItem;
import org.joml.Matrix4f;

/** The held Amulet's glowing pointers, which pulse when you face what they track. */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public final class AmuletHandAnimation {
   private static final ResourceLocation GLARE =
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/misc/glare.png");
   private static final Holder MAIN = new Holder();
   private static final Holder OFF = new Holder();

   private static final class Holder {
      int ticks;
      int steps;
      float anim;
      float animO;
      float target;
      final float[] pulse = new float[5];
      final float[] pulseO = new float[5];
   }

   private AmuletHandAnimation() {
   }

   @SubscribeEvent
   public static void tick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.isPaused() || mc.player == null) return;
      for (InteractionHand hand : InteractionHand.values()) {
         ItemStack stack = mc.player.getItemInHand(hand);
         if (!(stack.getItem() instanceof AmuletItem)) continue;
         Holder h = hand == InteractionHand.MAIN_HAND ? MAIN : OFF;
         CompoundTag tag = AmuletItem.getBinding(stack);
         h.ticks++;
         float target = swapDegrees(hand, tag.getInt(AmuletItem.SELECTED_INDEX));
         if (target != h.target) h.steps = 16;
         h.animO = h.anim;
         if (h.steps > 0) {
            h.anim += Mth.wrapDegrees(target - h.anim) / h.steps;
            h.steps--;
         }
         h.target = target;
         for (int i = 0; i < h.pulse.length; i++) {
            h.pulseO[i] = h.pulse[i];
            h.pulse[i] = intensity(mc.player, tag, AmuletItem.TRACKING[i]);
         }
      }
   }

   private static float swapDegrees(InteractionHand hand, int index) {
      boolean main = hand == InteractionHand.MAIN_HAND;
      return switch (index) {
         case 2 -> main ? 270.0F : 90.0F;
         case 3 -> 180.0F;
         case 4 -> main ? 90.0F : 270.0F;
         default -> 0.0F;
      };
   }

   private static float intensity(LocalPlayer player, CompoundTag tag, String id) {
      BlockPos pos = NbtUtils.readBlockPos(tag, id + "Pos").orElse(null);
      int dist = tag.getInt(id + "Dist");
      if (pos == null || dist < 0) return 0.0F;
      float angle = (float) (Mth.atan2(pos.getX() - player.getX(), pos.getZ() - player.getZ()) * (180.0 / Math.PI));
      float diff = (Mth.wrapDegrees(-player.yHeadRot) - angle + 540.0F) % 360.0F - 180.0F;
      return (1.0F - Mth.clamp(Math.abs(diff * 0.03F), 0.0F, 0.8F)) * Mth.clamp((1000.0F - dist) * 0.05F, 0.0F, 1.0F);
   }

   public static void render(ItemStack item, PoseStack pose, InteractionHand hand, float pt, MultiBufferSource buffer) {
      if (!(item.getItem() instanceof AmuletItem)) return;
      Holder h = hand == InteractionHand.MAIN_HAND ? MAIN : OFF;
      boolean main = hand == InteractionHand.MAIN_HAND;
      VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(GLARE));
      // Not popped: the item drawn next must inherit the rotation, as in the original.
      pose.translate(0.0, 0.2, 0.07);
      pose.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, h.animO, h.anim)));
      glare(pose, hand, consumer, h, 0, pt, 1.0F, -0.53, 0.089, -0.53, 0.0F, 0.247F, 1.0F, 0.0F, h.ticks + 360);
      glare(pose, hand, consumer, h, 1, pt, 0.4F, -0.2, 0.09, -0.02, 0.008F, 0.898F, 0.702F, 0.0F, h.ticks);
      glare(pose, hand, consumer, h, 4, pt, 0.4F, -0.2, 0.09, -0.02, 0.941F, 0.153F, 0.027F, main ? 270.0F : 90.0F, h.ticks);
      glare(pose, hand, consumer, h, 3, pt, 0.4F, -0.2, 0.09, -0.02, 0.859F, 0.859F, 0.859F, 180.0F, h.ticks);
      glare(pose, hand, consumer, h, 2, pt, 0.4F, -0.2, 0.09, -0.02, 0.259F, 0.867F, 0.024F, main ? 90.0F : 270.0F, h.ticks);
      pose.translate(0.0, -0.2, -0.07);
   }

   private static void glare(PoseStack pose, InteractionHand hand, VertexConsumer consumer, Holder h, int channel, float pt,
                             float scale, double x, double z, double radius, float r, float g, float b, float degrees, int ticks) {
      float alpha = Mth.clamp(Mth.cos((ticks + degrees + pt) * 0.2F) * Mth.lerp(pt, h.pulseO[channel], h.pulse[channel]), 0.0F, 1.0F);
      if (alpha <= 0.0F) return;
      pose.pushPose();
      pose.mulPose(Axis.XP.rotationDegrees(degrees - 30.0F));
      pose.mulPose(Axis.YN.rotationDegrees(90.0F));
      HumanoidArm arm = Minecraft.getInstance().options.mainHand().get();
      boolean swap = arm == HumanoidArm.RIGHT ? hand == InteractionHand.MAIN_HAND : hand == InteractionHand.OFF_HAND;
      pose.translate(x, radius, swap ? -z : z);
      pose.scale(scale, scale, scale);
      Matrix4f matrix = pose.last().pose();
      float[][] quad = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
      for (float[] v : quad) {
         consumer.addVertex(matrix, v[0], v[1], 0.0F).setColor(r, g, b, alpha).setUv(v[0], v[1])
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(0.0F, 1.0F, 0.0F);
      }
      pose.popPose();
   }
}
