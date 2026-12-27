/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.section;

import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public class Section {
    protected AABB boundingBox;
    protected EntityDimensions size;
    protected Vec3 position;
    protected Vec3 offset;
    protected final WitherStormEntity owner;
    protected Predicate<WitherStormEntity> isActive;
    protected final float[] color;

    public Section(WitherStormEntity entity, float height, float width, double x, double y, double z, Predicate<WitherStormEntity> isActive) {
        float[] tmp0 = new float[3];
        tmp0[0] = 0f;
        tmp0[1] = 1f;
        tmp0[2] = 0f;
        this.color = tmp0;
        this.owner = entity;
        this.size = EntityDimensions.m_20395_(width, height);
        this.position = entity.m_20182_();
        this.offset = new Vec3(x, y, z);
        this.boundingBox = this.size.m_20393_(entity.m_20182_());
        this.isActive = isActive;
    }

    public Section(WitherStormEntity entity, float height, float width, double x, double y, double z, int phase) {
        this(entity, height, width, x, y, z, Section::lambda$new$0 /* captured: phase */);
    }

    public void setSize(float height, float width) {
        this.size = EntityDimensions.m_20395_(width, height);
    }

    public void setOffset(double x, double y, double z) {
        this.offset = new Vec3(x, y, z);
    }

    public void tick() {
        float yBodyRot = this.owner.f_20883_ * 0.017453292f;
        float yBodyRot90 = (this.owner.f_20883_ + 90f) * 0.017453292f;
        float xBodyRot = (this.owner.xBodyRot + 90f) * 0.017453292f;
        double xOffset = (double)Mth.m_14089_(yBodyRot) * this.getOffset().m_7096_();
        double zOffset = (double)Mth.m_14031_(yBodyRot) * this.getOffset().m_7096_();
        float offset = (float)Math.atan2(this.getOffset().m_7094_(), this.getOffset().m_7098_());
        double rawX = (double)(Mth.m_14089_(xBodyRot + offset) * Mth.m_14089_(yBodyRot90));
        double rawY = (double)Mth.m_14031_(xBodyRot + offset);
        double rawZ = (double)(Mth.m_14089_(xBodyRot + offset) * Mth.m_14031_(yBodyRot90));
        double x = xOffset + this.owner.m_20185_() + rawX * Math.sqrt(this.getOffset().m_7094_() * this.getOffset().m_7094_() + this.getOffset().m_7098_() * this.getOffset().m_7098_());
        double y = this.owner.m_20186_() + rawY * Math.sqrt(this.getOffset().m_7094_() * this.getOffset().m_7094_() + this.getOffset().m_7098_() * this.getOffset().m_7098_());
        double z = zOffset + this.owner.m_20189_() + rawZ * Math.sqrt(this.getOffset().m_7094_() * this.getOffset().m_7094_() + this.getOffset().m_7098_() * this.getOffset().m_7098_());
        this.position = new Vec3(x, y, z);
        this.boundingBox = this.size.m_20393_(this.position);
        this.collideWithNearbyEntities();
    }

    protected void collideWithNearbyEntities() {
        List<Entity> list = (List<Entity>)(List)this.owner.m_9236_().m_6249_(this.owner, this.getBoundingBox(), EntitySelector.m_20421_(this.owner));
        if (!list.isEmpty()) {
            Iterator var2 = list.iterator();
            while (true) {
                if (!var2.hasNext()) break;
                Entity entity = (Entity)var2.next();
                this.applyEntityCollision(entity);
            }
        }
    }

    public void applyEntityCollision(Entity entity) {
        if (!this.owner.m_20365_(entity)) {
            if (!entity.f_19794_) {
                if (!this.owner.f_19794_) {
                    double d0 = entity.m_20185_() - this.position.f_82479_;
                    double d1 = entity.m_20189_() - this.position.f_82481_;
                    double d2 = Mth.m_14005_(d0, d1);
                    if (d2 >= 0.009999999776482582) {
                        d2 = Math.sqrt(d2);
                        d0 = d0 / d2;
                        d1 = d1 / d2;
                        double d3 = 1.0 / d2;
                        if (d3 > 1.0) {
                            d3 = 1.0;
                        }
                        d0 = d0 * d3;
                        d1 = d1 * d3;
                        d0 = d0 * 0.05000000074505806;
                        d1 = d1 * 0.05000000074505806;
                        if (!entity.m_20160_()) {
                            entity.m_5997_(d0, 0.0, d1);
                        }
                    }
                }
            }
        }
    }

    public Vec3 getPosition() {
        return this.position;
    }

    public Vec3 getOffset() {
        return this.offset;
    }

    public void setOffset(Vec3 vector) {
        this.offset = vector;
    }

    public AABB getBoundingBox() {
        return this.boundingBox;
    }

    public Level getLevel() {
        return this.owner.m_9236_();
    }

    public boolean isActive() {
        return this.isActive.test(this.owner);
    }

    public Section setColor(float r, float g, float b) {
        this.color[0] = r;
        this.color[1] = g;
        this.color[2] = b;
        return this;
    }

    public float[] getColor() {
        return this.color;
    }
}
