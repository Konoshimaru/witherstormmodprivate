/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.bossfight;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.entity.bossfight.BossfightPhase;

public class BossfightManager<T extends Entity> {
    private final T entity;
    private final Int2ObjectMap<AdvanceableBossfightPhase<T>> phases;
    @Nullable
    private AdvanceableBossfightPhase<T> currentPhase;
    private int phaseIndex;
    private int ticksSincePhaseInit;

    private BossfightManager(BossfightPhase<T> defaultPhase, AdvanceableBossfightPhase.PhaseAdvancement advancement, int next, T entity) {
        this.phases = new Int2ObjectOpenHashMap();
        this.entity = entity;
        BossfightManager<T> tmp0 = (BossfightManager<T>)(BossfightManager)this.addPhase(0, defaultPhase, advancement, next);
        this.setCurrentPhase(0);
    }

    public BossfightManager(BossfightPhase<T> defaultPhase, AdvanceableBossfightPhase.PhaseAdvancement advancement, T entity) {
        this(defaultPhase, advancement, 0, entity);
        if (advancement == AdvanceableBossfightPhase.PhaseAdvancement.SPECIFIED) {
            throw new IllegalArgumentException("Use BossFightManager(defaultPhase, next, entity) instead");
        }
    }

    public BossfightManager(BossfightPhase<T> defaultPhase, int next, T entity) {
        this(defaultPhase, AdvanceableBossfightPhase.PhaseAdvancement.SPECIFIED, next, entity);
    }

    public BossfightManager(BossfightPhase<T> defaultPhase, T entity) {
        this(defaultPhase, AdvanceableBossfightPhase.PhaseAdvancement.NEXT, 0, entity);
    }

    private BossfightManager<T> addPhase(int key, BossfightPhase<T> phase, AdvanceableBossfightPhase.PhaseAdvancement advancement, int next) {
        this.phases.put(key, new AdvanceableBossfightPhase(phase, advancement, key));
        return (BossfightManager<T>)(BossfightManager)this;
    }

    public BossfightManager<T> addPhase(int key, BossfightPhase<T> phase, AdvanceableBossfightPhase.PhaseAdvancement advancement) {
        if (advancement == AdvanceableBossfightPhase.PhaseAdvancement.SPECIFIED) {
            throw new IllegalArgumentException("Use addPhase(key, phase, next) instead");
        }
        return (BossfightManager<T>)(BossfightManager)this.addPhase(key, phase, advancement, 0);
    }

    public BossfightManager<T> addPhase(int key, BossfightPhase<T> phase, int next) {
        return (BossfightManager<T>)(BossfightManager)this.addPhase(key, phase, AdvanceableBossfightPhase.PhaseAdvancement.SPECIFIED, next);
    }

    public BossfightManager<T> addPhase(int key, BossfightPhase<T> phase) {
        return (BossfightManager<T>)(BossfightManager)this.addPhase(key, phase, AdvanceableBossfightPhase.PhaseAdvancement.NEXT, 0);
    }

    public void tick() {
        this.ticksSincePhaseInit = this.ticksSincePhaseInit + 1;
        this.currentPhase.getPhase().tick(this, this.entity);
        if (this.currentPhase.getPhase().shouldAdvance(this, this.entity)) {
            this.currentPhase.advance(this);
        }
    }

    public void goToNextPhase() {
        int nextPhase = this.phaseIndex + 1;
        if (nextPhase > this.phases.size() - 1) {
            nextPhase = 0;
        }
        this.setCurrentPhase(nextPhase);
    }

    public void goToPreviousPhase() {
        int nextPhase = this.phaseIndex - 1;
        if (nextPhase < 0) {
            nextPhase = this.phases.size() - 1;
        }
        this.setCurrentPhase(nextPhase);
    }

    public void setCurrentPhase(int key) {
        if (this.currentPhase != null) {
            this.currentPhase.getPhase().finish(this, this.entity);
        }
        this.phaseIndex = key;
        this.currentPhase = (AdvanceableBossfightPhase<T>)(AdvanceableBossfightPhase)(AdvanceableBossfightPhase)this.phases.get(key);
        this.currentPhase.getPhase().init(this, this.entity);
        this.ticksSincePhaseInit = 0;
    }

    public void setCurrentFromNextInOrder(BossfightPhase<T> phase) {
        ObjectIterator var2 = this.phases.int2ObjectEntrySet().iterator();
        while (true) {
            if (!var2.hasNext()) break;
            Int2ObjectMap.Entry<AdvanceableBossfightPhase<T>> entry = (Int2ObjectMap.Entry<AdvanceableBossfightPhase<T>>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)var2.next();
            AdvanceableBossfightPhase<T> value = (AdvanceableBossfightPhase<T>)(AdvanceableBossfightPhase)(AdvanceableBossfightPhase)entry.getValue();
            if (value.getPhase() == phase) {
                this.setCurrentPhase(entry.getIntKey());
                break;
            }
        }
    }

    public BossfightPhase<T> getPhase(int key) {
        return (BossfightPhase<T>)(BossfightPhase)((AdvanceableBossfightPhase)this.phases.get(key)).getPhase();
    }

    public int getTicksSincePhaseInit() {
        return this.ticksSincePhaseInit;
    }

    public BossfightPhase<T> getCurrentPhase() {
        return (BossfightPhase<T>)(BossfightPhase)this.currentPhase.getPhase();
    }

    public int getCurrentPhaseIndex() {
        return this.phaseIndex;
    }

    public CompoundTag write() {
        CompoundTag compound = new CompoundTag();
        compound.m_128405_("CurrentPhase", this.phaseIndex);
        compound.m_128405_("PhaseTicks", this.ticksSincePhaseInit);
        return compound;
    }

    public void read(CompoundTag compound) {
        this.setCurrentPhase(compound.m_128451_("CurrentPhase"));
        this.ticksSincePhaseInit = compound.m_128451_("PhaseTicks");
    }
}
