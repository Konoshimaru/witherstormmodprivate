/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import nonamecrackers2.witherstormmod.common.entity.WitherSickened;
import nonamecrackers2.witherstormmod.common.world.tainting.WorldTainting;

public class ConversionCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> setPhaseCommand = (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("witherstormmod").requires(ConversionCommands::lambda$register$0)).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("convert").then(Commands.m_82127_("canConvert").then(((RequiredArgumentBuilder)Commands.m_82129_("mob", EntityArgument.m_91449_()).executes(ConversionCommands::lambda$register$1)).then(Commands.m_82127_("fromWitherSickness").executes(ConversionCommands::lambda$register$2))))).then(((RequiredArgumentBuilder)Commands.m_82129_("mob", EntityArgument.m_91449_()).then(Commands.m_82127_("toSickened").executes(ConversionCommands::convertMob))).then(Commands.m_82127_("toCured").executes(ConversionCommands::convertMobBack)))).then(((RequiredArgumentBuilder)Commands.m_82129_("pos", BlockPosArgument.m_118239_()).then(Commands.m_82129_("to", BlockPosArgument.m_118239_()).executes(ConversionCommands::convertArea))).executes(ConversionCommands::convertBlock)));
        dispatcher.register(setPhaseCommand);
    }

    private static int canConvert(CommandContext<CommandSourceStack> context, boolean fromWitherSickness) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "mob");
        if (entity instanceof Mob) {
            if (WorldTainting.getInstance().canConvertMob(entity, fromWitherSickness)) {
                source.m_288197_(ConversionCommands::lambda$canConvert$3 /* captured: entity */, false);
                return 1;
            }
            source.m_288197_(ConversionCommands::lambda$canConvert$4 /* captured: entity */, false);
            return 0;
        }
        source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.conversion.invalid"));
        return -1;
    }

    private static int convertMob(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "mob");
        if (entity instanceof Mob) {
            Mob mob = (Mob)entity;
            if (WorldTainting.getInstance().convertMob(mob, false)) {
                source.m_288197_(ConversionCommands::lambda$convertMob$5 /* captured: entity */, true);
                return 1;
            }
            source.m_288197_(ConversionCommands::lambda$convertMob$6, false);
            return 0;
        }
        source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.conversion.invalid"));
        return -1;
    }

    private static int convertMobBack(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "mob");
        if (entity instanceof Mob) {
            if (entity instanceof WitherSickened) {
                WitherSickened witherSickened = (WitherSickened)entity;
                if (witherSickened.cure((ServerLevel)source.m_81372_())) {
                    source.m_288197_(ConversionCommands::lambda$convertMobBack$7 /* captured: entity */, true);
                    return 1;
                }
                source.m_288197_(ConversionCommands::lambda$convertMobBack$8, false);
                return 0;
            }
        }
        source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.conversion.invalid"));
        return -1;
    }

    private static int convertBlock(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        BlockPos pos = BlockPosArgument.m_118242_(context, "pos");
        if (WorldTainting.getInstance().convertBlock(pos, (Level)source.m_81372_())) {
            source.m_288197_(ConversionCommands::lambda$convertBlock$9, true);
            return 1;
        }
        source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.conversion.block.fail"));
        return 0;
    }

    private static int convertArea(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        BlockPos start = BlockPosArgument.m_118242_(context, "pos");
        BlockPos end = BlockPosArgument.m_118242_(context, "to");
        BoundingBox box = new BoundingBox(start.m_123341_(), start.m_123342_(), start.m_123343_(), end.m_123341_(), end.m_123342_(), end.m_123343_());
        int area = box.m_71056_() * box.m_71057_() * box.m_71058_();
        int maxAllowed = source.m_81372_().m_46469_().m_46215_(GameRules.f_263760_);
        if (area > maxAllowed) {
            Object[] tmp0 = new Object[1];
            tmp0[0] = maxAllowed;
            source.m_81352_((Component)Component.m_237110_("commands.witherstormmod.conversion.block.area.excessive", tmp0));
            return -1;
        }
        int count = WorldTainting.getInstance().convertBlocks(box, (Level)source.m_81372_());
        source.m_288197_(ConversionCommands::lambda$convertArea$10 /* captured: count */, true);
        return count;
    }
}
