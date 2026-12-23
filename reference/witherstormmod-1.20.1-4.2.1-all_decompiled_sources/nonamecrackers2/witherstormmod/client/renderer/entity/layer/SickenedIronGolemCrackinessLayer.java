/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.layer;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.IronGolem;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.sickenedentity.SickenedIronGolemModel;
import nonamecrackers2.witherstormmod.common.entity.SickenedIronGolem;

public class SickenedIronGolemCrackinessLayer
extends RenderLayer<SickenedIronGolem, SickenedIronGolemModel<SickenedIronGolem>> {
    private static final Map<IronGolem.Crackiness, ResourceLocation> LAYERS = (Map<IronGolem.Crackiness, ResourceLocation>)(Map)ImmutableMap.of(IronGolem.Crackiness.LOW, new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_iron_golem_crackiness_low.png"), IronGolem.Crackiness.MEDIUM, new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_iron_golem_crackiness_medium.png"), IronGolem.Crackiness.HIGH, new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_iron_golem_crackiness_high.png"));

    public SickenedIronGolemCrackinessLayer(RenderLayerParent<SickenedIronGolem, SickenedIronGolemModel<SickenedIronGolem>> parent) {
        super(parent);
    }

    public void render(PoseStack stack, MultiBufferSource buffer, int p_117351_, SickenedIronGolem entity, float p_117353_, float p_117354_, float p_117355_, float p_117356_, float p_117357_, float p_117358_) {
        if (!entity.m_20145_()) {
            IronGolem.Crackiness irongolem_crackiness = entity.getCrackiness();
            if (irongolem_crackiness != IronGolem.Crackiness.NONE) {
                ResourceLocation resourcelocation = (ResourceLocation)LAYERS.get(irongolem_crackiness);
                SickenedIronGolemCrackinessLayer.m_117376_((EntityModel)this.m_117386_(), resourcelocation, stack, buffer, p_117351_, entity, 1f, 1f, 1f);
            }
        }
    }
}
