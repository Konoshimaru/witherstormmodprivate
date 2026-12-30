package nonamecrackers2.witherstormmod.api.common.entity;

/** Head and animation values the storm models read. */
public interface WitherStormBase {
   net.minecraft.world.phys.Vec3 getHeadPos(int head);

   boolean tractorBeamActive(int head);

   float getMouthAnimation(int head, float partialTick);

   float getBrokenJawAnimation(int head, float partialTick);

   float getTentacleAnimation(float partialTick);

   float getHeadYRot(int head);

   float getHeadYRotO(int head);

   float getHeadXRot(int head);

   float getHeadXRotO(int head);

   float getXBodyRot();

   float getXBodyRotO();

   boolean areOtherHeadsDisabled();

   boolean isHeadInjured(int head);

   float getHeadShakeAnim(int head, float partialTick);

   boolean isDeadOrPlayingDead();

   /** Distance to the first block obstructing a head's beam, or -1 when unobstructed. */
   default double getTractorBeamCutoffDistance(int head) {
      return -1.0D;
   }
}
