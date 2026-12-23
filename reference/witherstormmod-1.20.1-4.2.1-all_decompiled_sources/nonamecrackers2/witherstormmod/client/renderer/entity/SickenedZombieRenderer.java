/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.common.entity.SickenedZombie;

public class SickenedZombieRenderer
extends AbstractZombieRenderer<SickenedZombie, ZombieModel<SickenedZombie>> {
    private static final ResourceLocation SICKENED_ZOMBIE_LOCATION = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_zombie.png");
    private static final ResourceLocation SICKENED_ZOMBIE_EMISSIVE_LOCATION = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_zombie_emissive.png");

    public SickenedZombieRenderer(EntityRendererProvider.Context context) {
        super(context, new ZombieModel(context.m_174023_(WitherStormModRenderers.SICKENED_ZOMBIE)), new ZombieModel(context.m_174023_(WitherStormModRenderers.SICKENED_ZOMBIE_INNER_ARMOR)), new ZombieModel(context.m_174023_(WitherStormModRenderers.SICKENED_ZOMBIE_OUTER_ARMOR)));
        this.m_115326_(new SickenedZombieRenderer.1(this, this));
    }

    public ResourceLocation m_5478_(Zombie zombie) {
        return SICKENED_ZOMBIE_LOCATION;
    }

    protected boolean isShaking(SickenedZombie entity) {
        return (super.m_5936_(entity)) || (!(!entity.isConverting()));
    }
}
