/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.goal;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;

public class RemovableGoals {
    private final List<Pair<Integer, Goal>> goals;

    private RemovableGoals(List<Pair<Integer, Goal>> goals) {
        this.goals = goals;
    }

    public void putGoals(GoalSelector selector) {
        this.goals.forEach(RemovableGoals::lambda$putGoals$0 /* captured: selector */);
    }

    public void removeGoals(GoalSelector selector) {
        this.goals.forEach(RemovableGoals::lambda$removeGoals$1 /* captured: selector */);
    }
}
