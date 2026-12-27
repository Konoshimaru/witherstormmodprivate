/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.capability;

import com.mojang.datafixers.util.Pair;
import java.util.Comparator;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.capability.WitherStormBowelsManager;

public class WitherStormBowelsManager$BowelsInstance {
    private static final TicketType<ChunkPos> BOWELS = TicketType.m_9462_("witherstormmod:bowels", Comparator.comparingLong(ChunkPos::m_45588_));
    @Nullable
    private Pair<BlockPos, StructureStart> start;
    private final UUID witherStorm;
    @Nullable
    private UUID commandBlock;
    private boolean hasPreparedArena;
    private boolean isCompleted;

    public WitherStormBowelsManager$BowelsInstance(Pair<BlockPos, StructureStart> start, UUID storm) {
        this.start = start;
        this.witherStorm = storm;
    }

    public WitherStormBowelsManager$BowelsInstance(BlockPos pos, UUID storm) {
        this.start = (Pair<BlockPos, StructureStart>)(Pair)Pair.of(pos, null);
        this.witherStorm = storm;
    }

    public void setup(ServerLevel world) {
        if (!world.m_46472_().m_135782_().equals(WitherStormMod.bowelsLocation())) {
            WitherStormBowelsManager.LOGGER.error("Cannot setup {} in {}", this, world.m_46472_());
            return;
        }
        if (this.getStart() == null) {
            StructureStart start = WitherStormBowelsManager.getAvailableStartAt(world, this.getPos());
            if (!(start != null)) {
                WitherStormBowelsManager.LOGGER.error("Could not find saved structure start or start is not valid from {}. It is important that these values aren't modified!", this.getPos());
                return;
            }
            this.start = (Pair<BlockPos, StructureStart>)(Pair)Pair.of(this.getPos(), start);
        }
        WitherStormBowelsManager.LOGGER.debug("Successfully setup this bowels instance {}", this);
    }

    public void doChunkLoading(ServerLevel level) {
        if (!this.isCompleted()) {
            this.forceChunks(level, (BlockPos)this.getCenter(), true);
        } else {
            this.forceChunks(level, (BlockPos)this.getCenter(), false);
        }
    }

    private void forceChunks(ServerLevel world, BlockPos pos, boolean force) {
        ChunkPos chunkPos = new ChunkPos(pos);
        if (force) {
            WitherStormBowelsManager.LOGGER.debug("Loaded chunks in arena");
            world.m_7726_().addRegionTicket(BOWELS, chunkPos, 3, chunkPos, true);
        } else {
            WitherStormBowelsManager.LOGGER.debug("Unloaded chunks in arena");
            world.m_7726_().m_8438_(BOWELS, chunkPos, 3, chunkPos);
        }
    }

    public CompoundTag write() {
        CompoundTag compound = new CompoundTag();
        compound.m_128365_("Pos", NbtUtils.m_129224_(this.getPos()));
        compound.m_128362_("Storm", this.witherStorm);
        if (this.commandBlock != null) {
            compound.m_128362_("CommandBlock", this.commandBlock);
        }
        compound.m_128379_("HasPreparedArena", this.hasPreparedArena);
        compound.m_128379_("Completed", this.isCompleted);
        return compound;
    }

    public static WitherStormBowelsManager.BowelsInstance read(CompoundTag compound) {
        BlockPos pos = NbtUtils.m_129239_(compound.m_128469_("Pos"));
        UUID storm = compound.m_128342_("Storm");
        UUID commandBlock = null;
        if (compound.m_128441_("CommandBlock")) {
            commandBlock = compound.m_128342_("CommandBlock");
        }
        WitherStormBowelsManager.BowelsInstance instance = new WitherStormBowelsManager.BowelsInstance((BlockPos)pos, storm);
        instance.commandBlock = commandBlock;
        instance.hasPreparedArena = compound.m_128471_("HasPreparedArena");
        instance.isCompleted = compound.m_128471_("Completed");
        return instance;
    }

    public void setCompleted(boolean completed) {
        this.isCompleted = completed;
    }

    public boolean isCompleted() {
        return this.isCompleted;
    }

    public void setPreparedArena() {
        this.hasPreparedArena = true;
    }

    public boolean hasPreparedArena() {
        return this.hasPreparedArena;
    }

    public UUID getCommandBlockUUID() {
        return this.commandBlock;
    }

    public BlockPos getPos() {
        return (BlockPos)this.start.getFirst();
    }

    public @Nullable BlockPos getCenter() {
        StructureStart start = this.getStart();
        if (start != null) {
            BlockPos center = ((StructurePiece)start.m_73602_().get(0)).m_73547_().m_162394_();
            return new BlockPos(center.m_123341_(), 0, center.m_123343_());
        }
        return null;
    }

    public @Nullable StructureStart getStart() {
        return (StructureStart)this.start.getSecond();
    }

    public String toString() {
        return "BowelsInstance[start = " + this.start + ", pos = " + this.getPos() + ", storm = " + this.witherStorm + ", commandBlock = " + this.commandBlock + ", hasPreparedArena = " + this.hasPreparedArena + ", completed = " + this.isCompleted + "]";
    }
}
