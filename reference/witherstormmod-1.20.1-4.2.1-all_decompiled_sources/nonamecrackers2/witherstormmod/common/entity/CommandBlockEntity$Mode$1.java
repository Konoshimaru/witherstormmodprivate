/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.util.StructureAnimationHelper;

final class CommandBlockEntity$Mode$1
extends CommandBlockEntity.Mode {
    public void playingDeadTick(CommandBlockEntity entity) {
        super.playingDeadTick(entity);
        Random random = new Random(entity.m_20148_().getLeastSignificantBits());
        Iterator var3 = ((List<StructureAnimationHelper>)(List)this.getStructure(entity)).iterator();
        while (true) {
            if (!var3.hasNext()) break;
            StructureAnimationHelper helper = (StructureAnimationHelper)var3.next();
            helper.lerpBaseTo(entity, -50f, 0f, Math.max(4, random.nextInt(11)));
            helper.lerpTo(entity, Math.max(30f, (float)random.nextInt(131)), (float)random.nextInt(21) - 10f, Math.max(4, random.nextInt(11)));
        }
    }

    public void idleTick(CommandBlockEntity entity) {
        super.idleTick(entity);
        entity.lerpStructureBaseRotTo((List<StructureAnimationHelper>)(List)this.getStructure(entity), -50f, 0f, 10);
        entity.lerpStructureRotTo((List<StructureAnimationHelper>)(List)this.getStructure(entity), 60f, 0f, 20);
    }

    public void protectTick(CommandBlockEntity entity) {
        super.protectTick(entity);
        entity.lerpStructureBaseRotTo((List<StructureAnimationHelper>)(List)this.getStructure(entity), 0f, 0f, 40);
        entity.lerpStructureRotTo((List<StructureAnimationHelper>)(List)this.getStructure(entity), 70f, 0f, 20);
        if (entity.getProtectionYOffset() > -0.8f && entity.getStateTicks() > 20 + entity.getState().modeTickDelay()) {
            entity.protectionYOffset = entity.protectionYOffset - 0.05f;
        }
    }

    public void playMovementSound(CommandBlockEntity entity) {
        int i = 0;
        while (true) {
            if (i >= ((List<StructureAnimationHelper>)(List)this.getStructure(entity)).size()) break;
            double x = CommandBlockEntity.access$000(entity).m_188583_() * 3.0 + entity.m_20185_();
            double y = entity.m_20188_();
            double z = CommandBlockEntity.access$100(entity).m_188583_() * 3.0 + entity.m_20189_();
            entity.m_9236_().m_6263_(null, x, y, z, (SoundEvent)WitherStormModSoundEvents.RIB_BONE_CRACK.get(), SoundSource.AMBIENT, 0.2f, 0.8f);
            i++;
        }
    }

    public List<StructureAnimationHelper> getStructure(CommandBlockEntity entity) {
        return (List<StructureAnimationHelper>)(List)entity.getRibStructure();
    }
}
