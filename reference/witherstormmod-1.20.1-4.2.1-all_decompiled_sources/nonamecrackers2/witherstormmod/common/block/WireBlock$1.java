/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.block;

import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.properties.RedstoneSide;

class WireBlock$1 {
    static final /* synthetic */ int[] $SwitchMap$net$minecraft$world$level$block$state$properties$RedstoneSide;
    static final /* synthetic */ int[] $SwitchMap$net$minecraft$world$level$block$Rotation;
    static final /* synthetic */ int[] $SwitchMap$net$minecraft$world$level$block$Mirror;

    static {
        $SwitchMap$net$minecraft$world$level$block$Mirror = new int[Mirror.values().length];
        try {
            $SwitchMap$net$minecraft$world$level$block$Mirror[Mirror.LEFT_RIGHT.ordinal()] = 1;
        }
        catch (NoSuchFieldError e0) {
        }
        try {
            $SwitchMap$net$minecraft$world$level$block$Mirror[Mirror.FRONT_BACK.ordinal()] = 2;
        }
        catch (NoSuchFieldError e0) {
        }
        $SwitchMap$net$minecraft$world$level$block$Rotation = new int[Rotation.values().length];
        try {
            $SwitchMap$net$minecraft$world$level$block$Rotation[Rotation.CLOCKWISE_180.ordinal()] = 1;
        }
        catch (NoSuchFieldError e0) {
        }
        try {
            $SwitchMap$net$minecraft$world$level$block$Rotation[Rotation.COUNTERCLOCKWISE_90.ordinal()] = 2;
        }
        catch (NoSuchFieldError e0) {
        }
        try {
            $SwitchMap$net$minecraft$world$level$block$Rotation[Rotation.CLOCKWISE_90.ordinal()] = 3;
        }
        catch (NoSuchFieldError e0) {
        }
        $SwitchMap$net$minecraft$world$level$block$state$properties$RedstoneSide = new int[RedstoneSide.values().length];
        try {
            $SwitchMap$net$minecraft$world$level$block$state$properties$RedstoneSide[RedstoneSide.UP.ordinal()] = 1;
        }
        catch (NoSuchFieldError e0) {
        }
        try {
            $SwitchMap$net$minecraft$world$level$block$state$properties$RedstoneSide[RedstoneSide.SIDE.ordinal()] = 2;
        }
        catch (NoSuchFieldError e0) {
        }
        try {
            $SwitchMap$net$minecraft$world$level$block$state$properties$RedstoneSide[RedstoneSide.NONE.ordinal()] = 3;
        }
        catch (NoSuchFieldError e0) {
        }
    }
}
