/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.mixin;

import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import nonamecrackers2.witherstormmod.client.instancing.RenderBufferer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={LevelRenderer.class})
public abstract class MixinLevelRenderer {
    @Shadow
    @Nullable
    private ClientLevel f_109465_;

    @Inject(method={"allChanged"}, at={@At(value="TAIL")})
    public void allChangedTail(CallbackInfo ci) {
        if (this.f_109465_ != null) {
            RenderBufferer.INSTANCE.levelReload();
        }
    }
}
