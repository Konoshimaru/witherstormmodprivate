/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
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

public class PhaseCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> setPhaseCommand = (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("witherstormmod").requires(PhaseCommands::lambda$register$0)).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("phase").then(Commands.m_82127_("set").then(Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).then(Commands.m_82129_("phase", DoubleArgumentType.doubleArg(0.0)).executes(PhaseCommands::setPhase))))).then(Commands.m_82127_("get").then(Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).executes(PhaseCommands::getPhase)))).then(Commands.m_82127_("evolve").then(((RequiredArgumentBuilder)Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).executes(PhaseCommands::lambda$register$1)).then(Commands.m_82127_("force").executes(PhaseCommands::lambda$register$2)))));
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
                if (phase >= 1.1 && phase < 1.2) {
                    setPhase = storm.setPhase(1, storm.adjustAmountForEvolutionSpeed(150));
                } else {
                    if (phase >= 1.2 && phase < 2.0) {
                        setPhase = storm.setPhase(1, storm.adjustAmountForEvolutionSpeed(250));
                    } else {
                        if (phase >= 2.1 && phase < 3.0) {
                            setPhase = storm.setPhase(2, storm.adjustAmountForEvolutionSpeed(800));
                        } else {
                            if (phase >= 3.1 && phase < 3.2) {
                                setPhase = storm.setPhase(3, storm.adjustAmountForEvolutionSpeed(2350));
                            } else {
                                if (phase >= 3.2 && phase < 4.0) {
                                    setPhase = storm.setPhase(3, storm.adjustAmountForEvolutionSpeed(3500));
                                } else {
                                    if (phase >= 4.5 && phase < 5.0) {
                                        setPhase = storm.setPhase(4, storm.getSubPhaseRequirement(4) + 1);
                                    } else {
                                        if (phase >= 5.25 && phase < 5.5) {
                                            setPhase = storm.setPhase(5, storm.getSubPhaseRequirement(5) + 1);
                                        } else {
                                            if (phase >= 5.5 && phase < 6.0) {
                                                setPhase = storm.setPhase(5, storm.getConsumptionAmountForPhase(5) + 1);
                                            } else {
                                                if (phase >= 6.5 && phase < 7.0) {
                                                    setPhase = storm.setPhase(6, storm.getSubPhaseRequirement(6) + 1);
                                                } else {
                                                    if (phase >= 7.5) {
                                                        setPhase = storm.setPhase(7, storm.getConsumptionAmountForPhase(7) + 1);
                                                    } else {
                                                        setPhase = storm.setPhase(Mth.m_14107_(phase));
                                                    }
                                                }
                                            }
                                        }
                                    }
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
                    source.m_288197_(PhaseCommands::lambda$setPhase$3 /* captured: phase, storm */, true);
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

    private static int getPhase(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        int phase = -1;
        if (entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            phase = storm.getPhase();
            source.m_288197_(PhaseCommands::lambda$getPhase$4 /* captured: storm */, false);
        } else {
            source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
        }
        return phase;
    }

    private static int evolve(CommandContext<CommandSourceStack> context, boolean force) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        int phase = 0;
        if (entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            if (storm.evolve(force)) {
                source.m_288197_(PhaseCommands::lambda$evolve$5 /* captured: storm */, true);
            } else {
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.evolve.fail"));
            }
            phase = storm.getPhase();
        } else {
            source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
        }
        return phase;
    }
}
