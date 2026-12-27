/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.ZombieVillagerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.common.entity.SickenedVillager;

public class SickenedVillagerRenderer
extends HumanoidMobRenderer<SickenedVillager, ZombieVillagerModel<SickenedVillager>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_villager.png");
    private static final ResourceLocation TEXTURE_EMISSIVE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_villager_emissive.png");

    public SickenedVillagerRenderer(EntityRendererProvider.Context context) {
        super(context, new ZombieVillagerModel(context.m_174023_(WitherStormModRenderers.SICKENED_VILLAGER)), 0.5f);
        this.m_115326_(new HumanoidArmorLayer(this, new ZombieVillagerModel(context.m_174023_(WitherStormModRenderers.SICKENED_VILLAGER_INNER_ARMOR)), new ZombieVillagerModel(context.m_174023_(WitherStormModRenderers.SICKENED_VILLAGER_OUTER_ARMOR)), context.m_266367_()));
        this.m_115326_(new VillagerProfessionLayer(this, context.m_174026_(), "zombie_villager"));
        this.m_115326_(new SickenedVillagerRenderer.1(this, this));
    }

    public ResourceLocation getTextureLocation(SickenedVillager entity) {
        return TEXTURE;
    }

    protected boolean isShaking(SickenedVillager entity) {
        return (super.m_5936_(entity)) || (!(!entity.isConverting()));
    }
}
