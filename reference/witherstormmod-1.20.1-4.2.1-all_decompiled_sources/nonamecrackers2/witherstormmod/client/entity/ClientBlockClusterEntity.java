/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.entity;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.model.data.ModelData;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;

public class ClientBlockClusterEntity
extends BlockClusterEntity {
    private final BlockClusterWorld blockGetter;
    private Map<RenderType, Map<BlockPos, BlockState>> toRender = new LinkedHashMap();
    private Map<BlockPos, BlockState> tilesToRender = new LinkedHashMap();
    @Nullable
    private String toRenderUniqueId;
    public float fadeAmount = 1f;
    private float fadeAmountO = 1f;

    public ClientBlockClusterEntity(EntityType<? extends BlockClusterEntity> entityType, Level world) {
        super(entityType, world);
        this.blockGetter = new BlockClusterWorld(world, this);
    }

    public void m_7350_(EntityDataAccessor<?> parameter) {
        super.m_7350_((EntityDataAccessor)parameter);
        if (((EntityDataAccessor)parameter).equals(BlockClusterEntity.BLOCKS)) {
            this.toRender.clear();
            this.tilesToRender.clear();
            Iterator var2 = this.getBlocks().entrySet().iterator();
            while (true) {
                if (!var2.hasNext()) break;
                Map.Entry<BlockPos, BlockState> entry = (Map.Entry<BlockPos, BlockState>)(Map.Entry)(Map.Entry)var2.next();
                BlockPos pos = (BlockPos)entry.getKey();
                BlockState state = (BlockState)entry.getValue();
                if (state.m_60799_() != RenderShape.ENTITYBLOCK_ANIMATED) {
                    if (state.m_60799_() != RenderShape.MODEL) {
                        continue;
                    }
                    BlockRenderDispatcher dispatcher = Minecraft.m_91087_().m_91289_();
                    BakedModel model = dispatcher.m_110910_(state);
                    ChunkRenderTypeSet blockRenderTypes = model.getRenderTypes(state, RandomSource.m_216335_(state.m_60726_((BlockPos)this.getStartPos())), ModelData.EMPTY);
                    for (RenderType type : RenderType.m_110506_()) {
                        if (!blockRenderTypes.contains(type)) {
                            continue;
                        }
                        Map<BlockPos, BlockState> map = (Map)this.toRender.computeIfAbsent(type, ClientBlockClusterEntity::lambda$onSyncedDataUpdated$0);
                        map.put(pos, state);
                    }
                    continue;
                }
                this.tilesToRender.put(pos, state);
            }
            this.toRenderUniqueId = this.toRender.toString();
        } else {
            if (((EntityDataAccessor)parameter).equals(BlockClusterEntity.FADE_POINT)) {
                this.calculateFade();
                this.fadeAmountO = this.fadeAmount;
            }
        }
    }

    public Map<RenderType, Map<BlockPos, BlockState>> toRender() {
        return (Map<RenderType, Map<BlockPos, BlockState>>)(Map)this.toRender;
    }

    public Map<BlockPos, BlockState> tilesToRender() {
        return (Map<BlockPos, BlockState>)(Map)this.tilesToRender;
    }

    public @Nullable String getToRenderUniqueId() {
        return this.toRenderUniqueId;
    }

    public BlockAndTintGetter getBlockGetter() {
        return this.blockGetter;
    }

    public void m_8119_() {
        super.m_8119_();
        this.calculateFade();
    }

    private void calculateFade() {
        if (((Boolean)WitherStormModConfig.CLIENT.blockClusterRendering.get()).booleanValue()) {
            if (this.getShakeTime() <= 0) {
                this.fadeAmountO = this.fadeAmount;
                BlockPos point = this.getFadePos();
                if (point != null) {
                    double distanceFromCreationToFade = Math.sqrt(this.getStartPos().m_123331_(point)) - (double)this.getFadeDistanceOffset();
                    double distance = Math.max(0.0, Vec3.m_82512_(point).m_82554_((Vec3)this.m_20182_()) - (double)this.getFadeDistanceOffset());
                    this.fadeAmount = Math.min(1f, (float)distance / Math.min((float)distanceFromCreationToFade, this.getFadeStrength()));
                }
            }
        }
    }

    public float lerpFadeAmount(float partialTicks) {
        return Mth.m_14179_(partialTicks, this.fadeAmountO, this.fadeAmount);
    }
}
