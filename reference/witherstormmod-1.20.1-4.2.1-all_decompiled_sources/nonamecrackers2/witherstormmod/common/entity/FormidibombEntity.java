/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ProtectionEnchantment;
import net.minecraft.world.level.EntityBasedExplosionDamageCalculator;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModDamageTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.packet.FormidibombExplosionMessage;
import nonamecrackers2.witherstormmod.common.packet.ShakeScreenMessage;
import nonamecrackers2.witherstormmod.common.util.IFormidibomb;
import org.jetbrains.annotations.NotNull;

public class FormidibombEntity
extends PrimedTnt
implements IFormidibomb {
    private static final EntityDataAccessor<Optional<BlockState>> BLOCK_STATE = (EntityDataAccessor<Optional<BlockState>>)(EntityDataAccessor)SynchedEntityData.m_135353_(FormidibombEntity.class, EntityDataSerializers.f_268618_);
    private static final EntityDataAccessor<Integer> START_FUSE = (EntityDataAccessor<Integer>)(EntityDataAccessor)SynchedEntityData.m_135353_(FormidibombEntity.class, EntityDataSerializers.f_135028_);
    @Nullable
    private LivingEntity owner;
    private int airTime;

    public FormidibombEntity(EntityType<? extends FormidibombEntity> type, Level world) {
        super(type, world);
        this.initiateFuse(1200);
    }

    public FormidibombEntity(Level world, double x, double y, double z, @Nullable LivingEntity owner, @Nullable IFormidibomb previous, @Nullable BlockState state) {
        this((EntityType<? extends FormidibombEntity>)(EntityType)(EntityType)WitherStormModEntityTypes.FORMIDIBOMB.get(), world);
        this.m_6034_(x, y, z);
        double d0 = world.f_46441_.m_188500_() * 6.2831854820251465;
        this.m_20334_(-Math.sin(d0) * 0.02, 0.2, -Math.cos(d0) * 0.02);
        this.initiateFuse(1200);
        this.f_19854_ = x;
        this.f_19855_ = y;
        this.f_19856_ = z;
        this.owner = owner;
        if (previous != null && previous.getStartFuse() > 0) {
            this.copyFrom(previous);
        }
        this.setBlockState(state);
    }

    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(BLOCK_STATE, Optional.empty());
        this.f_19804_.m_135372_(START_FUSE, Integer.valueOf(0));
    }

    protected void m_7378_(@NotNull CompoundTag compound) {
        super.m_7378_(compound);
        if (compound.m_128441_("StartFuse")) {
            this.setStartFuse(compound.m_128451_("StartFuse"));
        }
        if (compound.m_128441_("State")) {
            this.setBlockState((BlockState)NbtUtils.m_247651_(this.m_9236_().m_246945_(Registries.f_256747_), compound.m_128469_("State")));
        }
    }

    protected void m_7380_(@NotNull CompoundTag compound) {
        super.m_7380_(compound);
        compound.m_128405_("StartFuse", this.getStartFuse());
        compound.m_128365_("State", NbtUtils.m_129202_(this.getBlockState()));
    }

    public void m_8119_() {
        super.m_8119_();
        int startFuse = this.getStartFuse();
        int currentFuse = this.m_32100_();
        float fuseProgress = 1f - (float)currentFuse / (float)startFuse;
        float initalRadius = 3f;
        float initalSpeed = 0.1f;
        float radius;
        float speed;
        if (fuseProgress < 0.5f) {
            speed = initalSpeed * (1f - 2f * fuseProgress);
            radius = initalRadius * (1f - fuseProgress);
        } else {
            speed = initalSpeed * (8f * (fuseProgress - 0.5f));
            radius = 1.5f;
        }
        for (int i = 0; i < 6; i++) {
            double x = ((double)this.f_19796_.m_188501_() * 2.0 - 1.0) * (double)radius;
            double y = ((double)this.f_19796_.m_188501_() * 2.0 - 1.0) * (double)radius;
            double z = ((double)this.f_19796_.m_188501_() * 2.0 - 1.0) * (double)radius;
            Vec3 start = this.m_20182_().m_82520_(x, y, z);
            Vec3 delta = new Vec3(x, y, z).m_82490_((double)speed);
            if (fuseProgress > 0.5f) {
                delta = delta.m_82548_();
            }
            this.m_9236_().m_7106_((ParticleOptions)WitherStormModParticleTypes.COMMAND_BLOCK.get(), start.f_82479_, start.f_82480_ + 0.5, start.f_82481_, -delta.f_82479_, -delta.f_82480_, -delta.f_82481_);
        }
        if (this.m_20096_()) {
            this.airTime = 0;
        } else {
            this.airTime = this.airTime + 1;
        }
    }

    public int getFuseLife() {
        return this.m_32100_();
    }

    public void setLifeFuse(int fuse) {
        this.m_32085_(fuse);
    }

    public void initiateFuse(int fuse) {
        this.setLifeFuse(fuse);
        this.setStartFuse(fuse);
    }

    public int getStartFuse() {
        return ((Integer)this.f_19804_.m_135370_(START_FUSE)).intValue();
    }

    public void setStartFuse(int fuse) {
        this.f_19804_.m_135381_(START_FUSE, Integer.valueOf(fuse));
    }

    public LivingEntity getFormidibombOwner() {
        return this.owner;
    }

    public void setFormidibombOwner(LivingEntity entity) {
        this.owner = entity;
    }

    public BlockState getBlockState() {
        return (BlockState)((Optional)this.f_19804_.m_135370_(BLOCK_STATE)).orElse(((Block)WitherStormModBlocks.FORMIDIBOMB.get()).m_49966_());
    }

    public void setBlockState(@Nullable BlockState state) {
        this.f_19804_.m_135381_(BLOCK_STATE, Optional.ofNullable(state));
    }

    public ItemStack getPickedResult(HitResult target) {
        ItemStack stack = new ItemStack((ItemLike)WitherStormModItems.FORMIDIBOMB.get());
        CompoundTag compound = stack.m_41784_();
        compound.m_128405_("Fuse", this.m_32100_());
        compound.m_128405_("StartFuse", this.getStartFuse());
        return stack;
    }

    protected void m_32103_() {
        FormidibombEntity.explode((Level)this.m_9236_(), (Entity)this.m_19749_(), 48 + this.m_9236_().f_46441_.m_188503_(9), 3, this.m_20185_(), this.m_20186_(), this.m_20189_());
        WitherStormModPacketHandlers.MAIN.send((PacketDistributor.PacketTarget)PacketDistributor.NEAR.with(PacketDistributor.TargetPoint.p(this.m_20185_(), this.m_20186_(), this.m_20189_(), 100.0, this.m_9236_().m_46472_())), new ShakeScreenMessage(480f, 24f));
    }

    public Vec3 getPosition() {
        return this.m_20182_();
    }

    public boolean isStillAlive() {
        return this.m_6084_();
    }

    public int getAirTime() {
        return this.airTime;
    }

    @NotNull
    public @NotNull Packet<ClientGamePacketListener> m_5654_() {
        return (Packet<ClientGamePacketListener>)(Packet)NetworkHooks.getEntitySpawningPacket(this);
    }

    public static void explode(Level world, @Nullable Entity entity, int radius, int squish, double x, double y, double z) {
        world.m_46473_().m_6180_("formidibomb_explosion");
        ExplosionDamageCalculator explosionContext = entity == null ? new ExplosionDamageCalculator() : new EntityBasedExplosionDamageCalculator(entity);
        Explosion explosion = new Explosion(world, entity, FormidibombEntity.formidibomb(world.m_9598_(), entity), explosionContext, x, y, z, (float)radius, true, Explosion.BlockInteraction.DESTROY);
        if (world.f_46443_) {
            int poofCount = Math.max(4500, world.f_46441_.m_188503_(5001));
            for (int i = 0; i < poofCount; i++) {
                double speedX = world.f_46441_.m_188583_() * 0.5;
                double speedY = world.f_46441_.m_188583_() * 0.5;
                double speedZ = world.f_46441_.m_188583_() * 0.5;
                double deltaX = world.f_46441_.m_188583_() * 4.0;
                double deltaY = world.f_46441_.m_188583_() * 4.0;
                double deltaZ = world.f_46441_.m_188583_() * 4.0;
                world.m_7106_(ParticleTypes.f_123759_, x + deltaX, y + deltaY, z + deltaZ, speedX, speedY, speedZ);
            }
            int explosionCount = Math.max(50, world.f_46441_.m_188503_(76));
            for (int i = 0; i < explosionCount; i++) {
                double deltaX = world.f_46441_.m_188583_() * 12.0;
                double deltaY = world.f_46441_.m_188583_() * 12.0;
                double deltaZ = world.f_46441_.m_188583_() * 12.0;
                world.m_7106_(ParticleTypes.f_123812_, x + deltaX, y + deltaY, z + deltaZ, 0.0, 0.0, 0.0);
            }
        }
        if (world.f_46443_) {
            SoundEvent event = (SoundEvent)WitherStormModSoundEvents.FORMIDIBOMB_EXPLOSION.get();
            if (!((Boolean)WitherStormModConfig.CLIENT.earRingingEffects.get()).booleanValue()) {
                event = (SoundEvent)WitherStormModSoundEvents.FORMIDIBOMB_EXPLOSION_QUIET.get();
            }
            world.m_7785_(x, y, z, event, SoundSource.BLOCKS, 16f, 1f, false);
        }
        world.m_6263_(null, x, y, z, (SoundEvent)WitherStormModSoundEvents.TREMBLE.get(), SoundSource.BLOCKS, 32f, 1f);
        if (!world.f_46443_) {
            FormidibombExplosionMessage message = new FormidibombExplosionMessage(entity, x, y, z, radius, squish);
            Objects.requireNonNull(world);
            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.DIMENSION.with(world::m_46472_), message);
            float diameter = (float)radius * 2f;
            int minX = Mth.m_14107_(x - (double)diameter - 1.0);
            int maxX = Mth.m_14107_(x + (double)diameter + 1.0);
            int minY = Mth.m_14107_(y - (double)diameter - 1.0);
            int maxY = Mth.m_14107_(y + (double)diameter + 1.0);
            int minZ = Mth.m_14107_(z - (double)diameter - 1.0);
            int maxZ = Mth.m_14107_(z + (double)diameter + 1.0);
            AABB explosionArea = new AABB((double)minX, (double)minY, (double)minZ, (double)maxX, (double)maxY, (double)maxZ);
            List<WitherStormEntity> entities = (List<WitherStormEntity>)(List)world.m_45976_(WitherStormEntity.class, explosionArea.m_82400_(200.0));
            Iterator var22 = entities.iterator();
            while (true) {
                if (!var22.hasNext()) break;
                WitherStormEntity storm = (WitherStormEntity)var22.next();
                if (!storm.canBeFormidibombed(true)) {
                    continue;
                }
                storm.explode();
            }
            ObjectArrayList<Pair<ItemStack, BlockPos>> items = new ObjectArrayList();
            int i = -radius;
            while (i < radius) {
                int j = -radius;
                while (j < radius) {
                    int k = -radius;
                    while (k < radius) {
                        if (Mth.m_14116_((float)(i * i + j * j * squish + k * k)) >= (float)radius) {
                            k++;
                            continue;
                        }
                        int random = world.f_46441_.m_188503_(2);
                        int l = -random;
                        while (l <= random) {
                            BlockPos pos = BlockPos.m_274561_((double)i + x, (double)j + y - (double)l, (double)k + z);
                            BlockState state = world.m_8055_(pos);
                            FluidState fluid = world.m_6425_(pos);
                            if (state.m_60713_(Blocks.f_50016_)) {
                                l++;
                                continue;
                            }
                            BlockPos imutable = pos.m_7949_();
                            if (state.canDropFromExplosion(world, pos, explosion)) {
                                if (world instanceof ServerLevel) {
                                    BlockEntity tile = state.m_155947_() ? world.m_7702_(pos) : null;
                                    LootParams.Builder context = new LootParams.Builder((ServerLevel)world).m_287286_(LootContextParams.f_81460_, Vec3.m_82512_(pos)).m_287286_(LootContextParams.f_81463_, ItemStack.f_41583_).m_287289_(LootContextParams.f_81462_, tile).m_287289_(LootContextParams.f_81455_, entity).m_287286_(LootContextParams.f_81464_, Float.valueOf((float)radius));
                                    state.m_287290_(context).forEach(FormidibombEntity::lambda$explode$0 /* captured: items, imutable */);
                                }
                            }
                            float resistance = (float)radius * (0.7f + world.f_46441_.m_188501_() * 0.6f);
                            Optional<Float> blockResistance = (Optional<Float>)(Optional)explosionContext.m_6617_(explosion, world, pos, state, fluid);
                            if (blockResistance.isPresent()) {
                                resistance = resistance - (((Float)blockResistance.get()).floatValue() + 0.3f) * (((Boolean)WitherStormModConfig.SERVER.lowerBlockResistance.get()).booleanValue() ? 0.01f : 0.3f);
                            }
                            if (resistance <= 0f) {
                                l++;
                                continue;
                            }
                            if (!explosionContext.m_6714_(explosion, world, pos, state, resistance)) {
                                l++;
                                continue;
                            }
                            state.onBlockExploded(world, pos, explosion);
                            if (world.f_46441_.m_188503_(3) != 0) {
                                l++;
                                continue;
                            }
                            if (!world.m_8055_(pos).m_60713_(Blocks.f_50016_)) {
                                l++;
                                continue;
                            }
                            if (!world.m_8055_(pos.m_7495_()).m_60804_(world, (BlockPos)pos.m_7495_())) {
                                l++;
                                continue;
                            }
                            world.m_46597_(pos, (BlockState)BaseFireBlock.m_49245_(world, pos));
                            l++;
                        }
                        k++;
                    }
                    j++;
                }
                i++;
            }
            List<Entity> entitiesToExplode = (List<Entity>)(List)world.m_45933_(null, explosionArea);
            ForgeEventFactory.onExplosionDetonate(world, explosion, entitiesToExplode, (double)diameter);
            Vec3 vector = new Vec3(x, y, z);
            Iterator var25 = entitiesToExplode.iterator();
            while (true) {
                if (!var25.hasNext()) break;
                Entity toExplode = (Entity)var25.next();
                if (toExplode.m_6128_()) {
                    continue;
                }
                double distance = Math.sqrt(toExplode.m_20238_(vector)) / (double)diameter;
                if (distance > 1.0) {
                    continue;
                }
                double relativeX = toExplode.m_20185_() - x;
                double relativeY = (toExplode instanceof PrimedTnt ? toExplode.m_20186_() : toExplode.m_20188_()) - y;
                double relativeZ = toExplode.m_20189_() - z;
                double sqrtPos = Math.sqrt(relativeX * relativeX + relativeY * relativeY + relativeZ * relativeZ);
                if (sqrtPos == 0.0) {
                    continue;
                }
                relativeX = relativeX / sqrtPos;
                relativeY = relativeY / sqrtPos;
                relativeZ = relativeZ / sqrtPos;
                double seenPercent = (double)Explosion.m_46064_(vector, toExplode);
                double explosionPower = (1.0 - distance) * seenPercent;
                toExplode.m_6469_((DamageSource)FormidibombEntity.formidibomb(world.m_9598_(), entity), (float)(int)((explosionPower * explosionPower + explosionPower) / 2.0 * 7.0 * (double)diameter + 1.0));
                double explosionPowerModifiable = explosionPower;
                if (toExplode instanceof LivingEntity) {
                    explosionPowerModifiable = ProtectionEnchantment.m_45135_((LivingEntity)toExplode, explosionPower);
                }
                toExplode.m_20256_((Vec3)toExplode.m_20184_().m_82520_(relativeX * (explosionPowerModifiable + (double)radius), relativeY * (explosionPowerModifiable + (double)radius), relativeZ * (explosionPowerModifiable + (double)radius)));
            }
            ObjectListIterator var25Reuse0 = items.iterator();
            while (true) {
                if (!var25Reuse0.hasNext()) break;
                Pair<ItemStack, BlockPos> pair = (Pair<ItemStack, BlockPos>)(Pair)(Pair)var25Reuse0.next();
                Block.m_49840_(world, (BlockPos)pair.getSecond(), (ItemStack)pair.getFirst());
            }
        }
        world.m_46473_().m_7238_();
    }

    private static void addBlockDrops(ObjectArrayList<Pair<ItemStack, BlockPos>> items, ItemStack stack, BlockPos pos) {
        int i = items.size();
        int j = 0;
        while (j < i) {
            Pair<ItemStack, BlockPos> pair = (Pair<ItemStack, BlockPos>)(Pair)(Pair)items.get(j);
            ItemStack pairStack = (ItemStack)pair.getFirst();
            if (ItemEntity.m_32026_(pairStack, stack)) {
                ItemStack merged = ItemEntity.m_32029_(pairStack, stack, 16);
                items.set(j, Pair.of(merged, (BlockPos)pair.getSecond()));
                if (!stack.m_41619_()) {
                    j++;
                    continue;
                }
                return;
            }
            j++;
        }
        items.add(Pair.of(stack, pos));
    }

    public static DamageSource formidibomb(RegistryAccess access, @Nullable Entity entity) {
        return entity != null ? WitherStormModDamageTypes.source(access, WitherStormModDamageTypes.PLAYER_FORMIDIBOMB, entity) : WitherStormModDamageTypes.source(access, WitherStormModDamageTypes.FORMIDIBOMB);
    }
}
