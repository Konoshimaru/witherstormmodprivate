/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Pair;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;

public class TractorBeamCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> setPhaseCommand = (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("witherstormmod").requires(TractorBeamCommands::lambda$register$0)).then(Commands.m_82127_("tractorBeam").then(Commands.m_82127_("isInBeam").then(Commands.m_82129_("entity", EntityArgument.m_91449_()).then(Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).executes(TractorBeamCommands::isInBeam)))));
        dispatcher.register(setPhaseCommand);
    }

    private static int isInBeam(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity target = EntityArgument.m_91452_(context, "entity");
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        int head = -1;
        if (entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            Pair<Boolean, Integer> result = (Pair<Boolean, Integer>)(Pair)TractorBeamHelper.isInsideTractorBeam(target, storm, 4.0);
            if (((Boolean)result.getFirst()).booleanValue()) {
                head = ((Integer)result.getSecond()).intValue();
                source.m_288197_(TractorBeamCommands::lambda$isInBeam$1 /* captured: target, result */, false);
            } else {
                source.m_288197_(TractorBeamCommands::lambda$isInBeam$2 /* captured: target */, false);
            }
        } else {
            source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
        }
        return head;
    }
}
