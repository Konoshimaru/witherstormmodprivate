/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModAttributes;

public class SetEvolutionAttributeCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> setPhaseCommand = (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("witherstormmod").requires(SetEvolutionAttributeCommand::lambda$register$0)).then(Commands.m_82127_("evolutionSpeed").then(Commands.m_82127_("set").then(Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).then(Commands.m_82129_("value", DoubleArgumentType.doubleArg(0.1, 32.0)).executes(SetEvolutionAttributeCommand::setEvolutionSpeed)))));
        dispatcher.register(setPhaseCommand);
    }

    private static int setEvolutionSpeed(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        double value = DoubleArgumentType.getDouble(context, "value");
        int phase = 0;
        if (entity != null) {
            if (entity instanceof WitherStormEntity) {
                WitherStormEntity storm = (WitherStormEntity)entity;
                phase = storm.getPhase();
                storm.m_21051_((Attribute)WitherStormModAttributes.EVOLUTION_SPEED.get()).m_22100_(value);
                storm.setPhase(storm.getPhase());
                Object[] tmp0 = new Object[2];
                tmp0[0] = value;
                tmp0[1] = storm.m_5446_();
                MutableComponent component = Component.m_237110_("commands.witherstormmod.setevolution.success", tmp0);
                source.m_288197_(SetEvolutionAttributeCommand::lambda$setEvolutionSpeed$1 /* captured: component */, true);
            } else {
                MutableComponent component = Component.m_237115_("commands.witherstormmod.entity.arg.invalid");
                source.m_81352_(component);
            }
        }
        return phase;
    }
}
