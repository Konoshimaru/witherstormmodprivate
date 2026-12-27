/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class WitherStormModNBTUtil {
    public static ListTag writeBlockStatePosMap(Map<BlockPos, BlockState> map) {
        ListTag list = new ListTag();
        Iterator var2 = map.entrySet().iterator();
        while (true) {
            if (!var2.hasNext()) break;
            Map.Entry<BlockPos, BlockState> entry = (Map.Entry<BlockPos, BlockState>)(Map.Entry)(Map.Entry)var2.next();
            CompoundTag stateCompound = NbtUtils.m_129202_((BlockState)entry.getValue());
            stateCompound.m_128365_("RelativePos", NbtUtils.m_129224_((BlockPos)entry.getKey()));
            list.add(stateCompound);
        }
        return list;
    }

    public static ListTag writeCompoundList(List<CompoundTag> compounds) {
        ListTag list = new ListTag();
        int i = 0;
        while (true) {
            if (i >= compounds.size()) break;
            list.add((Tag)compounds.get(i));
            i++;
        }
        return list;
    }

    public static CompoundTag writeChunkPosList(List<ChunkPos> chunks) {
        CompoundTag compound = new CompoundTag();
        int i = 0;
        while (true) {
            if (i >= chunks.size()) break;
            CompoundTag chunkCompound = new CompoundTag();
            ChunkPos pos = (ChunkPos)chunks.get(i);
            chunkCompound.m_128405_("x", pos.f_45578_);
            chunkCompound.m_128405_("z", pos.f_45579_);
            compound.m_128365_("Chunk" + i, chunkCompound);
            i++;
        }
        return compound;
    }

    public static Map<BlockPos, BlockState> readBlockStatePosMap(HolderGetter<Block> getter, ListTag list) {
        Map<BlockPos, BlockState> blocks = new HashMap();
        int i = 0;
        while (true) {
            if (i >= list.size()) break;
            CompoundTag stateCompound = list.m_128728_(i);
            BlockState state = NbtUtils.m_247651_(getter, stateCompound);
            BlockPos pos = NbtUtils.m_129239_(stateCompound.m_128469_("RelativePos"));
            blocks.put(pos, state);
            i++;
        }
        return blocks;
    }

    public static List<CompoundTag> readCompoundList(ListTag list) {
        List<CompoundTag> compounds = new ArrayList();
        int i = 0;
        while (true) {
            if (i >= list.size()) break;
            compounds.add(list.m_128728_(i));
            i++;
        }
        return compounds;
    }

    public static List<ChunkPos> readChunkPosList(CompoundTag compound) {
        List<ChunkPos> list = new ArrayList();
        int i = 0;
        while (true) {
            if (i >= compound.m_128431_().size()) break;
            if (!compound.m_128441_("Chunk" + i)) {
                i++;
                continue;
            }
            CompoundTag chunkCompound = compound.m_128469_("Chunk" + i);
            ChunkPos pos = new ChunkPos(chunkCompound.m_128451_("x"), chunkCompound.m_128451_("z"));
            list.add(pos);
            i++;
        }
        return list;
    }

    public static CompoundTag writeVector2f(Vec2 vector) {
        CompoundTag compound = new CompoundTag();
        compound.m_128350_("x", vector.f_82470_);
        compound.m_128350_("y", vector.f_82471_);
        return compound;
    }

    public static Vec2 readVector2f(CompoundTag compound) {
        return new Vec2(compound.m_128457_("x"), compound.m_128457_("y"));
    }

    public static CompoundTag writeChunkPos(ChunkPos pos) {
        CompoundTag compound = new CompoundTag();
        compound.m_128405_("x", pos.f_45578_);
        compound.m_128405_("z", pos.f_45579_);
        return compound;
    }

    public static ChunkPos readChunkPos(CompoundTag compound) {
        return new ChunkPos(compound.m_128451_("x"), compound.m_128451_("z"));
    }

    public static CompoundTag writeVector3d(Vec3 vector) {
        CompoundTag compound = new CompoundTag();
        compound.m_128347_("X", vector.m_7096_());
        compound.m_128347_("Y", vector.m_7098_());
        compound.m_128347_("Z", vector.m_7094_());
        return compound;
    }

    public static Vec3 readVector3d(CompoundTag compound) {
        return new Vec3(compound.m_128459_("X"), compound.m_128459_("Y"), compound.m_128459_("Z"));
    }
}
