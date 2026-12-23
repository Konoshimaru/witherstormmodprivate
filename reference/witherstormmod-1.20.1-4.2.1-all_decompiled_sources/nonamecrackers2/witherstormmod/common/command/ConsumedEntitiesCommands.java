/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public class ConsumedEntitiesCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> setPhaseCommand = (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("witherstormmod").requires(ConsumedEntitiesCommands::lambda$register$0)).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("consumedEntities").then(Commands.m_82127_("set").then(((RequiredArgumentBuilder)Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).then(Commands.m_82129_("amount", IntegerArgumentType.integer(0)).executes(ConsumedEntitiesCommands::lambda$register$1))).then(Commands.m_82127_("blackhole").executes(ConsumedEntitiesCommands::lambda$register$2))))).then(Commands.m_82127_("get").then(Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).executes(ConsumedEntitiesCommands::getConsumedEntities)))).then(Commands.m_82127_("lock").then(Commands.m_82129_("witherstorm", EntityArgument.m_91460_()).executes(ConsumedEntitiesCommands::lockWitherStorm)))).then(Commands.m_82127_("unlock").then(Commands.m_82129_("witherstorm", EntityArgument.m_91460_()).executes(ConsumedEntitiesCommands::unlockWitherStorm))));
        dispatcher.register(setPhaseCommand);
    }

    private static int setConsumedEntities(CommandContext<CommandSourceStack> context, int consumedAmount) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        if (entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            storm.setConsumedEntities(consumedAmount);
            storm.checkConsumptionAmount();
            source.m_288197_(ConsumedEntitiesCommands::lambda$setConsumedEntities$3 /* captured: consumedAmount, storm */, true);
        } else {
            MutableComponent component = Component.m_237115_("commands.witherstormmod.entity.arg.invalid");
            source.m_81352_(component);
        }
        return consumedAmount;
    }

    private static int getConsumedEntities(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        int consumedAmount = 0;
        if (entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            consumedAmount = storm.getConsumedEntities();
            source.m_288197_(ConsumedEntitiesCommands::lambda$getConsumedEntities$4 /* captured: storm */, false);
        } else {
            source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
        }
        return consumedAmount;
    }

    private static int lockWitherStorm(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        if (entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            if (!storm.isConsumptionLocked()) {
                storm.makeConsumptionLocked(true);
                source.m_288197_(ConsumedEntitiesCommands::lambda$lockWitherStorm$5 /* captured: storm */, true);
            } else {
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.lock.fail"));
            }
        } else {
            source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
        }
        return 0;
    }

    private static int unlockWitherStorm(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        if (entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            if (storm.isConsumptionLocked()) {
                storm.makeConsumptionLocked(false);
                source.m_288197_(ConsumedEntitiesCommands::lambda$unlockWitherStorm$6 /* captured: storm */, true);
            } else {
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.unlock.fail"));
            }
        } else {
            source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
        }
        return 0;
    }
}
