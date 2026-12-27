/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.instancing;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import java.nio.Buffer;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.RenderType;
import nonamecrackers2.witherstormmod.client.instancing.BufferedInstance;
import nonamecrackers2.witherstormmod.mixin.MixinBufferBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.system.MemoryUtil;

public class AsyncBufferedInstance
extends BufferedInstance {
    private static final Logger LOGGER = LogManager.getLogger();
    @Nullable
    private CompletableFuture<BufferBuilder> bufferBuilder;

    public AsyncBufferedInstance(RenderType type, BufferedInstance.Bufferable bufferer, Supplier<Boolean> shouldRemove) {
        super(type, bufferer, shouldRemove);
    }

    public void checkBufferBuilderStatus() {
        if (this.bufferBuilder != null) {
            if (this.bufferBuilder.isDone()) {
                try {
                    BufferBuilder builder = (BufferBuilder)this.bufferBuilder.get();
                    if (this.buffer != null) {
                        this.buffer.close();
                    }
                    this.buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
                    BufferBuilder.RenderedBuffer rendered = builder.m_231175_();
                    this.buffer.m_85921_();
                    this.buffer.m_231221_(rendered);
                    VertexBuffer.m_85931_();
                    builder.m_85729_();
                    MixinBufferBuilder mixin = (MixinBufferBuilder)builder;
                    MemoryUtil.memFree((Buffer)mixin.witherstormmod$getBuffer());
                    mixin.witherstormmod$setBuffer(null);
                }
                catch (InterruptedException | ExecutionException e) {
                    LOGGER.error("Failed to get BufferBuilder", e);
                }
                this.bufferBuilder = null;
            }
        }
    }

    public void buildBuffer(PoseStack stack, ExecutorService pool) {
        this.bufferBuilder = CompletableFuture.supplyAsync(this::lambda$buildBuffer$0 /* captured: stack */, pool).handle(AsyncBufferedInstance::lambda$buildBuffer$1);
        this.dirty = false;
    }
}
