/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.capability;

import java.util.Iterator;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import nonamecrackers2.witherstormmod.api.common.entity.WitherStormBase;
import nonamecrackers2.witherstormmod.client.init.WitherStormModClientCapabilities;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;

public class PlayerTractorBeamEffects {
    private final LocalPlayer player;
    private int ticksInTractorBeam;

    public PlayerTractorBeamEffects(LocalPlayer player) {
        this.player = player;
    }

    public PlayerTractorBeamEffects() {
        this.player = null;
    }

    public <T extends LivingEntity & WitherStormBase> void tick() {
        boolean flag = false;
        if (EntitySelector.f_20408_.test(this.player)) {
            Iterator var2 = this.player.f_108545_.m_104735_().iterator();
            while (true) {
                if (!var2.hasNext()) break;
                Entity entity = (Entity)var2.next();
                if (entity instanceof LivingEntity) {
                    LivingEntity living = (LivingEntity)entity;
                    if (living instanceof WitherStormBase) {
                        WitherStormBase storm = (WitherStormBase)living;
                        T t = (T)(LivingEntity)storm;
                        if (((Boolean)TractorBeamHelper.isInsideTractorBeam(this.player, t, 4.0).getFirst()).booleanValue()) {
                            flag = true;
                            break;
                        }
                    }
                }
            }
        }
        if (flag) {
            if (this.ticksInTractorBeam < 240) {
                this.ticksInTractorBeam = this.ticksInTractorBeam + 1;
            }
        } else {
            if (this.ticksInTractorBeam > 0) {
                this.ticksInTractorBeam = this.ticksInTractorBeam - 1;
            }
        }
    }

    public int getTicksInTractorBeam() {
        return this.ticksInTractorBeam;
    }

    public float getPercent() {
        return (float)Math.min(this.getTicksInTractorBeam(), 120) / 240f;
    }

    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            event.player.getCapability(WitherStormModClientCapabilities.TRACTOR_BEAM_EFFECTS).ifPresent(PlayerTractorBeamEffects::tick);
        }
    }
}
