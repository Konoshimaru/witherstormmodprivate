package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.util.BlockIgnoreIrreplacableProcessor;

/** Owns the original four-state fake-death lifecycle. */
public final class PlayDeadManager {
   private static final ResourceLocation PODIUM_TEMPLATE=ResourceLocation.fromNamespaceAndPath("witherstormmod","command_block_podium");
   private final WitherStormEntity entity;
   private int ticksSinceInit,ticksSinceInitO,totalTickCount,revivalTicks,timeSinceCommandBlockMissing;
   private boolean recentlyRevived;
   @Nullable private BlockPos podiumPos;
   private boolean podiumPlaced;
   @Nullable private UUID commandBlockId;

   public PlayDeadManager(WitherStormEntity entity){this.entity=entity;}
   public WitherStormEntity.PlayDead getState(){return entity.getPlayDeadState();}
   public int getTicks(){return entity.getPlayDeadTicksData();}
   public int getTicksSinceRevival(){return revivalTicks;}
   public boolean hasRecentlyBeenRevived(){return recentlyRevived;}
   @Nullable public UUID getCommandBlockId(){return commandBlockId;}

   @Nullable public CommandBlockEntity getCommandBlock(){
      if(commandBlockId==null||!(entity.level() instanceof ServerLevel server))return null;
      return server.getEntity(commandBlockId) instanceof CommandBlockEntity block?block:null;
   }
   public boolean disablesAi(){
      WitherStormEntity.PlayDead state=getState();
      return state==WitherStormEntity.PlayDead.FALLING||state==WitherStormEntity.PlayDead.PLAYING_DEAD;
   }
   public void setState(WitherStormEntity.PlayDead next){
      WitherStormEntity.PlayDead previous=getState();
      if(previous==next||!(entity.level() instanceof ServerLevel))return;
      if(previous==WitherStormEntity.PlayDead.PLAYING_DEAD&&next!=WitherStormEntity.PlayDead.REVIVING)removePodium();
      entity.setPlayDeadStateData(next);
      ticksSinceInit=0;
      ticksSinceInitO=0;
      entity.setPlayDeadTicksData(0);
      if(next==WitherStormEntity.PlayDead.FALLING||next==WitherStormEntity.PlayDead.PLAYING_DEAD){revivalTicks=0;recentlyRevived=false;}
      else if(next==WitherStormEntity.PlayDead.REVIVING)recentlyRevived=true;
      if(next==WitherStormEntity.PlayDead.PLAYING_DEAD)timeSinceCommandBlockMissing=0;
      entity.onPlayDeadStateChanged(previous,next);
   }
   public void setStateRaw(WitherStormEntity.PlayDead state,int ticks){
      boolean stateChanged=getState()!=state;
      entity.setPlayDeadStateData(state);
      ticksSinceInit=Math.max(0,ticks);
      ticksSinceInitO=ticksSinceInit;
      entity.setPlayDeadTicksData(ticksSinceInit);
      if(stateChanged)entity.refreshDimensions();
   }
   public void applySnapshot(WitherStormEntity.PlayDead state,int ticks,int revival,boolean recently){
      entity.setPlayDeadStateData(state);
      ticksSinceInit=Math.max(0,ticks);
      ticksSinceInitO=ticksSinceInit;
      entity.setPlayDeadTicksData(ticksSinceInit);
      revivalTicks=Math.max(0,revival);
      recentlyRevived=recently;
      entity.refreshDimensions();
   }
   public void explode(){
      if(entity.getPhase()>3&&!entity.isDeadOrPlayingDead()&&!entity.isSegmentEntity())setState(WitherStormEntity.PlayDead.FALLING);
   }
   public void revive(){if(getState()==WitherStormEntity.PlayDead.PLAYING_DEAD)setState(WitherStormEntity.PlayDead.REVIVING);}

