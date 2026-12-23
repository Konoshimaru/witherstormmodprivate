/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import nonamecrackers2.witherstormmod.common.capability.WitherSicknessTracker;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModEntityTags;

public class StartCureCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> setPhaseCommand = (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("witherstormmod").requires(StartCureCommand::lambda$register$0)).then(Commands.m_82127_("sickness").then(Commands.m_82127_("cure").then(Commands.m_82129_("entity", EntityArgument.m_91449_()).executes(StartCureCommand::startCure))));
        dispatcher.register(setPhaseCommand);
    }

    private static int startCure(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "entity");
        int timeTillCured = 0;
        if (entity != null) {
            if (entity instanceof LivingEntity) {
                LivingEntity living = (LivingEntity)entity;
                if (!living.m_6095_().m_204039_(WitherStormModEntityTags.WITHER_SICKNESS_IMMUNE)) {
                    Optional<WitherSicknessTracker> optional = (Optional<WitherSicknessTracker>)(Optional)living.getCapability(WitherStormModCapabilities.WITHER_SICKNESS_TRACKER).resolve();
                    if (optional.isPresent()) {
                        WitherSicknessTracker tracker = (WitherSicknessTracker)optional.get();
                        timeTillCured = tracker.getCureDelay();
                        if (!tracker.isBeingCured()) {
                            if (tracker.isInfected()) {
                                Object[] tmp0 = new Object[1];
                                tmp0[0] = living.m_5446_();
                                MutableComponent component = Component.m_237110_("commands.witherstormmod.sickness.startCure", tmp0);
                                source.m_288197_(StartCureCommand::lambda$startCure$1 /* captured: component */, true);
                                tracker.beginCure();
                            } else {
                                MutableComponent component = Component.m_237115_("commands.witherstormmod.sickness.cureNotInfected");
                                source.m_81352_(component);
                            }
                        } else {
                            Object[] tmp0 = new Object[1];
                            tmp0[0] = living.m_5446_();
                            MutableComponent component = Component.m_237110_("commands.witherstormmod.sickness.alreadyBeingCured", tmp0);
                            source.m_81352_(component);
                        }
                    }
                } else {
                    Object[] tmp0 = new Object[1];
                    tmp0[0] = entity.m_5446_();
                    MutableComponent component = Component.m_237110_("commands.witherstormmod.sickness.immune", tmp0);
                    source.m_81352_(component);
                }
            } else {
                MutableComponent component = Component.m_237115_("commands.witherstormmod.entity.arg.notLiving");
                source.m_81352_(component);
            }
        }
        return timeTillCured;
    }
}
