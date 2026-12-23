/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.section;

import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.section.Section;

public class CollisionActionSection
extends Section {
    private final Consumer<Entity> action;

    public CollisionActionSection(WitherStormEntity entity, float height, float width, double x, double y, double z, int phase, Consumer<Entity> action) {
        super(entity, height, width, x, y, z, phase);
        this.action = action;
    }

    public CollisionActionSection(WitherStormEntity entity, float height, float width, double x, double y, double z, Predicate<WitherStormEntity> isActive, Consumer<Entity> action) {
        super(entity, height, width, x, y, z, isActive);
        this.action = action;
    }

    protected void collideWithNearbyEntities() {
        super.collideWithNearbyEntities();
        List<Entity> list = (List<Entity>)(List)this.owner.m_9236_().m_45976_(Entity.class, this.boundingBox);
        Iterator var2 = list.iterator();
        while (true) {
            if (!var2.hasNext()) break;
            Entity entity = (Entity)var2.next();
            this.action.accept(entity);
        }
    }
}
