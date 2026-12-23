package nonamecrackers2.witherstormmod.client.dimension;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;

/**
 * Reads the optional bowels_fog color from config/colors.json in resource packs.
 * An absent entry deliberately falls back to vanilla Nether fog behavior.
 */
public final class BowelsFogColorConfig extends SimpleJsonResourceReloadListener {
    public static final BowelsFogColorConfig INSTANCE = new BowelsFogColorConfig();
    private static final Gson GSON = new Gson();
    private volatile Optional<Vec3> fogColor = Optional.empty();

    private BowelsFogColorConfig() {
        super(GSON, "config");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> resources, ResourceManager manager,
                         ProfilerFiller profiler) {
        Optional<Vec3> parsed = Optional.empty();
        JsonElement element = resources.get(new ResourceLocation("witherstormmod", "colors"));
        if (element != null && element.isJsonObject()) {
            JsonObject root = element.getAsJsonObject();
            if (root.has("bowels_fog") && root.get("bowels_fog").isJsonObject()) {
                JsonObject color = root.getAsJsonObject("bowels_fog");
                int red = channel(color, "red");
                int green = channel(color, "green");
                int blue = channel(color, "blue");
                parsed = Optional.of(new Vec3(red / 255.0D, green / 255.0D, blue / 255.0D));
            }
        }
        fogColor = parsed;
    }

    private static int channel(JsonObject color, String name) {
        int value = GsonHelper.getAsInt(color, name);
        if (value < 0 || value > 255)
            throw new IllegalArgumentException("Bowels fog " + name + " must be between 0 and 255");
        return value;
    }

    public Optional<Vec3> getFogColor() {
        return fogColor;
    }
}
