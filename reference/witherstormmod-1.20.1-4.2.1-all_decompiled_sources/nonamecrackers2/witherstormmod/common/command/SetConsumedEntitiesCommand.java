/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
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

public class SetConsumedEntitiesCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> setPhaseCommand = (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("witherstormmod").requires(SetConsumedEntitiesCommand::lambda$register$0)).then(Commands.m_82127_("consumedEntities").then(Commands.m_82127_("set").then(Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).then(Commands.m_82129_("amount", IntegerArgumentType.integer(0)).executes(SetConsumedEntitiesCommand::setConsumedEntities)))));
        dispatcher.register(setPhaseCommand);
    }

    private static int setConsumedEntities(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        int consumedAmount = IntegerArgumentType.getInteger(context, "amount");
        if (entity != null) {
            if (entity instanceof WitherStormEntity) {
                WitherStormEntity storm = (WitherStormEntity)entity;
                storm.setConsumedEntities(consumedAmount);
                storm.checkConsumptionAmount();
                Object[] tmp0 = new Object[2];
                tmp0[0] = consumedAmount;
                tmp0[1] = storm.m_5446_();
                MutableComponent component = Component.m_237110_("commands.witherstormmod.setconsumed.success", tmp0);
                source.m_288197_(SetConsumedEntitiesCommand::lambda$setConsumedEntities$1 /* captured: component */, true);
            } else {
                MutableComponent component = Component.m_237115_("commands.witherstormmod.entity.arg.invalid");
                source.m_81352_(component);
            }
        }
        return consumedAmount;
    }
}
