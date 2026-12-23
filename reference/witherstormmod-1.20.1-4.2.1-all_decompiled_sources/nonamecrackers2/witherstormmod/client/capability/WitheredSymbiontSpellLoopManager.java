/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.capability;

import java.util.Iterator;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import nonamecrackers2.witherstormmod.client.audio.EntitySoundManager;
import nonamecrackers2.witherstormmod.client.audio.WitheredSymbiontSpellLoop;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;

public class WitheredSymbiontSpellLoopManager
extends EntitySoundManager<WitheredSymbiontEntity, WitheredSymbiontSpellLoop> {
    public WitheredSymbiontSpellLoopManager(Minecraft minecraft) {
        super(minecraft, WitheredSymbiontEntity.class);
    }

    protected boolean canPlay(WitheredSymbiontEntity entity) {
        return !(!super.canPlay(entity)) && (!(!entity.isCastingSpell()) && (!(!entity.getSpell().spellLoop().isPresent())));
    }

    protected boolean alreadyHasLoop(WitheredSymbiontEntity entity) {
        boolean flag = false;
        Iterator var3 = this.loops.iterator();
        while (true) {
            if (!var3.hasNext()) break;
            WitheredSymbiontSpellLoop loop = (WitheredSymbiontSpellLoop)var3.next();
            if (loop.entity == entity) {
                if (loop.spell == entity.getSpell()) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    protected WitheredSymbiontSpellLoop create(WitheredSymbiontEntity entity) {
        return new WitheredSymbiontSpellLoop(entity, (SoundEvent)((Supplier)entity.getSpell().spellLoop().get()).get());
    }

    protected WitheredSymbiontSpellLoop copyFrom(WitheredSymbiontSpellLoop loop) {
        return new WitheredSymbiontSpellLoop(loop.entity, (SoundEvent)((Supplier)loop.spell.spellLoop().get()).get());
    }
}
