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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModDamageTypes;

public class DoDeathSequenceCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> doDeathSequence = (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("witherstormmod").requires(DoDeathSequenceCommand::lambda$register$0)).then(Commands.m_82127_("kill").then(Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).executes(DoDeathSequenceCommand::doDeathSequence)));
        dispatcher.register(doDeathSequence);
    }

    private static int doDeathSequence(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        int phase = 0;
        if (entity != null) {
            if (entity instanceof WitherStormEntity) {
                WitherStormEntity storm = (WitherStormEntity)entity;
                phase = storm.getPhase();
                ServerPlayer player = source.m_230896_();
                if (player != null) {
                    storm.m_6469_((DamageSource)WitherStormModDamageTypes.playerAttackWitherStorm(player), 3.4028235e38f);
                } else {
                    storm.m_6469_((DamageSource)storm.m_269291_().m_269341_(), 3.4028235e38f);
                }
            } else {
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
            }
        }
        return phase;
    }
}
