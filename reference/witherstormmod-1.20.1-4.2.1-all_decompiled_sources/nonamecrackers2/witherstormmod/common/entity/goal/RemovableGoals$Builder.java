/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.goal;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import nonamecrackers2.witherstormmod.common.entity.goal.RemovableGoals;

public class RemovableGoals$Builder {
    private final List<Pair<Integer, Goal>> goals = (List<Pair<Integer, Goal>>)(List)Lists.newArrayList();

    private RemovableGoals$Builder() {
    }

    public static RemovableGoals.Builder builder() {
        return new RemovableGoals.Builder();
    }

    public RemovableGoals.Builder put(int priority, Goal goal) {
        this.goals.add(Pair.of(Integer.valueOf(priority), goal));
        return this;
    }

    public RemovableGoals build(GoalSelector selector) {
        if (this.goals.size() > 0) {
            RemovableGoals goals = new RemovableGoals(this.goals);
            goals.putGoals(selector);
            return goals;
        }
        throw new IllegalStateException("No goals present");
    }
}
