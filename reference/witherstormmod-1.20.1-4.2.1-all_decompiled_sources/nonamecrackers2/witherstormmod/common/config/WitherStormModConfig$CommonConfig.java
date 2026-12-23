/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.config;

import java.util.List;
import net.minecraftforge.common.ForgeConfigSpec;
import nonamecrackers2.crackerslib.common.config.ConfigHelper;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;

public class WitherStormModConfig$CommonConfig
extends ConfigHelper {
    public final ForgeConfigSpec.ConfigValue<Boolean> blockClustersDropItems;
    public final ForgeConfigSpec.ConfigValue<Boolean> shouldPickUpVehicles;
    public final ForgeConfigSpec.ConfigValue<Boolean> phantomsOrbitWitherStorm;
    public final ForgeConfigSpec.ConfigValue<Boolean> playerCannotDismountTentacles;
    public final ForgeConfigSpec.ConfigValue<Boolean> injectCustomAiBehavior;
    public final ForgeConfigSpec.ConfigValue<List<? extends String>> injectAiMobBlacklist;
    public final ForgeConfigSpec.ConfigValue<Boolean> autoSpawnWitherStorm;
    public final ForgeConfigSpec.ConfigValue<Integer> autoSpawnTime;

    private WitherStormModConfig$CommonConfig(ForgeConfigSpec.Builder builder) {
        super(builder, "witherstormmod");
        builder.comment("Common options").push("common");
        this.blockClustersDropItems = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(false), "blockClustersDropItems", true, "Toggle to enable/disable drops from Block Clusters. NOTE: Enabling this feature can cause world lag");
        this.shouldPickUpVehicles = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "shouldPickUpVehicles", false, "Specifies if the current entity the Wither Storm is picking up has a vehicle, that it should pick it up as well. Ex: Should pick up a player riding a boat");
        this.phantomsOrbitWitherStorm = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "phantomsOrbitWitherStorm", true, "Specifies if phantoms AI should be overriden to allow circling above any nearby Wither Storms. Disable if you wish for default behaviour and/or if issues arise");
        this.playerCannotDismountTentacles = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "playerCannotDismountTentacles", false, "Specifies if players should not be able to dismount a tentacle entity. Disable if facing compatibility issues");
        this.injectCustomAiBehavior = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "injectCustomAiBehavior", true, "Specifies if custom AI behavior should be injected into certain entities (such as mobs running away from the Wither Storm). Disable if facing compatibility issues");
        this.injectAiMobBlacklist = this.createListValue(String.class, WitherStormModConfig.CommonConfig::lambda$new$0, WitherStormModConfig.CommonConfig::lambda$new$1, "injectAiMobBlacklist", true, "A list of mobs that should not have custom AI injected into them");
        this.autoSpawnWitherStorm = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(false), "autoSpawnWitherStorm", false, "Specifies if the Wither Storm should automatically be spawned upon world creation");
        this.autoSpawnTime = (ForgeConfigSpec.ConfigValue<Integer>)(ForgeConfigSpec.ConfigValue)this.createRangedIntValue(1, 0, 120, "autoSpawnTime", false, "Specifies the amount of time (in minutes) required for the Wither Storm to automatically spawn, if enabled");
        builder.pop();
    }
}
