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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.util.EvolutionProfiler;

public class SetPhaseCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> setPhaseCommand = (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("witherstormmod").requires(SetPhaseCommand::lambda$register$0)).then(Commands.m_82127_("phase").then(Commands.m_82127_("set").then(Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).then(Commands.m_82129_("phase", DoubleArgumentType.doubleArg(0.0)).executes(SetPhaseCommand::setPhase)))));
        dispatcher.register(setPhaseCommand);
    }

    private static int setPhase(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        double phase = DoubleArgumentType.getDouble(context, "phase");
        if (entity != null) {
            if (entity instanceof WitherStormEntity) {
                WitherStormEntity storm = (WitherStormEntity)entity;
                boolean setPhase = false;
                if (phase == 4.5) {
                    setPhase = storm.setPhase(4);
                    if (setPhase) {
                        storm.setConsumedEntities(storm.getSubPhaseRequirement(4) + 1);
                    }
                } else {
                    if (phase == 5.25) {
                        setPhase = storm.setPhase(5);
                        if (setPhase) {
                            storm.setConsumedEntities(storm.getSubPhaseRequirement(5) + 1);
                        }
                    } else {
                        if (phase == 5.5) {
                            setPhase = storm.setPhase(5);
                            if (setPhase) {
                                storm.setConsumedEntities(storm.getConsumptionAmountForPhase(5) + 1);
                            }
                        } else {
                            if (phase == 6.5) {
                                setPhase = storm.setPhase(6);
                                if (setPhase) {
                                    storm.setConsumedEntities(storm.getSubPhaseRequirement(6) + 1);
                                }
                            } else {
                                if (phase == 7.5) {
                                    setPhase = storm.setPhase(7);
                                    if (setPhase) {
                                        storm.setConsumedEntities(storm.getConsumptionAmountForPhase(7) + 1);
                                    }
                                } else {
                                    int intPhase = Mth.m_14107_(phase);
                                    setPhase = storm.setPhase(intPhase);
                                }
                            }
                        }
                    }
                }
                if (!setPhase) {
                    Object[] tmp0 = new Object[2];
                    tmp0[0] = phase;
                    tmp0[1] = storm.m_5446_();
                    MutableComponent component = Component.m_237110_("commands.witherstormmod.setphase.invalid", tmp0);
                    source.m_81352_(component);
                } else {
                    Object[] tmp0 = new Object[2];
                    tmp0[0] = phase;
                    tmp0[1] = storm.m_5446_();
                    MutableComponent component = Component.m_237110_("commands.witherstormmod.setphase.success", tmp0);
                    source.m_288197_(SetPhaseCommand::lambda$setPhase$1 /* captured: component */, true);
                    EvolutionProfiler profiler = storm.getEvolutionProfiler();
                    if (profiler.isProfiling()) {
                        profiler.begin();
                    }
                }
            } else {
                MutableComponent component = Component.m_237115_("commands.witherstormmod.entity.arg.invalid");
                source.m_81352_(component);
            }
        }
        return 0;
    }
}
