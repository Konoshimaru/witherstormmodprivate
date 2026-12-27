/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.audio;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.client.audio.FadingSoundLoop;
import nonamecrackers2.witherstormmod.client.audio.IForceStoppableSound;
import nonamecrackers2.witherstormmod.client.audio.ISoundManager;

public abstract class EntitySoundManager<T extends Entity, L extends AbstractTickableSoundInstance & IForceStoppableSound>
implements ISoundManager {
    protected final Minecraft minecraft;
    protected final Class<T> entityClass;
    protected final List<L> loops = new ArrayList();

    public EntitySoundManager(Minecraft minecraft, Class<T> entityClass) {
        this.minecraft = minecraft;
        this.entityClass = entityClass;
    }

    public void tick() {
        ClientLevel world = this.minecraft.f_91073_;
        Iterator var2 = world.m_104735_().iterator();
        while (true) {
            if (!var2.hasNext()) break;
            Entity entity = (Entity)var2.next();
            if (!this.entityClass.isInstance(entity)) {
                continue;
            }
            T t = (T)entity;
            if (!this.canPlay(t)) {
                continue;
            }
            this.putLoop((L)this.create(t));
        }
        int i = 0;
        while (true) {
            if (i >= this.loops.size()) break;
            L loop = (L)(AbstractTickableSoundInstance)this.loops.get(i);
            if (!loop.m_7801_()) {
                if (!(loop instanceof FadingSoundLoop)) {
                    i++;
                    continue;
                }
                if (!((FadingSoundLoop)loop).isStopping()) {
                    i++;
                    continue;
                }
            }
            this.loops.remove(i);
            i++;
        }
    }

    protected abstract boolean alreadyHasLoop(T var1);

    protected void putLoop(L loop) {
        if (!this.loops.contains(loop)) {
            this.loops.add(loop);
            this.minecraft.m_91106_().m_120372_(loop);
        }
    }

    protected boolean canPlay(T entity) {
        return !(this.alreadyHasLoop(entity)) && (!(!entity.m_6084_()));
    }

    public void refresh() {
        List<L> soundsToAdd = new ArrayList();
        int i = 0;
        while (true) {
            if (i >= this.loops.size()) break;
            L loop = (L)(AbstractTickableSoundInstance)this.loops.get(i);
            L newLoop = (L)this.copyFrom(loop);
            ((IForceStoppableSound)loop).forceStop();
            soundsToAdd.add(newLoop);
            this.minecraft.m_91106_().m_120372_(newLoop);
            i++;
        }
        this.loops.clear();
        this.loops.addAll(soundsToAdd);
    }

    protected abstract L create(T var1);

    protected abstract L copyFrom(L var1);
}
