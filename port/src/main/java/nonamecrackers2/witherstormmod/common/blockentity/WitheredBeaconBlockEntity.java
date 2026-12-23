package nonamecrackers2.witherstormmod.common.blockentity;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredBeaconMenu;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.LockCode;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModRecipeTypes;
import nonamecrackers2.witherstormmod.common.recipe.BeaconItemRecipe;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
public class WitheredBeaconBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
 public static final int INVENTORY_SIZE=16;
 public static final int EFFECT_RADIUS=128;
 private static final TagKey<Block> BEACON_BASE=TagKey.create(Registries.BLOCK,new ResourceLocation(WitherStormMod.MODID,"withered_beacon_base"));
 private static final MobEffect[] VALID_EFFECTS={MobEffects.DAMAGE_BOOST,MobEffects.DAMAGE_RESISTANCE,MobEffects.DIG_SPEED,MobEffects.JUMP,MobEffects.MOVEMENT_SPEED,MobEffects.NIGHT_VISION,MobEffects.REGENERATION,MobEffects.SATURATION};
 private final NonNullList<ItemStack> items=NonNullList.withSize(INVENTORY_SIZE,ItemStack.EMPTY);
 private int beaconLevel;
 private int ticks;
 private int activationTime;
 private int beamHeight;
 private float activateAnim;
 private float activateAnimO;
 private boolean active;
 private boolean showWorkingArea;
 private int effectCooldown;
 private MobEffect selectedEffect;
 private Component customName;
 private LockCode lockKey=LockCode.NO_LOCK;
 private final Map<Integer,BlockPos> connectedSupportBeacons=new HashMap<>();
 private final ContainerData menuData=new ContainerData(){
  @Override public int get(int index){return index==0?beaconLevel:index==1?(selectedEffect==null?-1:BuiltInRegistries.MOB_EFFECT.getId(selectedEffect)):index==2?(showWorkingArea?1:0):index==3?effectCooldown:0;}
  @Override public void set(int index,int value){if(index==0)beaconLevel=Math.max(0,Math.min(4,value));else if(index==1){if(value<0)selectedEffect=null;else{MobEffect effect=BuiltInRegistries.MOB_EFFECT.byId(value);if(effect!=null&&Arrays.asList(VALID_EFFECTS).contains(effect))selectedEffect=effect;}}else if(index==2)showWorkingArea=value!=0;else if(index==3)effectCooldown=Math.max(0,value);}
  @Override public int getCount(){return 4;}
 };
 public WitheredBeaconBlockEntity(BlockPos pos,BlockState state){super(WitherStormModBlockEntityTypes.SUPER_BEACON.get(),pos,state);}
 public static void serverTick(Level level,BlockPos pos,BlockState state,WitheredBeaconBlockEntity beacon){
  beacon.ticks++;
  if(!level.isClientSide&&beacon.effectCooldown>0)beacon.effectCooldown--;
  beacon.activationTime++;
  if(beacon.activationTime>0&&beacon.beamHeight<1024)
   beacon.beamHeight+=beacon.activationTime/2;
  beacon.activateAnimO=beacon.activateAnim;
  if(beacon.active)beacon.activateAnim+=(1.0F-beacon.activateAnim)/8.0F;
  else beacon.activateAnim+=(0.0F-beacon.activateAnim)/8.0F;
  if(level.isClientSide)return;
  int next=beacon.calculateBeaconLevel();
  if(next!=beacon.beaconLevel){
   int previous=beacon.beaconLevel;
   beacon.beaconLevel=next;
   if(next>0){
    beacon.active=true;
    if(previous==0){beacon.activationTime=0;beacon.beamHeight=0;}
   }else beacon.active=false;
   beacon.setChanged();
   level.sendBlockUpdated(pos,state,state,3);
  }
  if(beacon.findNearbySupportBeacons())beacon.setChanged();
  beacon.tryCraftMaterialRecipe(level,pos);
  if(beacon.active&&beacon.selectedEffect!=null){
   AABB area=new AABB(pos).inflate(EFFECT_RADIUS).expandTowards(0.0D,level.getMaxBuildHeight(),0.0D);
   for(Player player:level.getEntitiesOfClass(Player.class,area))
    player.addEffect(new MobEffectInstance(beacon.selectedEffect,205,beacon.beaconLevel-1,true,true));
  }
 }
 private void tryCraftMaterialRecipe(Level level,BlockPos pos){
  for(BeaconItemRecipe recipe:level.getRecipeManager().getAllRecipesFor(WitherStormModRecipeTypes.BEACON_ITEM.get())){
   if(!recipe.matches(this,level)||!recipe.canCraft(this))continue;
   ItemStack output=recipe.assemble(this,level.registryAccess());
   if(output.isEmpty())continue;
   clearContent();
   ItemEntity item=new ItemEntity(level,pos.getX()+0.5D,pos.getY()+2.0D,pos.getZ()+0.5D,output);
   item.setDefaultPickUpDelay();
   level.addFreshEntity(item);
   level.playSound(null,pos,SoundEvents.BEACON_POWER_SELECT,SoundSource.BLOCKS,1.0F,0.8F+level.random.nextFloat()*0.2F);
   if(level instanceof net.minecraft.server.level.ServerLevel server){
    server.sendParticles(ParticleTypes.END_ROD,pos.getX()+0.5D,pos.getY()+2.0D,pos.getZ()+0.5D,24,0.35D,0.45D,0.35D,0.025D);
    server.sendParticles(ParticleTypes.ENCHANT,pos.getX()+0.5D,pos.getY()+1.5D,pos.getZ()+0.5D,18,0.6D,0.4D,0.6D,0.1D);
   }
   setChanged();
   return;
  }
 }
 private boolean findNearbySupportBeacons(){
  if(level==null)return false;
  Map<Integer,BlockPos> found=new HashMap<>();
  for(int x=-5;x<=5;x++)for(int y=-5;y<=5;y++)for(int z=-5;z<=5;z++){
   BlockPos candidate=worldPosition.offset(x,y,z);
   if(candidate.distSqr(worldPosition)>25.0D)continue;
   BlockEntity entity=level.getBlockEntity(candidate);
   if(entity instanceof WitheredSupportBeaconBlockEntity support){
    int supportColor=support.getColor();
    if(supportColor>=0)found.putIfAbsent(supportColor,candidate.immutable());
   }
  }
  if(connectedSupportBeacons.equals(found))return false;
  connectedSupportBeacons.clear();
  connectedSupportBeacons.putAll(found);
  return true;
 }
 public boolean isConnected(BlockPos supportPos){return connectedSupportBeacons.containsValue(supportPos);}
 public Map<Integer,BlockPos> getConnectedSupportBeacons(){return Map.copyOf(connectedSupportBeacons);}
 private int calculateBeaconLevel(){
  if(level==null)return 0;
  int result=0;
  for(int layer=1;layer<=4;layer++){
   if(worldPosition.getY()-layer<level.getMinBuildHeight())break;
   boolean complete=true;
   for(int x=-layer;x<=layer&&complete;x++)for(int z=-layer;z<=layer;z++){
    BlockState below=level.getBlockState(worldPosition.offset(x,-layer,z));
    if(!(layer==1?below.is(BEACON_BASE):below.is(BlockTags.BEACON_BASE_BLOCKS))){complete=false;break;}
   }
   if(!complete)break;
   result=layer;
  }
  return result;
 }
 @Override public Component getDisplayName(){return customName!=null?customName:Component.translatable("container.witherstormmod.withered_beacon");}
 public void setCustomName(Component name){customName=name;setChanged();}
 public boolean canPlayerUnlock(Player player){return BaseContainerBlockEntity.canUnlock(player,lockKey,getDisplayName());}
 public void setLockKey(LockCode key){lockKey=key==null?LockCode.NO_LOCK:key;setChanged();}
 @Override public AbstractContainerMenu createMenu(int id,Inventory inventory,Player player){return canPlayerUnlock(player)?new WitheredBeaconMenu(id,inventory,this,menuData):null;}
 public int getTicks(){return ticks;}
 public int getBeaconLevel(){return beaconLevel;}
 public boolean isActive(){return active;}
 public int getBeamHeight(){return beamHeight;}
 public float getActivateAnimation(float partialTick){return activateAnimO+(activateAnim-activateAnimO)*partialTick;}
 public MobEffect getSelectedEffect(){return selectedEffect;}
 public ContainerData getMenuData(){return menuData;}
 public boolean isMainActivated(){return beaconLevel>0;}
 public boolean showWorkingArea(){return showWorkingArea;}
 public void toggleWorkingArea(){showWorkingArea=!showWorkingArea;setChanged();}
 public void setSelectedEffect(MobEffect effect){
  if(effectCooldown>0||!Arrays.asList(VALID_EFFECTS).contains(effect))return;
  selectedEffect=effect;
  effectCooldown=200;
  setChanged();
 }
 public void clearSelectedEffect(){selectedEffect=null;setChanged();}
 public int getEffectCooldown(){return effectCooldown;}
 public static MobEffect[] getValidEffects(){return VALID_EFFECTS.clone();}
 public boolean addItem(ItemStack stack){
  if(stack.isEmpty())return false;
  for(int i=0;i<items.size();i++){
   if(items.get(i).isEmpty()){
    items.set(i,stack.copy());
    setChanged();
    updateComparatorOutput();
    return true;
   }
  }
  return false;
 }
 public ItemStack takeLastItem(){for(int i=items.size()-1;i>=0;i--)if(!items.get(i).isEmpty()){ItemStack out=ContainerHelper.removeItem(items,i,1);setChanged();updateComparatorOutput();return out;}return ItemStack.EMPTY;}
 private void updateComparatorOutput(){if(level!=null&&!level.isClientSide)level.updateNeighbourForOutputSignal(worldPosition,getBlockState().getBlock());}
 @Override public int getContainerSize(){return INVENTORY_SIZE;}
 @Override public int[] getSlotsForFace(Direction side){
  for(int i=0;i<items.size();i++)if(items.get(i).isEmpty())return new int[]{i};
  return new int[0];
 }
 @Override public boolean canPlaceItemThroughFace(int slot,ItemStack stack,Direction side){
  if(side==Direction.DOWN||slot<0||slot>=INVENTORY_SIZE||!items.get(slot).isEmpty())return false;
  for(int i=0;i<slot;i++)if(items.get(i).isEmpty())return false;
  return true;
 }
 @Override public boolean canTakeItemThroughFace(int slot,ItemStack stack,Direction side){return false;}
 @Override public boolean isEmpty(){return items.stream().allMatch(ItemStack::isEmpty);}
 @Override public ItemStack getItem(int slot){return items.get(slot);}
 @Override public ItemStack removeItem(int slot,int amount){ItemStack out=ContainerHelper.removeItem(items,slot,amount);if(!out.isEmpty()){setChanged();updateComparatorOutput();}return out;}
 @Override public ItemStack removeItemNoUpdate(int slot){ItemStack out=ContainerHelper.takeItem(items,slot);if(!out.isEmpty())updateComparatorOutput();return out;}
 @Override public void setItem(int slot,ItemStack stack){items.set(slot,stack);if(stack.getCount()>getMaxStackSize())stack.setCount(getMaxStackSize());setChanged();updateComparatorOutput();}
 @Override public void clearContent(){for(int i=0;i<items.size();i++)items.set(i,ItemStack.EMPTY);setChanged();updateComparatorOutput();}
 @Override public boolean stillValid(Player player){return !isRemoved()&&player.distanceToSqr(worldPosition.getX()+.5D,worldPosition.getY()+.5D,worldPosition.getZ()+.5D)<=64.0D;}
 @Override public void setChanged(){super.setChanged();if(level!=null&&!level.isClientSide)level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);}
 @Override public Packet<ClientGamePacketListener> getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
 @Override public CompoundTag getUpdateTag(){CompoundTag tag=new CompoundTag();saveAdditional(tag);return tag;}
 @Override protected void saveAdditional(CompoundTag tag){super.saveAdditional(tag);ContainerHelper.saveAllItems(tag,items);tag.putInt("BeaconLevel",beaconLevel);tag.putInt("BeaconTicks",ticks);tag.putInt("ActivationTime",activationTime);tag.putInt("BeamHeight",beamHeight);tag.putFloat("ActivationAnim",activateAnim);tag.putBoolean("IsActive",active);tag.putBoolean("ShowWorkingArea",showWorkingArea);tag.putInt("EffectCooldown",effectCooldown);if(customName!=null)tag.putString("CustomName",Component.Serializer.toJson(customName));lockKey.addToTag(tag);if(selectedEffect!=null){ResourceLocation id=BuiltInRegistries.MOB_EFFECT.getKey(selectedEffect);if(id!=null)tag.putString("SelectedEffect",id.toString());}ListTag links=new ListTag();for(Map.Entry<Integer,BlockPos> entry:connectedSupportBeacons.entrySet()){CompoundTag link=new CompoundTag();link.putInt("Color",entry.getKey());link.putLong("Pos",entry.getValue().asLong());links.add(link);}tag.put("ConnectedSupportBeacons",links);}
 @Override public void load(CompoundTag tag){super.load(tag);ContainerHelper.loadAllItems(tag,items);beaconLevel=Math.max(0,Math.min(4,tag.getInt("BeaconLevel")));ticks=Math.max(0,tag.getInt("BeaconTicks"));activationTime=Math.max(0,tag.getInt("ActivationTime"));beamHeight=Math.max(0,Math.min(1024,tag.getInt("BeamHeight")));activateAnim=tag.getFloat("ActivationAnim");activateAnimO=activateAnim;active=tag.contains("IsActive")?tag.getBoolean("IsActive"):beaconLevel>0;showWorkingArea=tag.getBoolean("ShowWorkingArea");effectCooldown=Math.max(0,tag.getInt("EffectCooldown"));selectedEffect=null;customName=tag.contains("CustomName")?Component.Serializer.fromJson(tag.getString("CustomName")):null;lockKey=LockCode.fromTag(tag);ResourceLocation id=ResourceLocation.tryParse(tag.getString("SelectedEffect"));if(id!=null){MobEffect effect=BuiltInRegistries.MOB_EFFECT.get(id);if(effect!=null&&Arrays.asList(VALID_EFFECTS).contains(effect))selectedEffect=effect;}connectedSupportBeacons.clear();ListTag links=tag.getList("ConnectedSupportBeacons",10);for(int i=0;i<links.size();i++){CompoundTag link=links.getCompound(i);int color=link.getInt("Color");if(color>=0&&color<4)connectedSupportBeacons.put(color,BlockPos.of(link.getLong("Pos")));}}
}
