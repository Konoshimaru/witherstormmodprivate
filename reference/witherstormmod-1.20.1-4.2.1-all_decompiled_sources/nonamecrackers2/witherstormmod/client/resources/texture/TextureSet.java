/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.resources.texture;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

public record TextureSet(ResourceLocation invulnerable, ResourceLocation main, ResourceLocation emissiveDecal, ResourceLocation debrisRing) {
    public static final TextureSet DEFAULT = TextureSet.builder().build();

    public static Builder builder() {
        return new Builder();
    }

    public static TextureSet fromJson(JsonObject object) throws JsonSyntaxException {
        Builder builder = TextureSet.builder();
        Objects.requireNonNull(builder);
        TextureSet.applyTexture(builder::setInvulnerable, object, "invulnerable");
        Objects.requireNonNull(builder);
        TextureSet.applyTexture(builder::setMain, object, "main");
        Objects.requireNonNull(builder);
        TextureSet.applyTexture(builder::setEmissiveDecal, object, "emissive_decal");
        Objects.requireNonNull(builder);
        TextureSet.applyTexture(builder::setDebrisRing, object, "debris_ring");
        return builder.build();
    }

    private static void applyTexture(Consumer<ResourceLocation> consumer, JsonObject object, String path) throws JsonSyntaxException {
        if (object.has(path)) {
            String rawId = GsonHelper.m_13906_(object, path);
            ResourceLocation id = ResourceLocation.m_135820_(rawId);
            if (!(id != null)) {
                throw new JsonSyntaxException("Not a valid id: '" + rawId + "'");
            }
            consumer.accept(id);
        }
    }
}
