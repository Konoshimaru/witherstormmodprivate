/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.init;

import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.client.audio.ISoundManager;
import nonamecrackers2.witherstormmod.client.audio.bosstheme.BossThemeManager;
import nonamecrackers2.witherstormmod.client.capability.BowelsEffectsManager;
import nonamecrackers2.witherstormmod.client.capability.CommandBlockSoundManager;
import nonamecrackers2.witherstormmod.client.capability.FormidiBladeLoopManager;
import nonamecrackers2.witherstormmod.client.capability.FormidibombEffectsManager;
import nonamecrackers2.witherstormmod.client.capability.PlayerCameraShaker;
import nonamecrackers2.witherstormmod.client.capability.PlayerScreenBlinder;
import nonamecrackers2.witherstormmod.client.capability.PlayerTractorBeamEffects;
import nonamecrackers2.witherstormmod.client.capability.SoundManagersHolder;
import nonamecrackers2.witherstormmod.client.capability.WitherStormDistantRenderer;
import nonamecrackers2.witherstormmod.client.capability.WitherStormHeadSoundManager;
import nonamecrackers2.witherstormmod.client.capability.WitherStormLoopingSoundManager;
import nonamecrackers2.witherstormmod.client.capability.WitheredSymbiontSoundManager;
import nonamecrackers2.witherstormmod.client.capability.WitheredSymbiontSpellLoopManager;
import nonamecrackers2.witherstormmod.client.event.WitherStormAmbienceEffects;

