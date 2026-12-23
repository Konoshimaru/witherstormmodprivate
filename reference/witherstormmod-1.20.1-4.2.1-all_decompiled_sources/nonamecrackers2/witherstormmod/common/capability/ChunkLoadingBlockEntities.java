/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.capability;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;

public class ChunkLoadingBlockEntities {
    private final ServerLevel level;
    private List<BlockPos> loadingEntities = (List<BlockPos>)(List)Lists.newArrayList();

    public ChunkLoadingBlockEntities(ServerLevel level) {
        this.level = level;
    }

    public void tick() {
        Iterator<BlockPos> loadingEntities = (Iterator<BlockPos>)(Iterator)this.loadingEntities.iterator();
        while (true) {
            if (!loadingEntities.hasNext()) break;
            BlockPos pos = (BlockPos)loadingEntities.next();
            if (!this.level.m_46749_(pos)) {
                continue;
            }
            BlockEntity entity = this.level.m_7702_(pos);
            ChunkPos chunk = new ChunkPos(pos);
            if (entity != null && !entity.m_58901_()) {
                if (this.level.m_8902_().contains(chunk.m_45588_())) {
                    continue;
                }
                this.level.m_8602_(chunk.f_45578_, chunk.f_45579_, true);
            } else {
                this.level.m_8602_(chunk.f_45578_, chunk.f_45579_, false);
                loadingEntities.remove();
            }
        }
    }

    public CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        Iterator var3 = this.loadingEntities.iterator();
        while (true) {
            if (!var3.hasNext()) break;
            BlockPos pos = (BlockPos)var3.next();
            list.add(NbtUtils.m_129224_(pos));
        }
        tag.m_128365_("LoadedEntities", list);
        return tag;
    }

    public void read(CompoundTag tag) {
        ListTag list = tag.m_128437_("LoadedEntities", 10);
        List<BlockPos> loadingEntities = (List<BlockPos>)(List)Lists.newArrayList();
        int i = 0;
        while (true) {
            if (i >= list.size()) break;
            loadingEntities.add(NbtUtils.m_129239_(list.m_128728_(i)));
            i++;
        }
        this.loadingEntities = loadingEntities;
    }

    public void add(BlockPos pos) {
        this.loadingEntities.add(pos);
    }

    public void remove(BlockPos pos) {
        this.loadingEntities.remove(pos);
    }
}
