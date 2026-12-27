package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import net.minecraft.world.entity.ai.control.BodyRotationControl;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/** Original independent body-roll controller, adapted to the synced 1.21.1 body-pitch field. */
public final class WitherStormBodyController extends BodyRotationControl {
   private final WitherStormEntity storm;
   public WitherStormBodyController(WitherStormEntity storm){super(storm);this.storm=storm;}
   @Override public void clientTick(){
      if(storm.getPhase()>3)storm.setYBodyRot(storm.getYRot());else super.clientTick();
      if(!storm.canFallOnBack())return;
      float pitch=storm.getXBodyRot();
      if(storm.getPlayDeadState()==WitherStormEntity.PlayDead.PLAYING_DEAD){
         if(pitch<90.0F){
            float next=pitch+pitch*0.04F+0.05F;
            boolean reached=next>=90.0F;
            storm.setXBodyRot(reached?90.0F:next);
            if(reached&&!storm.level().isClientSide)storm.onFallOnBack();
         }
      }else if(!storm.isDeadOrPlayingDead())storm.setXBodyRot(Math.max(0.0F,pitch-pitch*0.015F-0.02F));
   }
}
