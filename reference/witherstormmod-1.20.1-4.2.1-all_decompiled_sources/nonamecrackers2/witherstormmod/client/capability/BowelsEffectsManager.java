/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.capability;

import java.util.Iterator;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.client.capability.PlayerCameraShaker;
import nonamecrackers2.witherstormmod.client.init.WitherStormModClientCapabilities;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

public class BowelsEffectsManager {
    private final Minecraft minecraft;
    private final Random random = new Random();
    private int nextTremble = 300 + this.random.nextInt(600);
    private int nextScream = 100 + this.random.nextInt(240);

    public BowelsEffectsManager(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public BowelsEffectsManager() {
        this.minecraft = null;
    }

    public void tick() {
        LocalPlayer player = this.minecraft.f_91074_;
        float timeReduction = 1f;
        CommandBlockEntity lowest = null;
        float lowestHealth = -1f;
        Iterator var5 = this.minecraft.f_91073_.m_104735_().iterator();
        while (true) {
            if (!var5.hasNext()) break;
            Entity entity = (Entity)var5.next();
            if (!(entity instanceof CommandBlockEntity)) {
                continue;
            }
            CommandBlockEntity commandBlock = (CommandBlockEntity)entity;
            if (lowestHealth == -1f || commandBlock.m_21223_() < lowestHealth) {
                lowest = commandBlock;
                lowestHealth = commandBlock.m_21223_();
            }
        }
        if (lowest != null) {
            if (lowest.m_21223_() < lowest.m_21233_()) {
                timeReduction = Math.max(0.05f, lowest.m_21223_() / lowest.m_21233_() * 0.3f);
                if (this.nextScream > 0) {
                    this.nextScream = this.nextScream - 1;
                    if (this.nextScream == 0) {
                        player.m_6330_((SoundEvent)WitherStormModSoundEvents.BOWELS_LOUD_HURT.get(), SoundSource.AMBIENT, 1f, 1f);
                        this.nextScream = 120 + this.random.nextInt(120);
                    }
                }
            }
        }
        if (this.nextTremble > 0) {
            this.nextTremble = this.nextTremble - 1;
            if (this.nextTremble == 0) {
                float extraShakeStrength = 0f;
                if (lowest != null && lowest.m_21223_() < lowest.m_21233_()) {
                    extraShakeStrength = 4f;
                }
                PlayerCameraShaker shaker = (PlayerCameraShaker)player.getCapability(WitherStormModClientCapabilities.CAMERA_SHAKER).orElse(null);
                if (shaker != null) {
                    shaker.shake(60f, 2f + extraShakeStrength);
                }
                player.m_6330_((SoundEvent)WitherStormModSoundEvents.BOWELS_TREMBLE.get(), SoundSource.AMBIENT, 1f, 1f);
                this.nextTremble = (int)((float)(240 + this.random.nextInt(720)) * timeReduction);
            }
        }
    }
}
