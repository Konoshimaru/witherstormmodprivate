/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.common.entity.SickenedCreeper;

class SickenedCreeperRenderer$ChargeLayer
extends EnergySwirlLayer<SickenedCreeper, CreeperModel<SickenedCreeper>> {
    private static final ResourceLocation POWER_LOCATION = new ResourceLocation("textures/entity/creeper/creeper_armor.png");
    private final CreeperModel<SickenedCreeper> model;

    public SickenedCreeperRenderer$ChargeLayer(RenderLayerParent<SickenedCreeper, CreeperModel<SickenedCreeper>> renderer, EntityModelSet set) {
        super(renderer);
        this.model = new CreeperModel(set.m_171103_(WitherStormModRenderers.SICKENED_CREEPER_ARMOR));
    }

    protected float m_7631_(float p_225634_1_) {
        return p_225634_1_ * 0.01f;
    }

    protected ResourceLocation m_7029_() {
        return POWER_LOCATION;
    }

    protected EntityModel<SickenedCreeper> m_7193_() {
        return (EntityModel<SickenedCreeper>)(EntityModel)this.model;
    }
}