   /** Runs during invulnerability and while ordinary Storm AI is suppressed. */
   public boolean tick(){
      if(!(entity.level() instanceof ServerLevel server)||!entity.isAlive())return false;
      ticksSinceInitO=ticksSinceInit;
      ++ticksSinceInit;
      entity.setPlayDeadTicksData(ticksSinceInit);
      ++totalTickCount;
      if(!disablesAi()){
         ++revivalTicks;
         if(revivalTicks>WitherStormModConfig.REVIVAL_PLAYER_PROTECTION.get()*1200)recentlyRevived=false;
      }
      WitherStormEntity.PlayDead state=getState();
      if(!entity.isSegmentEntity()){
         if(disablesAi()&&ticksSinceInit%5==0)entity.tickPlayDeadDebrisClusters(true);
         else if(!disablesAi()&&ticksSinceInit%10==0)entity.tickPlayDeadDebrisClusters(false);
      }
      if(state==WitherStormEntity.PlayDead.NORMAL)return false;
      if(disablesAi()){
         // Match the original shouldDoCustomMovement() cutoffs. The root keeps custom
         // movement through tick 300; severed segments stop it after tick 200.
         int customMovementCutoff=entity.isSegmentEntity()?200:300;
         boolean freeFalling=state==WitherStormEntity.PlayDead.FALLING&&ticksSinceInit>customMovementCutoff;
         if(!freeFalling){
            Vec3 motion=entity.getDeltaMovement();
            entity.setDeltaMovement(motion.x,motion.y*0.6D,motion.z);
         }
      }
      if(state==WitherStormEntity.PlayDead.FALLING){
         if(ticksSinceInit%8==0&&!entity.isSegmentEntity())for(int i=0;i<3;i++)entity.dropPlayDeadDebris(server);
         if(ticksSinceInit==201&&!entity.isSegmentEntity())entity.splitIntoSegmentsForPlayDead();
         if(!entity.onGround()){
            double spread=entity.getBoundingBox().getYsize();
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION,
               entity.getX()+(entity.getRandom().nextFloat()-0.5F)*spread,
               entity.getEyeY()+(entity.getRandom().nextFloat()-0.5F)*spread,
               entity.getZ()+(entity.getRandom().nextFloat()-0.5F)*spread,1,0.0D,0.0D,0.0D,0.0D);
         }else setState(WitherStormEntity.PlayDead.PLAYING_DEAD);
      }else if(state==WitherStormEntity.PlayDead.PLAYING_DEAD){
         if(!entity.isSegmentEntity()&&entity.isOnBack()&&entity.isAlive()){
            placePodium();
            BlockPos pos=podiumPos;
            if(pos!=null)entity.spawnConsumedPetsAt(new Vec3(pos.getX()+0.5D,pos.getY()+12.0D,pos.getZ()+0.5D));
            CommandBlockEntity block=getCommandBlock();
            if(commandBlockId!=null&&(block==null||!block.isAlive()||block.distanceTo(entity)>64.0F)){
               if(++timeSinceCommandBlockMissing>200)setState(WitherStormEntity.PlayDead.REVIVING);
            }else if(block!=null)timeSinceCommandBlockMissing=0;
         }
      }else if(state==WitherStormEntity.PlayDead.REVIVING&&ticksSinceInit>20){
         if(podiumPos!=null)server.explode(entity,podiumPos.getX(),podiumPos.getY(),podiumPos.getZ(),16.0F,Level.ExplosionInteraction.NONE);
         entity.playStormSound(WitherStormModSoundEvents.TREMBLE.get(),10.0F,1.0F);
         net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(server,null,
            entity.getX(),entity.getY(),entity.getZ(),200.0D,
            new nonamecrackers2.witherstormmod.common.network.ShakeScreenPayload(60.0F,4.0F));
         setState(WitherStormEntity.PlayDead.NORMAL);
         removePodium();
      }
      return disablesAi();
   }

   private boolean isPodiumAreaLoaded(ServerLevel server,BlockPos pos){
      ChunkPos center=new ChunkPos(pos);
      for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){
         ChunkAccess chunk=server.getChunkSource().getChunk(center.x+x,center.z+z,ChunkStatus.FULL,false);
         if(!(chunk instanceof LevelChunk levelChunk)||!levelChunk.getFullStatus().isOrAfter(FullChunkStatus.BLOCK_TICKING))return false;
      }
      return true;
   }
   private StructurePlaceSettings podiumSettings(BlockPos pos,boolean remove){
      StructurePlaceSettings settings=new StructurePlaceSettings()
         .setRotation(Rotation.getRandom(RandomSource.create(pos.asLong())))
         .setMirror(Mirror.NONE).setRotationPivot(BlockPos.ZERO);
      settings.addProcessor(remove?BlockIgnoreIrreplacableProcessor.AIR_REMOVE:BlockIgnoreIrreplacableProcessor.AIR);
      return settings;
   }
   private BlockPos templateOrigin(StructureTemplate template,StructurePlaceSettings settings,BlockPos center){
      BlockPos templateCenter=template.getBoundingBox(settings,center).getCenter();
      return center.offset(center.getX()-templateCenter.getX(),center.getY()-templateCenter.getY(),center.getZ()-templateCenter.getZ());
   }
   /** Equivalent to the original configured CommandBlockPodiumFeature. */
   public void placePodium(){
      if(!(entity.level() instanceof ServerLevel server)||entity.isSegmentEntity())return;
      if(podiumPos==null||!podiumPlaced){
         float yaw=(entity.getStormBodyYaw()-90.0F)*Mth.DEG_TO_RAD;
         // Match the original Java float-to-int conversion (truncate toward zero).
         BlockPos pos=entity.blockPosition().offset((int)(Mth.sin(yaw)*5.0F),-4,(int)(Mth.cos(yaw)*5.0F));
         if(!isPodiumAreaLoaded(server,pos))return;
         StructureTemplate template=server.getStructureManager().get(PODIUM_TEMPLATE).orElse(null);
         if(template==null)return;
         StructurePlaceSettings settings=podiumSettings(pos,false);
         BlockPos origin=templateOrigin(template,settings,pos);
         if(!template.placeInWorld(server,origin,origin,settings,entity.getRandom(),2))return;
         podiumPos=pos;
         podiumPlaced=true;
      }
      if(commandBlockId==null){
         CommandBlockEntity block=WitherStormModEntityTypes.COMMAND_BLOCK.get().create(server);
         if(block==null)return;
         block.setOwner(entity.getUUID());
         block.moveTo(podiumPos.getX()+0.5D,podiumPos.getY()+11.0D,podiumPos.getZ()+0.5D,0.0F,0.0F);
         if(server.addFreshEntity(block))commandBlockId=block.getUUID();
      }
   }
   /** Equivalent to the original RemovableTemplateFeature's AIR_REMOVE pass. */
   public void removePodium(){
      if(!(entity.level() instanceof ServerLevel server)||podiumPos==null||!podiumPlaced)return;
      if(!isPodiumAreaLoaded(server,podiumPos))return;
      StructureTemplate template=server.getStructureManager().get(PODIUM_TEMPLATE).orElse(null);
      if(template==null)return;
      StructurePlaceSettings settings=podiumSettings(podiumPos,true);
      BlockPos origin=templateOrigin(template,settings,podiumPos);
      if(!template.placeInWorld(server,origin,origin,settings,entity.getRandom(),2))return;
      podiumPos=null;
      podiumPlaced=false;
      if(commandBlockId!=null){Entity block=server.getEntity(commandBlockId);if(block!=null)block.discard();commandBlockId=null;}
      timeSinceCommandBlockMissing=0;
   }
   public void save(net.minecraft.nbt.CompoundTag tag){
      tag.putInt("PlayDeadState",entity.getPlayDeadState().ordinal());
      tag.putInt("PlayDeadStateTicks",ticksSinceInit);
      tag.putInt("PlayDeadTicks",ticksSinceInit);
      tag.putBoolean("RecentlyRevived",recentlyRevived);
      tag.putInt("RevivalTicks",revivalTicks);
      if(podiumPos!=null)tag.putLong("PodiumPos",podiumPos.asLong());
      tag.putBoolean("PodiumPlaced",podiumPlaced);
      if(commandBlockId!=null)tag.putUUID("CommandBlock",commandBlockId);
      tag.putInt("CommandBlockMissingTicks",timeSinceCommandBlockMissing);
      tag.putInt("PlayDeadTotalTicks",totalTickCount);
   }
   public void markRecentlyRevived(){recentlyRevived=true;revivalTicks=0;}
   public void load(net.minecraft.nbt.CompoundTag tag){
      int raw=tag.getInt("PlayDeadState");
      if(raw<0||raw>=WitherStormEntity.PlayDead.values().length)raw=0;
      entity.setPlayDeadStateData(WitherStormEntity.PlayDead.values()[raw]);
      ticksSinceInit=Math.max(0,tag.contains("PlayDeadStateTicks")?tag.getInt("PlayDeadStateTicks"):tag.getInt("PlayDeadTicks"));
      ticksSinceInitO=ticksSinceInit;
      entity.setPlayDeadTicksData(ticksSinceInit);
      recentlyRevived=tag.getBoolean("RecentlyRevived");
      revivalTicks=Math.max(0,tag.getInt("RevivalTicks"));
      podiumPos=tag.contains("PodiumPos")?BlockPos.of(tag.getLong("PodiumPos")):null;
      podiumPlaced=tag.contains("PodiumPlaced")?tag.getBoolean("PodiumPlaced"):podiumPos!=null;
      commandBlockId=tag.hasUUID("CommandBlock")?tag.getUUID("CommandBlock"):null;
      timeSinceCommandBlockMissing=Math.max(0,tag.getInt("CommandBlockMissingTicks"));
      totalTickCount=Math.max(0,tag.getInt("PlayDeadTotalTicks"));
   }
}
