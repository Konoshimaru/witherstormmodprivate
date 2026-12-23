/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import java.util.Iterator;
import java.util.List;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.PlayDeadManager;
import nonamecrackers2.witherstormmod.common.util.DebrisRingSettings;

final class PlayDeadManager$State$1
extends PlayDeadManager.State {
    public void tick(Level world, WitherStormEntity entity, PlayDeadManager manager) {
        super.tick(world, entity, manager);
        float percentage = (float)Math.min(manager.ticksSinceInit, 80) / 80f;
        Iterator var5 = entity.getDebrisRings().iterator();
        while (true) {
            if (!var5.hasNext()) break;
            DebrisRingSettings settings = (DebrisRingSettings)var5.next();
            settings.setAlpha(percentage);
        }
        entity.setShineAlpha(percentage);
    }

    public void finish(Level world, WitherStormEntity entity, PlayDeadManager manager, PlayDeadManager.State next) {
        List<Mob> entities = (List<Mob>)(List)world.m_45976_(Mob.class, entity.getSearchBox());
        Iterator var6 = entities.iterator();
        while (true) {
            if (!var6.hasNext()) break;
            Mob mob = (Mob)var6.next();
            if (mob.m_5448_() != entity) {
                continue;
            }
            mob.m_6710_(null);
        }
    }
}
