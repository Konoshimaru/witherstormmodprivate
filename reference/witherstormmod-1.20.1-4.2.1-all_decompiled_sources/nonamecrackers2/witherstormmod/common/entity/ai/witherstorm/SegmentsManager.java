/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import java.util.Iterator;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.PlayDeadManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.WitherStormHead;

public class SegmentsManager {
    protected final WitherStormEntity owner;
    protected final WitherStormSegmentEntity[] segments;

    public SegmentsManager(WitherStormEntity owner) {
        this.owner = owner;
        this.segments = new WitherStormSegmentEntity[2];
    }

    public void createSegments() {
        for (int i = 0; i < this.segments.length; i++) {
            this.createSegment(i);
        }
    }

    public void createSegment(int index) {
        block228: {
            if (this.owner.m_6084_()) {
                WitherStormSegmentEntity existing = this.segments[index];
                if (existing != null) {
                    if (existing.m_146911_() == null) break block228;
                    if (!existing.m_146911_().m_146965_()) break block228;
                }
                BlockPos lastKnown = BlockPos.m_274561_(this.owner.getDesiredSegmentX(index + 1), this.owner.getDesiredSegmentY(index + 1), this.owner.getDesiredSegmentZ(index + 1));
                if (this.posLoaded((BlockPos)lastKnown)) {
                    WitherStormSegmentEntity segment = new WitherStormSegmentEntity(this.owner);
                    segment.m_6863_(this.owner.m_6162_());
                    segment.m_21557_(this.owner.m_21525_());
                    if (this.owner.m_21532_()) {
                        segment.m_21530_();
                    }
                    segment.m_20331_(this.owner.m_20147_());
                    segment.m_20225_(this.owner.m_20067_());
                    segment.m_20242_(this.owner.m_20068_());
                    segment.setOtherHeadsDisabled(this.owner.areOtherHeadsDisabled());
                    segment.setMirrored(!(index % 2 == 0));
                    segment.setPhase(this.owner.getPhase());
                    segment.m_5618_(this.owner.f_20883_);
                    this.setSegment(segment, index);
                }
            }
        }
    }

    public void removeSegments() {
        int i = 0;
        while (i < this.segments.length) {
            WitherStormSegmentEntity segment = this.segments[i];
            if (segment == null) {
                i++;
                continue;
            }
            if (segment.m_213877_()) {
                i++;
                continue;
            }
            this.segments[i].getTrackedEntities().clearAndMakeAllFall();
            this.segments[i].m_146870_();
            i++;
        }
    }

    public void readdSegments() {
        int i = 0;
        while (i < this.segments.length) {
            WitherStormSegmentEntity segment = this.segments[i];
            if (segment != null && !segment.isAddedToWorld()) {
                if (segment.m_146911_() == null) {
                    i++;
                    continue;
                }
                Vec3 desiredPos = new Vec3(this.owner.getDesiredSegmentX(segment.isMirrored() == (true) ? 1 : 2), this.owner.getDesiredSegmentY(segment.isMirrored() == (true) ? 1 : 2), this.owner.getDesiredSegmentZ(segment.isMirrored() == (true) ? 1 : 2));
                if (this.posLoaded((Vec3)desiredPos)) {
                    segment.revive();
                    segment.regatherCapabilities();
                    segment.m_146884_(desiredPos);
                    segment.m_6863_(this.owner.m_6162_());
                    segment.m_21557_(this.owner.m_21525_());
                    if (this.owner.m_21532_()) {
                        segment.m_21530_();
                    }
                    segment.m_20331_(this.owner.m_20147_());
                    segment.m_20225_(this.owner.m_20067_());
                    segment.m_20242_(this.owner.m_20068_());
                    segment.setOtherHeadsDisabled(this.owner.areOtherHeadsDisabled());
                    segment.setMirrored(i % 2 != 0);
                    segment.setPhase(this.owner.getPhase());
                    this.addSegment(i);
                }
            } else {
                if (segment == null || !segment.m_6084_()) {
                    this.createSegment(i);
                    this.addSegment(i);
                }
            }
            i++;
        }
    }

    public void addSegments() {
        for (int i = 0; i < this.segments.length; i++) {
            this.addSegment(i);
        }
    }

