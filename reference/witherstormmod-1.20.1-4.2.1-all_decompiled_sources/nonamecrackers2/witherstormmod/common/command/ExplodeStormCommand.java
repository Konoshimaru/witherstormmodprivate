/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public class ExplodeStormCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> setPhaseCommand = (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("witherstormmod").requires(ExplodeStormCommand::lambda$register$0)).then(Commands.m_82127_("explode").then(Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).executes(ExplodeStormCommand::explodeStorm)));
        dispatcher.register(setPhaseCommand);
    }

    private static int explodeStorm(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        int phase = 0;
        if (entity != null) {
            if (entity instanceof WitherStormEntity) {
                WitherStormEntity storm = (WitherStormEntity)entity;
                phase = storm.getPhase();
                if (!storm.getPlayDeadManager().getState().disablesAi()) {
                    storm.getPlayDeadManager().explode();
                    Object[] tmp0 = new Object[1];
                    tmp0[0] = storm.m_5446_();
                    MutableComponent component = Component.m_237110_("commands.witherstormmod.explodeStorm.success", tmp0);
                    source.m_288197_(ExplodeStormCommand::lambda$explodeStorm$1 /* captured: component */, true);
                } else {
                    Object[] tmp0 = new Object[1];
                    tmp0[0] = storm.m_5446_();
                    MutableComponent component = Component.m_237110_("commands.witherstormmod.explodeStorm.failure", tmp0);
                    source.m_81352_(component);
                }
            } else {
                MutableComponent component = Component.m_237115_("commands.witherstormmod.entity.arg.invalid");
                source.m_81352_(component);
            }
        }
        return phase;
    }
}
