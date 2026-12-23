/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import nonamecrackers2.witherstormmod.common.blockentity.FormidibombBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.FormidibombEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.item.FormidibombItem;
import nonamecrackers2.witherstormmod.common.util.WorldUtil;

public class IgnoredTargetsManager {
    public static final int DEFAULT_TIME = 80;
    private final WitherStormEntity storm;
    private final List<IgnoredTargetsManager.Ignored> entities = (List<IgnoredTargetsManager.Ignored>)(List)Lists.newArrayList();
    private final List<AABB> restrictedTargetingRegions = (List<AABB>)(List)Lists.newArrayList();

    public IgnoredTargetsManager(WitherStormEntity storm) {
        this.storm = storm;
    }

    public static double getTargetRestrictionSize(Entity entity) {
        if (entity instanceof FormidibombEntity) {
            FormidibombEntity formidibomb = (FormidibombEntity)entity;
            if (formidibomb.m_6084_()) {
                if (formidibomb.getStartFuse() > 0) {
                    return 20.0;
                }
            }
        }
        if (entity instanceof Player) {
            Player player = (Player)entity;
            Iterator var3 = player.m_150109_().f_35974_.iterator();
            while (true) {
                if (!var3.hasNext()) break;
                ItemStack stack = (ItemStack)var3.next();
                Item var6 = stack.m_41720_();
                if (!(var6 instanceof FormidibombItem)) {
                    continue;
                }
                FormidibombItem item = (FormidibombItem)var6;
                if (item.getStartFuse(stack) <= 0) {
                    continue;
                }
                return 20.0;
            }
        } else {
            if (entity instanceof WitheredSymbiontEntity) {
                return 50.0;
            }
        }
        return -1.0;
    }

    public void tick() {
        Iterator<IgnoredTargetsManager.Ignored> iterator = (Iterator<IgnoredTargetsManager.Ignored>)(Iterator)this.entities.iterator();
        while (true) {
            if (!iterator.hasNext()) break;
            IgnoredTargetsManager.Ignored ignored = (IgnoredTargetsManager.Ignored)iterator.next();
            if (ignored.ticks <= 0) {
                continue;
            }
            ignored.ticks = ignored.ticks - 1;
            if (ignored.ticks != 0) {
                continue;
            }
            iterator.remove();
        }
        this.restrictedTargetingRegions.clear();
        AABB searchBox = this.storm.getSearchBox();
        Iterator var3 = WorldUtil.getBlockEntitiesInAABB(this.storm.m_9236_(), searchBox).iterator();
        while (true) {
            if (!var3.hasNext()) break;
            BlockEntity tile = (BlockEntity)var3.next();
            if (!(tile instanceof FormidibombBlockEntity)) {
                continue;
            }
            FormidibombBlockEntity formidibomb = (FormidibombBlockEntity)tile;
            if (formidibomb.getStartFuse() <= 0) {
                continue;
            }
            this.restrictedTargetingRegions.add(new AABB(formidibomb.m_58899_()).m_82400_(20.0));
        }
        var3 = this.storm.m_9236_().m_45976_(Entity.class, searchBox).iterator();
        while (true) {
            if (!var3.hasNext()) break;
            Entity entity = (Entity)var3.next();
            double size = IgnoredTargetsManager.getTargetRestrictionSize(entity);
            if (size == -1.0) {
                continue;
            }
            this.restrictedTargetingRegions.add(new AABB(entity.m_20183_()).m_82400_(size));
        }
    }

    public void addEntityToIgnore(Entity entity) {
        this.addEntityToIgnore(entity, 80);
    }

    public void addEntityToIgnore(Entity entity, int time) {
        if (!this.shouldIgnoreEntity(entity)) {
            this.entities.add(new IgnoredTargetsManager.Ignored(entity.m_20148_(), time));
        }
    }

    public boolean shouldIgnoreEntity(Entity entity) {
        return (this.entities.stream().anyMatch(IgnoredTargetsManager::lambda$shouldIgnoreEntity$0 /* captured: entity */)) || (!(!this.restrictedTargetingRegions.stream().anyMatch(IgnoredTargetsManager::lambda$shouldIgnoreEntity$1 /* captured: entity */)));
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        Iterator var3 = this.entities.iterator();
        while (true) {
            if (!var3.hasNext()) break;
            IgnoredTargetsManager.Ignored ignored = (IgnoredTargetsManager.Ignored)var3.next();
            CompoundTag entry = new CompoundTag();
            entry.m_128362_("UUID", ignored.entity);
            entry.m_128405_("Ticks", ignored.ticks);
            list.add(entry);
        }
        tag.m_128365_("Entities", list);
        return tag;
    }

    public void read(CompoundTag tag) {
        this.entities.clear();
        ListTag list = tag.m_128437_("Entities", 10);
        int i = 0;
        while (true) {
            if (i >= list.size()) break;
            CompoundTag entry = list.m_128728_(i);
            UUID id = entry.m_128342_("UUID");
            int ticks = entry.m_128451_("Ticks");
            this.entities.add(new IgnoredTargetsManager.Ignored(id, ticks));
            i++;
        }
    }
}
