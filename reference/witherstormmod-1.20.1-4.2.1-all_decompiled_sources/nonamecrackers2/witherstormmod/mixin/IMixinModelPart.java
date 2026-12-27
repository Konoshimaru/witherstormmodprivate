/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.mixin;

import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={ModelPart.class})
public interface IMixinModelPart {
    @Accessor
    public Map<String, ModelPart> getChildren();

    @Accessor
    public List<ModelPart.Cube> getCubes();
}
