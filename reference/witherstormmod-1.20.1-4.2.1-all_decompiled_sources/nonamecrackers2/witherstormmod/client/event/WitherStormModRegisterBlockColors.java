/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.event;

import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;

public class WitherStormModRegisterBlockColors {
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        Block[] tmp0 = new Block[1];
        tmp0[0] = (Block)WitherStormModBlocks.TAINTED_DUST.get();
        event.register(WitherStormModRegisterBlockColors::lambda$registerBlockColors$0, tmp0);
    }
}
