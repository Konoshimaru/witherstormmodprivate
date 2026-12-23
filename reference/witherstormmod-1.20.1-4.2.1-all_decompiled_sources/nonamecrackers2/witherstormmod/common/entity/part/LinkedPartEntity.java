/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.part;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;

public class LinkedPartEntity<T extends Entity, P extends LinkedPartEntity<T, P>>
extends PartEntity<T> {
    @Nullable
    protected final P linkedChild;
    public final int segment;
    protected boolean isBase;
    protected final EntityDimensions size;
    protected boolean pushEntities;

    public LinkedPartEntity(T parent, @Nullable P linkedChild, float width, float height, int segment) {
        super(parent);
        this.isBase = true;
        this.linkedChild = linkedChild;
        if (this.linkedChild != null) {
            this.linkedChild.isBase = false;
        }
        this.size = EntityDimensions.m_20395_(width, height);
        this.m_6210_();
        this.segment = segment;
    }

    public LinkedPartEntity(T parent, float width, float height, int segment) {
        this(parent, (P)(LinkedPartEntity)null, width, height, segment);
    }

    public void m_8119_() {
        super.m_8119_();
        if (this.pushEntities) {
            List<Entity> list = (List<Entity>)(List)this.m_9236_().m_6249_(this.getParent(), this.m_20191_(), EntitySelector.m_20421_(this.getParent()));
            if (!list.isEmpty()) {
                Iterator var2 = list.iterator();
                while (true) {
                    if (!var2.hasNext()) break;
                    Entity entity = (Entity)var2.next();
                    if (entity instanceof PartEntity) {
                        continue;
                    }
                    entity.m_7334_(this);
                }
            }
        }
        if (this.linkedChild != null) {
            this.tickChild();
        }
    }

    protected void tickChild() {
        Vec3 look = this.getDeltaLinkPos();
        this.linkedChild.tickAndO();
        this.linkedChild.m_6034_(look.f_82479_ + this.m_20185_(), look.f_82480_ + this.m_20186_(), look.f_82481_ + this.m_20189_());
    }

    protected Vec3 getDeltaLinkPos() {
        return this.m_20154_().m_82542_((double)this.m_20205_(), (double)this.m_20206_(), (double)this.m_20205_());
    }

    public void tickAndO() {
        this.m_146867_();
        this.f_19797_ = this.f_19797_ + 1;
        this.m_8119_();
    }

    protected void m_8097_() {
    }

    protected void m_7378_(CompoundTag compound) {
    }

    protected void m_7380_(CompoundTag compound) {
    }

    public @Nullable P getLinkedChild() {
        return this.linkedChild;
    }

    public List<P> getChained() {
        P current = (P)this.linkedChild;
        List<P> chained = (List<P>)(List)Lists.newArrayList();
        while (current != null) {
            chained.add(current);
            current = (P)current.getLinkedChild();
        }
        return chained;
    }

    public @Nullable P getSegment(int segment) {
        Iterator var2 = ((List<P>)(List)this.getChained()).iterator();
        while (true) {
            if (!var2.hasNext()) break;
            P p = (P)(LinkedPartEntity)var2.next();
            if (p.segment != segment) {
                continue;
            }
            return p;
        }
        return null;
    }

    public P getLast() {
        List<P> chained = (List<P>)(List)this.getChained();
        return (P)(LinkedPartEntity)chained.get(chained.size() - 1);
    }

    public boolean m_7306_(Entity entity) {
        return (this == entity) || (!(this.getParent() != entity));
    }

    public EntityDimensions m_6972_(Pose pose) {
        return this.size;
    }
}