public class WitherStormModClientCapabilities {
    public static final Capability<WitherStormDistantRenderer> DISTANT_RENDERER = (Capability<WitherStormDistantRenderer>)(Capability)CapabilityManager.get(new WitherStormModClientCapabilities.1());
    public static final Capability<SoundManagersHolder> SOUND_MANAGERS = (Capability<SoundManagersHolder>)(Capability)CapabilityManager.get(new WitherStormModClientCapabilities.2());
    public static final Capability<WitherStormLoopingSoundManager> LOOPING_MANAGER = (Capability<WitherStormLoopingSoundManager>)(Capability)CapabilityManager.get(new WitherStormModClientCapabilities.3());
    public static final Capability<PlayerCameraShaker> CAMERA_SHAKER = (Capability<PlayerCameraShaker>)(Capability)CapabilityManager.get(new WitherStormModClientCapabilities.4());
    public static final Capability<FormidibombEffectsManager> FORMIDIBOMB_EFFECTS = (Capability<FormidibombEffectsManager>)(Capability)CapabilityManager.get(new WitherStormModClientCapabilities.5());
    public static final Capability<PlayerScreenBlinder> SCREEN_BLINDER = (Capability<PlayerScreenBlinder>)(Capability)CapabilityManager.get(new WitherStormModClientCapabilities.6());
    public static final Capability<CommandBlockSoundManager> COMMAND_BLOCK_SOUND_MANAGER = (Capability<CommandBlockSoundManager>)(Capability)CapabilityManager.get(new WitherStormModClientCapabilities.7());
    public static final Capability<WitheredSymbiontSpellLoopManager> WITHERED_SYMBIONT_SPELL_LOOP_MANAGER = (Capability<WitheredSymbiontSpellLoopManager>)(Capability)CapabilityManager.get(new WitherStormModClientCapabilities.8());
    public static final Capability<WitheredSymbiontSoundManager> WITHERED_SYMBIONT_SOUND_MANAGER = (Capability<WitheredSymbiontSoundManager>)(Capability)CapabilityManager.get(new WitherStormModClientCapabilities.9());
    public static final Capability<BossThemeManager> BOSS_THEME_MANAGER = (Capability<BossThemeManager>)(Capability)CapabilityManager.get(new WitherStormModClientCapabilities.10());
    public static final Capability<BowelsEffectsManager> BOWELS_EFFECTS_MANAGER = (Capability<BowelsEffectsManager>)(Capability)CapabilityManager.get(new WitherStormModClientCapabilities.11());
    public static final Capability<WitherStormHeadSoundManager> WITHER_STORM_HEAD_SOUND_MANAGER = (Capability<WitherStormHeadSoundManager>)(Capability)CapabilityManager.get(new WitherStormModClientCapabilities.12());
    public static final Capability<PlayerTractorBeamEffects> TRACTOR_BEAM_EFFECTS = (Capability<PlayerTractorBeamEffects>)(Capability)CapabilityManager.get(new WitherStormModClientCapabilities.13());
    public static final Capability<WitherStormAmbienceEffects> AMBIENT_EFFECTS = (Capability<WitherStormAmbienceEffects>)(Capability)CapabilityManager.get(new WitherStormModClientCapabilities.14());
    public static final Capability<FormidiBladeLoopManager> FORMIDI_BLADE_LOOP_MANAGER = (Capability<FormidiBladeLoopManager>)(Capability)CapabilityManager.get(new WitherStormModClientCapabilities.15());

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(WitherStormDistantRenderer.class);
        event.register(SoundManagersHolder.class);
        event.register(WitherStormLoopingSoundManager.class);
        event.register(PlayerCameraShaker.class);
        event.register(FormidibombEffectsManager.class);
        event.register(PlayerScreenBlinder.class);
        event.register(CommandBlockSoundManager.class);
        event.register(WitheredSymbiontSpellLoopManager.class);
        event.register(WitheredSymbiontSoundManager.class);
        event.register(BossThemeManager.class);
        event.register(BowelsEffectsManager.class);
        event.register(WitherStormHeadSoundManager.class);
        event.register(PlayerTractorBeamEffects.class);
        event.register(WitherStormAmbienceEffects.class);
        event.register(FormidiBladeLoopManager.class);
    }

    public static void attachWorldCapabilities(AttachCapabilitiesEvent<Level> event) {
        Level world = (Level)event.getObject();
        if (world.f_46443_) {
            Minecraft mc = Minecraft.m_91087_();
            LazyOptional<WitherStormDistantRenderer> distantRenderer = LazyOptional.of(WitherStormModClientCapabilities::lambda$attachWorldCapabilities$0 /* captured: mc */);
            event.addCapability(new ResourceLocation("witherstormmod", "distant_renderer"), new WitherStormModClientCapabilities.16(distantRenderer));
            Objects.requireNonNull(distantRenderer);
            event.addListener(distantRenderer::invalidate);
            if (world.m_46472_().m_135782_().equals(WitherStormMod.bowelsLocation())) {
                LazyOptional<BowelsEffectsManager> bowelsEffects = LazyOptional.of(WitherStormModClientCapabilities::lambda$attachWorldCapabilities$1 /* captured: mc */);
                event.addCapability(new ResourceLocation("witherstormmod", "bowels_effects_manager"), new WitherStormModClientCapabilities.17(bowelsEffects));
                Objects.requireNonNull(bowelsEffects);
                event.addListener(bowelsEffects::invalidate);
            }
            LazyOptional<WitherStormAmbienceEffects> ambientEffects = LazyOptional.of(WitherStormModClientCapabilities::lambda$attachWorldCapabilities$2 /* captured: mc */);
            event.addCapability(new ResourceLocation("witherstormmod", "wither_storm_ambience_effects"), new WitherStormModClientCapabilities.18(ambientEffects));
            Objects.requireNonNull(ambientEffects);
            event.addListener(ambientEffects::invalidate);
            SoundManagersHolder holder = new SoundManagersHolder();
            LazyOptional<SoundManagersHolder> holderOptional = LazyOptional.of(WitherStormModClientCapabilities::lambda$attachWorldCapabilities$3 /* captured: holder */);
            event.addCapability(new ResourceLocation("witherstormmod", "sound_managers_holder"), new WitherStormModClientCapabilities.19(holderOptional));
            Objects.requireNonNull(holderOptional);
            event.addListener(holderOptional::invalidate);
            WitherStormModClientCapabilities.registerSoundManager(event, holder, "looping_sound_manager", (ISoundManager)new WitherStormLoopingSoundManager(mc), LOOPING_MANAGER);
            WitherStormModClientCapabilities.registerSoundManager(event, holder, "formidibomb_effects_manager", (ISoundManager)new FormidibombEffectsManager(mc), FORMIDIBOMB_EFFECTS);
            WitherStormModClientCapabilities.registerSoundManager(event, holder, "command_block_sound_manager", (ISoundManager)new CommandBlockSoundManager(mc), COMMAND_BLOCK_SOUND_MANAGER);
            WitherStormModClientCapabilities.registerSoundManager(event, holder, "withered_symbiont_spell_loop_manager", (ISoundManager)new WitheredSymbiontSpellLoopManager(mc), WITHERED_SYMBIONT_SPELL_LOOP_MANAGER);
            WitherStormModClientCapabilities.registerSoundManager(event, holder, "withered_symbiont_sound_manager", (ISoundManager)new WitheredSymbiontSoundManager(mc), WITHERED_SYMBIONT_SOUND_MANAGER);
            WitherStormModClientCapabilities.registerSoundManager(event, holder, "boss_theme_manager", (ISoundManager)new BossThemeManager(mc), BOSS_THEME_MANAGER);
            WitherStormModClientCapabilities.registerSoundManager(event, holder, "wither_storm_head_sound_manager", (ISoundManager)new WitherStormHeadSoundManager(mc), WITHER_STORM_HEAD_SOUND_MANAGER);
            WitherStormModClientCapabilities.registerSoundManager(event, holder, "formidi_blade_loop_manager", (ISoundManager)new FormidiBladeLoopManager(mc), FORMIDI_BLADE_LOOP_MANAGER);
        }
    }

    private static <H> void registerSoundManager(AttachCapabilitiesEvent<Level> event, SoundManagersHolder holder, String id, ISoundManager manager, Capability<H> capability) {
        LazyOptional<ISoundManager> optional = LazyOptional.of(WitherStormModClientCapabilities::lambda$registerSoundManager$4 /* captured: manager */);
        event.addCapability(new ResourceLocation("witherstormmod", id), new WitherStormModClientCapabilities.20(capability, optional));
        Objects.requireNonNull(optional);
        event.addListener(optional::invalidate);
        holder.putManager(manager);
    }

    public static void attachEntityCapabilities(AttachCapabilitiesEvent<Entity> event) {
        Entity entity = (Entity)event.getObject();
        if (entity instanceof LocalPlayer) {
            LocalPlayer player = (LocalPlayer)entity;
            LazyOptional<PlayerCameraShaker> cameraShaker = LazyOptional.of(WitherStormModClientCapabilities::lambda$attachEntityCapabilities$5 /* captured: player */);
            event.addCapability(new ResourceLocation("witherstormmod", "camera_shaker"), new WitherStormModClientCapabilities.21(cameraShaker));
            Objects.requireNonNull(cameraShaker);
            event.addListener(cameraShaker::invalidate);
            LazyOptional<PlayerScreenBlinder> screenBlinder = LazyOptional.of(PlayerScreenBlinder::new);
            event.addCapability(new ResourceLocation("witherstormmod", "blinder"), new WitherStormModClientCapabilities.22(screenBlinder));
            Objects.requireNonNull(screenBlinder);
            event.addListener(screenBlinder::invalidate);
            LazyOptional<PlayerTractorBeamEffects> tractorBeamEffects = LazyOptional.of(WitherStormModClientCapabilities::lambda$attachEntityCapabilities$6 /* captured: player */);
            event.addCapability(new ResourceLocation("witherstormmod", "tractor_beam_effects"), new WitherStormModClientCapabilities.23(tractorBeamEffects));
            Objects.requireNonNull(tractorBeamEffects);
            event.addListener(tractorBeamEffects::invalidate);
        }
    }
}