    public void addSegment(int index) {
        block273: {
            if (!this.owner.isAddedToWorld()) break block273;
            if (!this.owner.m_6084_()) break block273;
            WitherStormSegmentEntity segment = this.segments[index];
            if (segment == null) break block273;
            if (segment.isAddedToWorld()) break block273;
            if (segment.m_146911_() == null || segment.m_146911_().m_146965_()) {
                if (segment.m_146911_() != null) break block273;
            }
            Vec3 desiredPos = new Vec3(this.owner.getDesiredSegmentX(segment.isMirrored() != (true) ? 2 : 1), this.owner.getDesiredSegmentY(segment.isMirrored() != (true) ? 2 : 1), this.owner.getDesiredSegmentZ(segment.isMirrored() != (true) ? 2 : 1));
            if (!this.posLoaded((Vec3)desiredPos)) break block273;
            segment.m_146884_(desiredPos);
            segment.m_5618_(this.owner.f_20883_);
            this.owner.m_9236_().m_7967_(segment);
            segment.setPhase(this.owner.getPhase());
            segment.getPlayDeadManager().setStateRaw((PlayDeadManager.State)this.owner.getPlayDeadManager().getState());
            segment.getPlayDeadManager().setTickAmount(this.owner.getPlayDeadManager().getTicks());
            Iterator var4 = segment.getHeadManager().getHeads().iterator();
            while (true) {
                if (!var4.hasNext()) break;
                WitherStormHead head = (WitherStormHead)var4.next();
                if (segment.isPlayingDead()) {
                    head.setRoar(true);
                    continue;
                }
                head.doRoar(false);
                continue;
            }
        }
    }

    public void killSegments() {
        int i = 0;
        while (i < this.segments.length) {
            WitherStormSegmentEntity segment = this.segments[i];
            if (segment == null) {
                i++;
                continue;
            }
            if (!segment.m_6084_()) {
                i++;
                continue;
            }
            segment.m_6469_((DamageSource)segment.m_269291_().m_269341_(), 3.4028235e38f);
            i++;
        }
    }

    public WitherStormSegmentEntity[] getSegments() {
        return this.segments;
    }

    public void setSegment(@Nullable WitherStormSegmentEntity entity, int index) {
        this.segments[index] = entity;
    }

    public void findSegments(ServerLevel world) {
        int i = 0;
        while (i < this.segments.length) {
            WitherStormSegmentEntity old = this.segments[i];
            if (old == null) {
                i++;
                continue;
            }
            if (old.m_146911_() == null) {
                i++;
                continue;
            }
            if (old.m_146911_().m_146965_()) {
                i++;
                continue;
            }
            for (Entity entity : world.m_8583_()) {
                if (old.m_20148_().equals(entity.m_20148_())) {
                    if (entity instanceof WitherStormSegmentEntity) {
                        WitherStormSegmentEntity segment = (WitherStormSegmentEntity)entity;
                        this.setSegment(segment, i);
                        break;
                    }
                }
            }
            i++;
        }
        Iterator var2 = world.m_8583_().iterator();
        while (true) {
            if (!var2.hasNext()) break;
            Entity entity = (Entity)var2.next();
            if (!(entity instanceof WitherStormSegmentEntity)) {
                continue;
            }
            WitherStormSegmentEntity segment = (WitherStormSegmentEntity)entity;
            UUID parent = segment.getParentUUID();
            if (!this.owner.m_20148_().equals(parent)) {
                continue;
            }
            int index = segment.isMirrored() ? 1 : 0;
            WitherStormSegmentEntity existing = this.segments[index];
            if (existing != null) {
                if (segment.m_20148_().equals(existing.m_20148_())) {
                    continue;
                }
                if (segment.getTimeWithParent() > existing.getTimeWithParent()) {
                    existing.m_146870_();
                    this.setSegment(segment, index);
                    continue;
                }
                if (existing.getTimeWithParent() <= segment.getTimeWithParent()) {
                    continue;
                }
                segment.m_146870_();
                this.setSegment(existing, index);
                continue;
            }
            this.setSegment(segment, index);
        }
    }

    private boolean posLoaded(Vec3 pos) {
        return this.posLoaded((BlockPos)BlockPos.m_274446_(pos));
    }

    private boolean posLoaded(BlockPos pos) {
        ChunkPos chunkPos = new ChunkPos(pos);
        ChunkAccess chunk = this.owner.m_9236_().m_6522_(chunkPos.f_45578_, chunkPos.f_45579_, ChunkStatus.f_62326_, false);
        if (!(chunk instanceof LevelChunk)) {
            return false;
        }
        FullChunkStatus type = ((LevelChunk)chunk).m_287138_();
        return type.m_287205_(FullChunkStatus.ENTITY_TICKING);
    }
}
