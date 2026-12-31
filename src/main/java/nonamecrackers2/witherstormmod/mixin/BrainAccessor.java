package nonamecrackers2.witherstormmod.mixin;

import java.util.Set;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.schedule.Activity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Brain.class)
public interface BrainAccessor {
   @Accessor("coreActivities")
   Set<Activity> witherstormmod$getCoreActivities();
}
