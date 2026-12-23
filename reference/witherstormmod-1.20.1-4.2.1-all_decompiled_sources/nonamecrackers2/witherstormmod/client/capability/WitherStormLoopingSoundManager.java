/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.capability;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import nonamecrackers2.witherstormmod.client.audio.ISoundManager;
import nonamecrackers2.witherstormmod.client.audio.WitherStormSoundLoop;
import nonamecrackers2.witherstormmod.client.audio.WitherStormTractorBeamLoop;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

public class WitherStormLoopingSoundManager
implements ISoundManager {
    private final Minecraft minecraft;
    private final Int2ObjectMap<WitherStormSoundLoop> sounds = new Int2ObjectOpenHashMap();
    private final Int2ObjectMap<WitherStormSoundLoop> pendingReplacements = new Int2ObjectOpenHashMap();
    private final Int2ObjectMap<WitherStormSoundLoop> additional = new Int2ObjectOpenHashMap();
    private final Int2ObjectMap<WitherStormTractorBeamLoop[]> beamLoops = new Int2ObjectOpenHashMap();

    public WitherStormLoopingSoundManager(Minecraft mc) {
        this.minecraft = mc;
    }

    public WitherStormLoopingSoundManager() {
        this.minecraft = null;
    }

    public void tick() {
        this.applyPendingReplacements();
        this.removeAllPendingRemovals();
    }

    private void applyPendingReplacements() {
        ObjectIterator<Int2ObjectMap.Entry<WitherStormSoundLoop>> iterator = (ObjectIterator<Int2ObjectMap.Entry<WitherStormSoundLoop>>)(ObjectIterator)this.pendingReplacements.int2ObjectEntrySet().iterator();
        while (true) {
            if (!iterator.hasNext()) break;
            Int2ObjectMap.Entry<WitherStormSoundLoop> entry = (Int2ObjectMap.Entry<WitherStormSoundLoop>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)iterator.next();
            ((WitherStormSoundLoop)this.sounds.get(entry.getIntKey())).stopSound();
            WitherStormSoundLoop replacement = (WitherStormSoundLoop)entry.getValue();
            this.sounds.replace(entry.getIntKey(), replacement);
            this.pendingReplacements.remove(entry.getIntKey());
            this.minecraft.m_91106_().m_120372_(replacement);
        }
    }

    private void removeAllPendingRemovals() {
        ObjectIterator<Int2ObjectMap.Entry<WitherStormSoundLoop>> iterator = (ObjectIterator<Int2ObjectMap.Entry<WitherStormSoundLoop>>)(ObjectIterator)this.sounds.int2ObjectEntrySet().iterator();
        while (true) {
            if (!iterator.hasNext()) break;
            Int2ObjectMap.Entry<WitherStormSoundLoop> entry = (Int2ObjectMap.Entry<WitherStormSoundLoop>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)iterator.next();
            WitherStormSoundLoop sound = (WitherStormSoundLoop)entry.getValue();
            if (!sound.m_7801_()) {
                continue;
            }
            iterator.remove();
        }
        ObjectIterator<Int2ObjectMap.Entry<WitherStormTractorBeamLoop[]>> iterator1 = (ObjectIterator<Int2ObjectMap.Entry<WitherStormTractorBeamLoop[]>>)(ObjectIterator)this.beamLoops.int2ObjectEntrySet().iterator();
        while (true) {
            if (!iterator1.hasNext()) break;
            Int2ObjectMap.Entry<WitherStormTractorBeamLoop[]> entry = (Int2ObjectMap.Entry<WitherStormTractorBeamLoop[]>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)iterator1.next();
            WitherStormTractorBeamLoop[] loops = (WitherStormTractorBeamLoop[])entry.getValue();
            int i = 0;
            while (i < loops.length) {
                if (loops[i] == null) {
                    i++;
                    continue;
                }
                if (!loops[i].m_7801_()) {
                    i++;
                    continue;
                }
                loops[i] = null;
                i++;
            }
        }
        ObjectIterator<Int2ObjectMap.Entry<WitherStormSoundLoop>> iterator2 = (ObjectIterator<Int2ObjectMap.Entry<WitherStormSoundLoop>>)(ObjectIterator)this.additional.int2ObjectEntrySet().iterator();
        while (true) {
            if (!iterator2.hasNext()) break;
            Int2ObjectMap.Entry<WitherStormSoundLoop> entry = (Int2ObjectMap.Entry<WitherStormSoundLoop>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)iterator2.next();
            WitherStormSoundLoop sound = (WitherStormSoundLoop)entry.getValue();
            if (!sound.m_7801_()) {
                continue;
            }
            iterator2.remove();
        }
    }

    public void putSound(int id, WitherStormSoundLoop sound) {
        if (!this.sounds.containsKey(id)) {
            this.minecraft.m_91106_().m_120372_(sound);
            this.sounds.put(id, sound);
        }
    }

    public void putAdditionalSound(int id, WitherStormSoundLoop sound) {
        if (!this.additional.containsKey(id)) {
            this.minecraft.m_91106_().m_120372_(sound);
            this.additional.put(id, sound);
        }
    }

    public void refresh() {
        ObjectIterator<Int2ObjectMap.Entry<WitherStormSoundLoop>> iterator = (ObjectIterator<Int2ObjectMap.Entry<WitherStormSoundLoop>>)(ObjectIterator)this.sounds.int2ObjectEntrySet().iterator();
        while (true) {
            if (!iterator.hasNext()) break;
            Int2ObjectMap.Entry<WitherStormSoundLoop> entry = (Int2ObjectMap.Entry<WitherStormSoundLoop>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)iterator.next();
            WitherStormSoundLoop sound = (WitherStormSoundLoop)entry.getValue();
            sound.forceStop();
            int key = entry.getIntKey();
            this.sounds.remove(entry.getIntKey());
            if (key == 0) {
                continue;
            }
            this.putSound(key, new WitherStormSoundLoop(sound.getPos(), sound.getSoundEvent()));
        }
        ObjectIterator<Int2ObjectMap.Entry<WitherStormTractorBeamLoop[]>> iterator1 = (ObjectIterator<Int2ObjectMap.Entry<WitherStormTractorBeamLoop[]>>)(ObjectIterator)this.beamLoops.int2ObjectEntrySet().iterator();
        while (true) {
            if (!iterator1.hasNext()) break;
            Int2ObjectMap.Entry<WitherStormTractorBeamLoop[]> entry = (Int2ObjectMap.Entry<WitherStormTractorBeamLoop[]>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)iterator1.next();
            WitherStormTractorBeamLoop[] loops = (WitherStormTractorBeamLoop[])entry.getValue();
            int i = 0;
            while (i < loops.length) {
                if (loops[i] == null) {
                    i++;
                    continue;
                }
                loops[i].forceStop();
                WitherStormTractorBeamLoop newLoop = new WitherStormTractorBeamLoop((WitherStormEntity)loops[i].getEntity(), loops[i].getHead());
                loops[i] = null;
                this.putBeamSound(((WitherStormEntity)newLoop.getEntity()).m_19879_(), newLoop.getHead(), newLoop);
                i++;
            }
        }
        ObjectIterator<Int2ObjectMap.Entry<WitherStormSoundLoop>> iterator2 = (ObjectIterator<Int2ObjectMap.Entry<WitherStormSoundLoop>>)(ObjectIterator)this.additional.int2ObjectEntrySet().iterator();
        while (true) {
            if (!iterator2.hasNext()) break;
            Int2ObjectMap.Entry<WitherStormSoundLoop> entry = (Int2ObjectMap.Entry<WitherStormSoundLoop>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)iterator2.next();
            WitherStormSoundLoop sound = (WitherStormSoundLoop)entry.getValue();
            sound.forceStop();
            int key = entry.getIntKey();
            this.additional.remove(entry.getIntKey());
            if (key == 0) {
                continue;
            }
            this.putSound(key, new WitherStormSoundLoop(sound.getPos(), sound.getSoundEvent()));
        }
    }

    public WitherStormSoundLoop getSound(int id) {
        return (WitherStormSoundLoop)this.sounds.get(id);
    }

    public WitherStormSoundLoop getAdditional(int id) {
        return (WitherStormSoundLoop)this.additional.get(id);
    }

    public WitherStormTractorBeamLoop[] getBeamSound(int id) {
        return (WitherStormTractorBeamLoop[])this.beamLoops.get(id);
    }

    public void putBeamSound(int id, int head, WitherStormTractorBeamLoop loop) {
        WitherStormTractorBeamLoop[] loops = new WitherStormTractorBeamLoop[3];
        if (this.beamLoops.containsKey(id)) {
            loops = (WitherStormTractorBeamLoop[])this.beamLoops.get(id);
        }
        loops[head] = loop;
        this.beamLoops.put(id, loops);
        this.minecraft.m_91106_().m_120372_(loop);
    }

    public boolean alreadyHasLoop(int id, int head) {
        if (this.beamLoops.containsKey(id)) {
            WitherStormTractorBeamLoop[] loop = (WitherStormTractorBeamLoop[])this.beamLoops.get(id);
            return !(loop[head] == null) && (!(loop[head].m_7801_()));
        }
        return false;
    }

    public void stopSound(int id) {
        if (this.sounds.containsKey(id)) {
            ((WitherStormSoundLoop)this.sounds.get(id)).stopSound();
        }
    }

    public void stopAdditional(int id) {
        if (this.additional.containsKey(id)) {
            ((WitherStormSoundLoop)this.additional.get(id)).stopSound();
        }
    }

    public void replace(int id, WitherStormSoundLoop sound) {
        this.pendingReplacements.putIfAbsent(id, sound);
    }

    public WitherStormSoundLoop getReplacement(int id) {
        return (WitherStormSoundLoop)this.pendingReplacements.get(id);
    }

    public boolean alreadyHasReplacement(int id) {
        return this.pendingReplacements.containsKey(id);
    }

    public static SoundEvent getSoundBasedOnDistance(float distance) {
        SoundEvent event = (SoundEvent)WitherStormModSoundEvents.WITHER_STORM_CLOSE_LOOP.get();
        if (distance > 3f && distance < 6f) {
            event = (SoundEvent)WitherStormModSoundEvents.WITHER_STORM_DISTANT_LOOP.get();
        } else {
            if (distance > 6f) {
                event = (SoundEvent)WitherStormModSoundEvents.WITHER_STORM_FAR_LOOP.get();
            }
        }
        return event;
    }
}
