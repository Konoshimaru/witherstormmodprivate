/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.instancing;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.concurrent.ExecutorService;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class BufferedInstance {
    @Nullable
    protected VertexBuffer buffer;
    private final RenderType type;
    private Bufferable bufferer;
    protected boolean dirty = true;
    @Nullable
    private final Supplier<Boolean> shouldRemove;
    private boolean wasRenderedLastFrame = true;

    public BufferedInstance(RenderType type, Bufferable bufferer, @Nullable Supplier<Boolean> shouldRemove) {
        this.type = type;
        this.bufferer = bufferer;
        this.shouldRemove = shouldRemove;
    }

    public void bufferInto(PoseStack stack, VertexConsumer consumer, int packedLight, int overlayTexture, float r, float g, float b, float a) {
        this.bufferer.bufferInto(stack, consumer, packedLight, overlayTexture, r, g, b, a);
    }

    public RenderType getRenderType() {
        return this.type;
    }

    public @Nullable VertexBuffer getBuffer() {
        return this.buffer;
    }

    public void close() {
        if (this.buffer != null) {
            this.buffer.close();
        }
    }

    public boolean requiresComputing() {
        return this.dirty;
    }

    public void markDirty() {
        this.dirty = true;
    }

    public void buildBuffer(PoseStack stack, ExecutorService pool) {
        if (this.buffer != null) {
            this.buffer.close();
        }
        this.buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        RenderType type = this.getRenderType();
        BufferBuilder buffer = Tesselator.m_85913_().m_85915_();
        buffer.m_166779_((VertexFormat.Mode)type.m_173186_(), (VertexFormat)type.m_110508_());
        this.bufferInto(stack, buffer, 15728880, OverlayTexture.f_118083_, 1f, 1f, 1f, 1f);
        BufferBuilder.RenderedBuffer rendered = buffer.m_231175_();
        this.buffer.m_85921_();
        this.buffer.m_231221_(rendered);
        VertexBuffer.m_85931_();
        this.dirty = false;
    }

    public void setBufferer(Bufferable bufferer) {
        this.bufferer = bufferer;
    }

    public boolean shouldRemove() {
        return this.shouldRemove != null ? ((Boolean)this.shouldRemove.get()).booleanValue() : false;
    }

    public void setRenderedLastFrame(boolean flag) {
        this.wasRenderedLastFrame = flag;
    }

    public boolean wasRenderedLastFrame() {
        return this.wasRenderedLastFrame;
    }

    public boolean hasRemoveSupplier() {
        return this.shouldRemove != null;
    }
}
