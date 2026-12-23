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
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

public class CreateClusterCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> createClusterCommand = (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("witherstormmod").requires(CreateClusterCommand::lambda$register$0)).then(Commands.m_82127_("cluster").then(((LiteralArgumentBuilder)Commands.m_82127_("create").then(Commands.m_82129_("start", BlockPosArgument.m_118239_()).then(Commands.m_82129_("end", BlockPosArgument.m_118239_()).then(((RequiredArgumentBuilder)Commands.m_82129_("time", IntegerArgumentType.integer(0)).then(((RequiredArgumentBuilder)Commands.m_82129_("data", CompoundTagArgument.m_87657_()).then(Commands.m_82129_("storm", EntityArgument.m_91449_()).executes(CreateClusterCommand::lambda$register$1))).executes(CreateClusterCommand::lambda$register$2))).executes(CreateClusterCommand::lambda$register$3))))).then(Commands.m_82129_("pos", BlockPosArgument.m_118239_()).then(Commands.m_82129_("radius", IntegerArgumentType.integer(0)).then(((RequiredArgumentBuilder)Commands.m_82129_("time", IntegerArgumentType.integer(0)).then(((RequiredArgumentBuilder)Commands.m_82129_("data", CompoundTagArgument.m_87657_()).then(Commands.m_82129_("storm", EntityArgument.m_91449_()).executes(CreateClusterCommand::lambda$register$4))).executes(CreateClusterCommand::lambda$register$5))).executes(CreateClusterCommand::lambda$register$6))))));
        dispatcher.register(createClusterCommand);
    }

    private static int createCluster(CommandContext<CommandSourceStack> context, @Nullable Entity entity, @Nullable CompoundTag tag) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Level world = source.m_81372_();
        BlockPos pos = BlockPosArgument.m_118242_(context, "pos");
        int radius = IntegerArgumentType.getInteger(context, "radius");
        int time = IntegerArgumentType.getInteger(context, "time");
        BlockClusterEntity cluster = (BlockClusterEntity)((EntityType)WitherStormModEntityTypes.BLOCK_CLUSTER.get()).m_20615_(world);
        if (entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            cluster.m_20242_(true);
            cluster.setPhysics(false);
            storm.getTrackedEntities().trackEntityToConsume(cluster);
        } else {
            if (entity != null) {
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
                return 0;
            }
        }
        if (tag != null) {
            cluster.m_20258_(tag);
        }
        cluster.populateWithRadius(pos, (float)radius, CreateClusterCommand::lambda$createCluster$7);
        cluster.setTime(time);
        world.m_7967_(cluster);
        return cluster.getSize();
    }

    private static int createClusterFill(CommandContext<CommandSourceStack> context, @Nullable Entity entity, @Nullable CompoundTag tag) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Level world = source.m_81372_();
        BlockPos start = BlockPosArgument.m_118242_(context, "start");
        BlockPos end = BlockPosArgument.m_118242_(context, "end");
        int time = IntegerArgumentType.getInteger(context, "time");
        BlockClusterEntity cluster = (BlockClusterEntity)((EntityType)WitherStormModEntityTypes.BLOCK_CLUSTER.get()).m_20615_(world);
        if (entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            cluster.m_20242_(true);
            cluster.setPhysics(false);
            storm.getTrackedEntities().trackEntityToConsume(cluster);
        } else {
            if (entity != null) {
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
                return 0;
            }
        }
        if (tag != null) {
            cluster.m_20258_(tag);
        }
        cluster.populate(start, end, CreateClusterCommand::lambda$createClusterFill$8);
        cluster.setTime(time);
        world.m_7967_(cluster);
        return cluster.getSize();
    }
}
