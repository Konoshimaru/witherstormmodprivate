/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import nonamecrackers2.witherstormmod.client.renderer.entity.SickenedZombieRenderer;
import nonamecrackers2.witherstormmod.common.entity.SickenedZombie;

class SickenedZombieRenderer$1
extends EyesLayer<SickenedZombie, ZombieModel<SickenedZombie>> {
    SickenedZombieRenderer$1(RenderLayerParent p_116981_) {
        super(p_116981_);
    }

    public RenderType m_5708_() {
        return RenderType.m_110488_(SickenedZombieRenderer.SICKENED_ZOMBIE_EMISSIVE_LOCATION);
    }
}
