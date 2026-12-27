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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.capability.WitherStormBowelsManager;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;

public class BowelsCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> setPhaseCommand = (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("witherstormmod").requires(BowelsCommands::lambda$register$0)).then(((LiteralArgumentBuilder)Commands.m_82127_("bowels").then(Commands.m_82129_("entity", EntityArgument.m_91449_()).then(Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).executes(BowelsCommands::enterStorm)))).then(Commands.m_82127_("new").then(Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).executes(BowelsCommands::newBowels))));
        dispatcher.register(setPhaseCommand);
    }

    private static int enterStorm(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity enteringEntity = EntityArgument.m_91452_(context, "entity");
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        int phase = 0;
        if (entity != null) {
            if (entity instanceof WitherStormEntity) {
                WitherStormEntity storm = (WitherStormEntity)entity;
                phase = storm.getPhase();
                if (!enteringEntity.m_9236_().m_46472_().m_135782_().equals(WitherStormMod.bowelsLocation())) {
                    WitherStormBowelsManager.BowelsEnterStatus flag = WitherStormBowelsManager.enter((ServerLevel)storm.m_9236_(), storm, enteringEntity);
                    switch (BowelsCommands.1.$SwitchMap$nonamecrackers2$witherstormmod$common$capability$WitherStormBowelsManager$BowelsEnterStatus[flag.ordinal()]) {
                        case 1:
                            source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.enterBowels.failure.cannotChangeDim"));
                        case 2:
                            Object[] tmp0 = new Object[1];
                            tmp0[0] = storm.m_5446_();
                            source.m_81352_((Component)Component.m_237110_("commands.witherstormmod.enterBowels.failure", tmp0));
                        default:
                    }
                } else {
                    source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.enterBowels.dim.invalid"));
                }
            } else {
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
            }
        }
        return phase;
    }

    private static int newBowels(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        ServerLevel world = source.m_81372_();
        int phase = 0;
        if (entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            phase = storm.getPhase();
            ServerLevel bowels = WitherStormMod.bowels(world);
            bowels.getCapability(WitherStormModCapabilities.BOWELS_MANAGER).ifPresent(BowelsCommands::lambda$newBowels$2 /* captured: storm, source */);
        } else {
            source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
        }
        return phase;
    }
}
