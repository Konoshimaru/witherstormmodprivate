/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.client.renderer.entity.AbstractWitherStormRenderer;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.AbstractWitherStormModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormSegmentModel;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;

public class WitherStormSegmentRenderer
extends AbstractWitherStormRenderer<WitherStormSegmentEntity, AbstractWitherStormModel<WitherStormSegmentEntity>> {
    private final WitherStormSegmentModel<WitherStormSegmentEntity> segmentModel;

    public WitherStormSegmentRenderer(EntityRendererProvider.Context context) {
        this(context, (WitherStormSegmentModel<WitherStormSegmentEntity>)(WitherStormSegmentModel)new WitherStormSegmentModel(context.m_174023_(WitherStormModRenderers.WITHER_STORM_SEGMENT)));
    }

    private WitherStormSegmentRenderer(EntityRendererProvider.Context context, WitherStormSegmentModel<WitherStormSegmentEntity> base) {
        super(context, base);
        this.segmentModel = base;
    }

    public AbstractWitherStormModel<WitherStormSegmentEntity> fetchModel(WitherStormSegmentEntity entity) {
        return (AbstractWitherStormModel<WitherStormSegmentEntity>)(AbstractWitherStormModel)this.segmentModel;
    }

    public int getPulseAmount(WitherStormSegmentEntity entity) {
        return (int)((float)entity.getPhase() * 5f / 2f * (((Boolean)WitherStormModConfig.CLIENT.lowResModels.get()).booleanValue() ? 3f : 1f));
    }
}
