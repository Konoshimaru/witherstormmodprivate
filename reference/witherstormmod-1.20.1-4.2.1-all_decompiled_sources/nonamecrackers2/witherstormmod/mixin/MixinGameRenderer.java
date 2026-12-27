/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.client.init.WitherStormModClientCapabilities;
import nonamecrackers2.witherstormmod.client.instancing.RenderBufferer;
import nonamecrackers2.witherstormmod.client.shader.PostProcessingShaders;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={GameRenderer.class})
public class MixinGameRenderer {
    @Inject(method={"renderLevel"}, at={@At(value="TAIL")})
    public void renderLevelTail(float partialTicks, long l, PoseStack stack, CallbackInfo ci) {
        PostProcessingShaders.INSTANCE.renderShaders(partialTicks);
    }

    @Inject(method={"bobView"}, at={@At(value="TAIL")})
    public void bobViewTail(PoseStack stack, float partialTicks, CallbackInfo ci) {
        Minecraft mc = Minecraft.m_91087_();
        Entity var6 = mc.m_91288_();
        if (var6 instanceof LocalPlayer) {
            LocalPlayer player = (LocalPlayer)var6;
            player.getCapability(WitherStormModClientCapabilities.CAMERA_SHAKER).ifPresent(MixinGameRenderer::lambda$bobViewTail$0 /* captured: partialTicks, stack */);
        }
    }

    @Inject(method={"close"}, at={@At(value="TAIL")})
    public void witherstormmod$shutdownRenderBufferer_close(CallbackInfo ci) {
        RenderBufferer.INSTANCE.shutdown();
    }
}
