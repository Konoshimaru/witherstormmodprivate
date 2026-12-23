/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredPhlegmBlockEntity;
import org.joml.Quaternionf;

public class WitheredPhlegmRenderer
implements BlockEntityRenderer<WitheredPhlegmBlockEntity> {
    private final ItemRenderer itemRenderer;

    public WitheredPhlegmRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.m_234447_();
    }

    public void render(WitheredPhlegmBlockEntity entity, float partialTicks, PoseStack stack, MultiBufferSource buffer, int packedLight, int overlayTexture) {
        stack.m_85837_(0.5, 0.5, 0.5);
        long seed = entity.m_58899_().m_121878_();
        RandomSource random = RandomSource.m_216335_(seed);
        int totalItems = 0;
        int i = 0;
        while (true) {
            if (i >= entity.m_6643_()) break;
            if (entity.m_8020_(i).m_41619_()) {
                i++;
                continue;
            }
            totalItems++;
            i++;
        }
        float ratio = (float)totalItems / (float)entity.m_6643_();
        int i = 0;
        while (true) {
            if (i >= entity.m_6643_()) break;
            ItemStack item = entity.m_8020_(i);
            if (item.m_41619_()) {
                i++;
                continue;
            }
            stack.m_85836_();
            float scale = 0.5f + (1f - ratio) / 2f;
            float dist = 1f;
            stack.m_85841_(scale, scale, scale);
            stack.m_85837_(random.m_188500_() * (double)dist - (double)dist / 2.0, random.m_188500_() * (double)dist - (double)dist / 2.0, random.m_188500_() * (double)dist - (double)dist / 2.0);
            stack.m_252781_((Quaternionf)Axis.f_252529_.m_252977_(random.m_188501_() * 360f));
            stack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(random.m_188501_() * 360f));
            this.itemRenderer.m_269128_(item, ItemDisplayContext.FIXED, packedLight, overlayTexture, stack, buffer, (Level)entity.m_58904_(), (int)seed);
            stack.m_85849_();
            i++;
        }
    }

    public int m_142163_() {
        return 32;
    }
}
