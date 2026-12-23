/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.bossfight;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.entity.bossfight.BossfightManager;

public class BossfightPhase<T extends Entity> {
    @Nullable
    private BossfightPhase<T> parent;
    private boolean hasFixedTime;
    private int time;
    private Predicate<T> shouldMoveToNextPhase;
    private Consumer<T> initAction;
    private Consumer<T> finishAction;
    private BiConsumer<Integer, T> action;

    public BossfightPhase(Consumer<T> initAction, Predicate<T> shouldMoveToNextPhase) {
        this.finishAction = BossfightPhase::lambda$new$0;
        this.action = BossfightPhase::lambda$new$1;
        this.initAction = initAction;
        this.shouldMoveToNextPhase = shouldMoveToNextPhase;
    }

    public BossfightPhase(Predicate<T> shouldMoveToNextPhase) {
        this(BossfightPhase::lambda$new$2, (Predicate<T>)(Predicate)(Predicate)shouldMoveToNextPhase);
    }

    public BossfightPhase(Consumer<T> initAction, int time) {
        this(initAction, BossfightPhase::lambda$new$3);
        BossfightPhase<T> tmp0 = (BossfightPhase<T>)(BossfightPhase)this.setFixedTime(time);
    }

    public static <T extends Entity> BossfightPhase<T> blank() {
        return new BossfightPhase(BossfightPhase::lambda$blank$4);
    }

    public static <T extends Entity> BossfightPhase<T> copyOf(BossfightPhase<T> parent, Consumer<T> initAction, Predicate<T> shouldMoveToNextPhase) {
        BossfightPhase<T> phase = (BossfightPhase<T>)(BossfightPhase)new BossfightPhase(parent.initAction.andThen(initAction), (Predicate)parent.shouldMoveToNextPhase.or(shouldMoveToNextPhase)).setTickAction(parent.action).setFinishAction(parent.finishAction);
        if (parent.hasFixedTime) {
            BossfightPhase<T> tmp0 = (BossfightPhase<T>)(BossfightPhase)phase.setFixedTime(parent.time);
        }
        phase.parent = parent;
        return phase;
    }

    public BossfightPhase<T> setTickAction(BiConsumer<Integer, T> action) {
        this.action = action;
        return (BossfightPhase<T>)(BossfightPhase)this;
    }

    public BossfightPhase<T> setFinishAction(Consumer<T> action) {
        this.finishAction = action;
        return (BossfightPhase<T>)(BossfightPhase)this;
    }

    public BossfightPhase<T> setFixedTime(int time) {
        this.hasFixedTime = true;
        this.time = time;
        return (BossfightPhase<T>)(BossfightPhase)this;
    }

    public void init(BossfightManager<T> manager, T entity) {
        this.initAction.accept(entity);
    }

    public void tick(BossfightManager<T> manager, T entity) {
        this.action.accept(Integer.valueOf(manager.getTicksSincePhaseInit()), entity);
    }

    public void finish(BossfightManager<T> manager, T entity) {
        this.finishAction.accept(entity);
    }

    public boolean shouldAdvance(BossfightManager<T> manager, T entity) {
        if (this.hasFixedTime) {
            return manager.getTicksSincePhaseInit() > this.time;
        }
        return this.shouldMoveToNextPhase.test(entity);
    }

    public boolean equals(Object obj) {
        if (super.equals(obj)) {
            return true;
        }
        if (this.parent != null) {
            BossfightPhase<T> current = (BossfightPhase<T>)(BossfightPhase)this.parent;
            while (current != null) {
                if (current == obj) {
                    return true;
                }
                current = (BossfightPhase<T>)(BossfightPhase)current.parent;
            }
            return false;
        }
        return false;
    }
}
