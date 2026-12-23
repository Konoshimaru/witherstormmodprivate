package nonamecrackers2.witherstormmod.common.blockentity;
import net.minecraft.core.BlockPos;import net.minecraft.core.registries.Registries;import net.minecraft.resources.ResourceLocation;import net.minecraft.tags.TagKey;import net.minecraft.world.effect.MobEffectInstance;import net.minecraft.world.entity.player.Player;import net.minecraft.world.level.Level;import net.minecraft.world.level.block.Block;import net.minecraft.world.level.block.entity.BlockEntity;import net.minecraft.world.level.block.state.BlockState;import net.minecraft.world.phys.AABB;import nonamecrackers2.witherstormmod.WitherStormMod;import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;
public class WitheredSupportBeaconBlockEntity extends BlockEntity{
 private static final TagKey<Block> AQUA=tag("aqua_support_base"),GRAY=tag("gray_support_base"),GREEN=tag("green_support_base"),RED=tag("red_support_base");
 private static TagKey<Block> tag(String n){return TagKey.create(Registries.BLOCK,new ResourceLocation(WitherStormMod.MODID,n));}
 private static final TagKey<Block>[] COLORS=new TagKey[]{AQUA,GRAY,GREEN,RED};
 private int color=-1,ticks;private BlockPos connectedBeacon;
 public WitheredSupportBeaconBlockEntity(BlockPos p,BlockState s){super(WitherStormModBlockEntityTypes.WITHERED_SUPPORT_BEACON.get(),p,s);}
 public static void serverTick(Level l,BlockPos p,BlockState s,WitheredSupportBeaconBlockEntity e){
  if(l.isClientSide||++e.ticks%20!=0)return;int next=e.findColor();BlockPos main=e.findNearbyBeacon();
  if(next!=e.color||!java.util.Objects.equals(main,e.connectedBeacon)){e.color=next;e.connectedBeacon=main;e.setChanged();l.sendBlockUpdated(p,s,s,3);}
  if(next<0||main==null)return;BlockEntity raw=l.getBlockEntity(main);
  if(!(raw instanceof WitheredBeaconBlockEntity beacon)||!beacon.isActive()||beacon.getSelectedEffect()==null)return;
  double cx=main.getX()+.5D,cz=main.getZ()+.5D,axis=Math.atan2(p.getZ()+.5D-cz,p.getX()+.5D-cx);
  AABB box=new AABB(main).inflate(128.0D,l.getMaxBuildHeight(),128.0D);
  for(Player player:l.getEntitiesOfClass(Player.class,box)){double dx=player.getX()-cx,dz=player.getZ()-cz;if(dx*dx+dz*dz>16384.0D)continue;double a=Math.atan2(dz,dx),d=Math.atan2(Math.sin(a-axis),Math.cos(a-axis));if(Math.abs(d)<=Math.PI/4.0D)player.addEffect(new MobEffectInstance(beacon.getSelectedEffect(),205,Math.max(0,beacon.getBeaconLevel()-1),true,true));}
 }
 private int findColor(){if(level==null)return -1;for(int i=0;i<COLORS.length;i++){boolean ok=true;for(int x=-1;x<=1&&ok;x++)for(int z=-1;z<=1;z++)if(!level.getBlockState(worldPosition.offset(x,-1,z)).is(COLORS[i])){ok=false;break;}if(ok)return i;}return -1;}
 private BlockPos findNearbyBeacon(){if(level==null)return null;BlockPos best=null;double bd=25.0001D;for(int x=-5;x<=5;x++)for(int y=-5;y<=5;y++)for(int z=-5;z<=5;z++){BlockPos q=worldPosition.offset(x,y,z);BlockEntity b=level.getBlockEntity(q);if(b instanceof WitheredBeaconBlockEntity main&&main.isActive()){double d=q.distSqr(worldPosition);if(d<=25.0D&&d<bd){best=q.immutable();bd=d;}}}return best;}
 public boolean isActive(){return color>=0&&connectedBeacon!=null;}public int getColor(){return color;}public BlockPos getConnectedBeacon(){return connectedBeacon;}
 @Override protected void saveAdditional(net.minecraft.nbt.CompoundTag t){super.saveAdditional(t);t.putInt("SupportColor",color);if(connectedBeacon!=null)t.putLong("ConnectedBeacon",connectedBeacon.asLong());}
 @Override public void load(net.minecraft.nbt.CompoundTag t){super.load(t);color=t.getInt("SupportColor");connectedBeacon=t.contains("ConnectedBeacon")?BlockPos.of(t.getLong("ConnectedBeacon")):null;}
}