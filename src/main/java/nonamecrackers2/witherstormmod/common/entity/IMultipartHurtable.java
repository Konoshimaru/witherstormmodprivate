package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.neoforge.entity.PartEntity;
import nonamecrackers2.witherstormmod.common.entity.part.TentaclePartEntity;

/** Damage routing contract for multipart living entities. */
public interface IMultipartHurtable {
   boolean hurt(TentaclePartEntity part, DamageSource source, float amount);
}
