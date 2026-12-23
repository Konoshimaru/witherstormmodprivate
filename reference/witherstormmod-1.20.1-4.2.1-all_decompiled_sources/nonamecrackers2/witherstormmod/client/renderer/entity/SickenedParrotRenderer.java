/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ParrotRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Parrot;
import nonamecrackers2.witherstormmod.common.entity.WitherSickened;

public class SickenedParrotRenderer
extends ParrotRenderer {
    public static final ResourceLocation TEXTURE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_parrot.png");
    public static final ResourceLocation EMISSIVE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_parrot_emissive.png");

    public SickenedParrotRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.m_115326_(new SickenedParrotRenderer.1(this, this));
    }

    public ResourceLocation m_5478_(Parrot parrot) {
        return TEXTURE;
    }

    protected boolean isShaking(Parrot entity) {
        return (super.m_5936_(entity)) || (!(!((WitherSickened)entity).isConverting()));
    }
}
