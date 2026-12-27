/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.audio.bosstheme;

import java.util.Iterator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.client.audio.FadingSoundLoop;
import nonamecrackers2.witherstormmod.client.audio.IForceStoppableSound;
import nonamecrackers2.witherstormmod.client.audio.bosstheme.BossThemeManager;
import nonamecrackers2.witherstormmod.common.entity.BossThemeEntity;

public class BossThemeLoop
extends FadingSoundLoop
implements IForceStoppableSound {
    private final Minecraft minecraft;
    protected BossThemeEntity entity;
    protected final SoundEvent event;

    public BossThemeLoop(BossThemeEntity entity) {
        super(entity.getBossTheme(), entity.getCategory());
        this.f_119582_ = true;
        this.f_119580_ = SoundInstance.Attenuation.NONE;
        this.minecraft = Minecraft.m_91087_();
        this.entity = entity;
        this.event = entity.getBossTheme();
    }

    protected BossThemeLoop(BossThemeEntity entity, SoundEvent event) {
        super(event, entity.getCategory());
        this.minecraft = Minecraft.m_91087_();
        this.entity = entity;
        this.event = event;
    }

    public void m_7788_() {
        super.m_7788_();
        this.f_119575_ = this.entity.getPosition().m_7096_();
        this.f_119576_ = this.entity.getPosition().m_7098_();
        this.f_119577_ = this.entity.getPosition().m_7094_();
        if (!this.entity.shouldPlayBossTheme() || !BossThemeManager.inRange(this.entity, this.minecraft.f_91074_) || !BossThemeManager.hasGeneralAccessTo(this.entity, this.minecraft.f_91074_)) {
            ClientLevel world = this.minecraft.f_91073_;
            boolean flag = false;
            Iterator var3 = world.m_104735_().iterator();
            while (true) {
                if (!var3.hasNext()) break;
                Entity entity = (Entity)var3.next();
                if (entity instanceof BossThemeEntity) {
                    BossThemeEntity bossEntity = (BossThemeEntity)entity;
                    if (bossEntity.shouldPlayBossTheme()) {
                        if (this.entity.matches(bossEntity)) {
                            if (BossThemeManager.inRange(bossEntity, this.minecraft.f_91074_)) {
                                if (BossThemeManager.hasGeneralAccessTo(bossEntity, this.minecraft.f_91074_)) {
                                    this.entity = bossEntity;
                                    flag = true;
                                    break;
                                }
                            }
                        }
                    }
                }
            }
            if (!flag) {
                this.stopSound();
            }
        }
    }

    protected int getFadeTime() {
        return this.entity.getFadeTime();
    }

    public void forceStop() {
        this.m_119609_();
    }

    public BossThemeEntity getEntity() {
        return this.entity;
    }
}
