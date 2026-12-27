/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.ultimatetarget.UltimateTargetManager;

public class UltimateTargetCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> setPhaseCommand = (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("witherstormmod").requires(UltimateTargetCommands::lambda$register$0)).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("ultimateTarget").then(Commands.m_82127_("set").then(((RequiredArgumentBuilder)Commands.m_82129_("storm", EntityArgument.m_91449_()).then(Commands.m_82129_("entity", EntityArgument.m_91449_()).executes(UltimateTargetCommands::setUltimateTarget))).then(Commands.m_82129_("pos", BlockPosArgument.m_118239_()).executes(UltimateTargetCommands::setPos))))).then(((LiteralArgumentBuilder)Commands.m_82127_("get").then(Commands.m_82127_("pos").then(Commands.m_82129_("storm", EntityArgument.m_91449_()).executes(UltimateTargetCommands::getPos)))).then(Commands.m_82127_("entity").then(Commands.m_82129_("storm", EntityArgument.m_91449_()).executes(UltimateTargetCommands::getUltimateTarget))))).then(Commands.m_82127_("clear").then(((RequiredArgumentBuilder)Commands.m_82129_("storm", EntityArgument.m_91449_()).then(Commands.m_82127_("entity").executes(UltimateTargetCommands::clearUltimateTarget))).then(Commands.m_82127_("pos").executes(UltimateTargetCommands::clearPos))))).then(((LiteralArgumentBuilder)Commands.m_82127_("distractions").then(Commands.m_82127_("makeDistracted").then(Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).executes(UltimateTargetCommands::makeUltimateTargetDistracted)))).then(Commands.m_82127_("makeFocused").then(Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).executes(UltimateTargetCommands::makeUltimateTargetFocused))))).then(((LiteralArgumentBuilder)Commands.m_82127_("chase").then(Commands.m_82127_("begin").then(Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).executes(UltimateTargetCommands::beginChase)))).then(Commands.m_82127_("stop").then(Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).executes(UltimateTargetCommands::stopChase)))));
        dispatcher.register(setPhaseCommand);
    }

    private static int setUltimateTarget(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Entity target;
        block163: {
            CommandSourceStack source;
            block153: {
                block140: {
                    block137: {
                        source = (CommandSourceStack)context.getSource();
                        target = EntityArgument.m_91452_(context, "entity");
                        Entity entity = EntityArgument.m_91452_(context, "storm");
                        if (!(entity instanceof WitherStormEntity)) break block153;
                        WitherStormEntity storm = (WitherStormEntity)entity;
                        if (!(target instanceof LivingEntity)) break block140;
                        if (target.equals(storm)) break block140;
                        if (target instanceof WitherStormSegmentEntity) break block140;
                        UltimateTargetManager manager = (UltimateTargetManager)storm.getUltimateTargetManager().orElse(null);
                        if (manager != null) {
                            block104: {
                                if (!target.m_20148_().equals(manager.getTargetOverride())) break block104;
                                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.ultimateTarget.set.duplicate"));
                                break block137;
                            }
                            manager.setTargetOverride((UUID)target.m_20148_());
                            source.m_288197_(UltimateTargetCommands::lambda$setUltimateTarget$1 /* captured: target */, true);
                        } else {
                            source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.ultimateTarget.invalid"));
                        }
                    }
                    break block163;
                }
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.ultimateTarget.set.entity.invalid"));
                break block163;
            }
            source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
        }
        return target.m_19879_();
    }

    private static int setPos(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        BlockPos pos = BlockPosArgument.m_118242_(context, "pos");
        Entity entity = EntityArgument.m_91452_(context, "storm");
        if (entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            UltimateTargetManager manager = (UltimateTargetManager)storm.getUltimateTargetManager().orElse(null);
            if (manager != null) {
                if (pos.equals(manager.getBlockTargetOverride())) {
                    source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.ultimateTarget.set.duplicate"));
                } else {
                    manager.setBlockTargetOverride(pos);
                    source.m_288197_(UltimateTargetCommands::lambda$setPos$2 /* captured: pos */, true);
                }
            } else {
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.ultimateTarget.invalid"));
            }
        } else {
            source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
        }
        return 0;
    }

    private static int getPos(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "storm");
        if (entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            Vec3 pos = storm.getUltimateTargetPos();
            if (pos != null) {
                source.m_288197_(UltimateTargetCommands::lambda$getPos$3 /* captured: pos, storm */, false);
            } else {
                source.m_288197_(UltimateTargetCommands::lambda$getPos$4 /* captured: storm */, false);
            }
        } else {
            source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
        }
        return 0;
    }

    private static int getUltimateTarget(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "storm");
        if (entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            LivingEntity target = storm.getUltimateTarget();
            if (target != null) {
                source.m_288197_(UltimateTargetCommands::lambda$getUltimateTarget$5 /* captured: target, storm */, false);
            } else {
                source.m_288197_(UltimateTargetCommands::lambda$getUltimateTarget$6 /* captured: storm */, false);
            }
        } else {
            source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
        }
        return 0;
    }

    private static int clearUltimateTarget(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "storm");
        if (entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            UltimateTargetManager manager = (UltimateTargetManager)storm.getUltimateTargetManager().orElse(null);
            if (manager != null) {
                manager.setTargetOverride(null);
                source.m_288197_(UltimateTargetCommands::lambda$clearUltimateTarget$7, true);
            } else {
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.ultimateTarget.invalid"));
            }
        } else {
            source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
        }
        return 0;
    }

    private static int clearPos(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "storm");
        if (entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            UltimateTargetManager manager = (UltimateTargetManager)storm.getUltimateTargetManager().orElse(null);
            if (manager != null) {
                manager.setBlockTargetOverride(null);
                source.m_288197_(UltimateTargetCommands::lambda$clearPos$8, true);
            } else {
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.ultimateTarget.invalid"));
            }
        } else {
            source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
        }
        return 0;
    }

    private static int makeUltimateTargetDistracted(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        int phase = 0;
        if (entity != null) {
            if (entity instanceof WitherStormEntity) {
                WitherStormEntity storm = (WitherStormEntity)entity;
                UltimateTargetManager manager = (UltimateTargetManager)storm.getUltimateTargetManager().orElse(null);
                if (manager != null) {
                    if (!manager.isDistracted()) {
                        manager.makeDistracted(UltimateTargetManager.DistractionReason.FORCED);
                        source.m_288197_(UltimateTargetCommands::lambda$makeUltimateTargetDistracted$9 /* captured: storm */, true);
                    } else {
                        source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.distractions.ultimateTargetDistractions.makeDistracted.fail"));
                    }
                } else {
                    source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.ultimateTarget.invalid"));
                }
                phase = storm.getPhase();
            } else {
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
            }
        }
        return phase;
    }

    private static int makeUltimateTargetFocused(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        int phase = 0;
        if (entity != null) {
            if (entity instanceof WitherStormEntity) {
                WitherStormEntity storm = (WitherStormEntity)entity;
                UltimateTargetManager manager = (UltimateTargetManager)storm.getUltimateTargetManager().orElse(null);
                if (manager != null) {
                    if (manager.isDistracted()) {
                        manager.makeFocused();
                        source.m_288197_(UltimateTargetCommands::lambda$makeUltimateTargetFocused$10 /* captured: storm */, true);
                    } else {
                        source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.distractions.ultimateTargetDistractions.makeFocused.fail"));
                    }
                } else {
                    source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.ultimateTarget.invalid"));
                }
                phase = storm.getPhase();
            } else {
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
            }
        }
        return phase;
    }

    private static int beginChase(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        if (entity != null) {
            if (entity instanceof WitherStormEntity) {
                WitherStormEntity storm = (WitherStormEntity)entity;
                UltimateTargetManager manager = (UltimateTargetManager)storm.getUltimateTargetManager().orElse(null);
                if (manager != null) {
                    if (!manager.isTargetStationary()) {
                        manager.accelerate();
                        source.m_288197_(UltimateTargetCommands::lambda$beginChase$11 /* captured: storm */, true);
                    } else {
                        source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.ultimateTarget.cannotBeginChase"));
                    }
                } else {
                    source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.ultimateTarget.invalid"));
                }
            } else {
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
            }
        }
        return 0;
    }

    private static int stopChase(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        if (entity != null) {
            if (entity instanceof WitherStormEntity) {
                WitherStormEntity storm = (WitherStormEntity)entity;
                UltimateTargetManager manager = (UltimateTargetManager)storm.getUltimateTargetManager().orElse(null);
                if (manager != null) {
                    if (manager.isTargetStationary()) {
                        manager.deaccelerate();
                        source.m_288197_(UltimateTargetCommands::lambda$stopChase$12 /* captured: storm */, true);
                    } else {
                        source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.ultimateTarget.cannotStopChase"));
                    }
                } else {
                    source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.ultimateTarget.invalid"));
                }
            } else {
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
            }
        }
        return 0;
    }
}
