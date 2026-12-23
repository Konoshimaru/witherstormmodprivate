/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.Ticket;
import net.minecraft.util.SortedArraySet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import nonamecrackers2.witherstormmod.common.capability.WitherStormModChunkLoader;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;
import nonamecrackers2.witherstormmod.mixin.MixinDistanceManager;
import nonamecrackers2.witherstormmod.mixin.MixinServerChunkCache;

public class ChunkLoaderCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> setPhaseCommand = (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("witherstormmod").requires(ChunkLoaderCommands::lambda$register$0)).then(((LiteralArgumentBuilder)Commands.m_82127_("chunkLoader").then(((LiteralArgumentBuilder)Commands.m_82127_("get").then(Commands.m_82129_("storm", EntityArgument.m_91449_()).executes(ChunkLoaderCommands::lambda$register$1))).executes(ChunkLoaderCommands::lambda$register$2))).then(Commands.m_82127_("refresh").executes(ChunkLoaderCommands::refresh)));
        dispatcher.register(setPhaseCommand);
    }

    private static int get(CommandContext<CommandSourceStack> context, boolean hasStorm) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        WitherStormModChunkLoader loader = (WitherStormModChunkLoader)source.m_81372_().getCapability(WitherStormModCapabilities.CHUNK_LOADER).orElse(null);
        if (loader != null) {
            if (!(hasStorm)) {
                Map<UUID, WitherStormModChunkLoader.Instance> instances = (Map<UUID, WitherStormModChunkLoader.Instance>)(Map)loader.getInstances();
                int totalChunkLoaders = 0;
                Iterator var6 = instances.entrySet().iterator();
                while (true) {
                    if (!var6.hasNext()) break;
                    Map.Entry<UUID, WitherStormModChunkLoader.Instance> entry = (Map.Entry<UUID, WitherStormModChunkLoader.Instance>)(Map.Entry)(Map.Entry)var6.next();
                    WitherStormModChunkLoader.Instance instance = (WitherStormModChunkLoader.Instance)entry.getValue();
                    totalChunkLoaders++;
                    ChunkPos pos = instance.getPos();
                    source.m_288197_(ChunkLoaderCommands::lambda$get$6 /* captured: entry, pos, instance */, false);
                }
                Object[] tmp0 = new Object[1];
                tmp0[0] = totalChunkLoaders;
                Component text = Component.m_237110_("commands.witherstormmod.chunkloader.get", tmp0).m_130940_(ChatFormatting.YELLOW);
                source.m_288197_(ChunkLoaderCommands::lambda$get$7 /* captured: text */, false);
                List<Ticket<?>> tickets = (List)((Long2ObjectOpenHashMap<SortedArraySet<Ticket<?>>>)(Long2ObjectOpenHashMap)ChunkLoaderCommands.getTickets(source.m_81372_())).values().stream().flatMap(Collection::stream).filter(ChunkLoaderCommands::lambda$get$8).collect(Collectors.toList());
                source.m_288197_(ChunkLoaderCommands::lambda$get$9 /* captured: tickets, source */, hasStorm);
                return totalChunkLoaders;
            }
            Entity entity = EntityArgument.m_91452_(context, "storm");
            if (entity instanceof WitherStormEntity) {
                WitherStormEntity storm = (WitherStormEntity)entity;
                WitherStormModChunkLoader.Instance instance = loader.getInstance(storm.m_20148_());
                if (instance != null) {
                    source.m_288197_(ChunkLoaderCommands::lambda$get$3 /* captured: storm, instance */, false);
                    List<Ticket<?>> tickets = (List)((SortedArraySet)((Long2ObjectOpenHashMap<SortedArraySet<Ticket<?>>>)(Long2ObjectOpenHashMap)ChunkLoaderCommands.getTickets(source.m_81372_())).get(storm.m_146902_().m_45588_())).stream().filter(ChunkLoaderCommands::lambda$get$4).collect(Collectors.toList());
                    source.m_288197_(ChunkLoaderCommands::lambda$get$5 /* captured: tickets, entity */, hasStorm);
                    return instance.getRadius();
                }
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.chunkloader.none"));
            } else {
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
            }
        }
        return 0;
    }

    private static int refresh(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        WitherStormModChunkLoader loader = (WitherStormModChunkLoader)source.m_81372_().getCapability(WitherStormModCapabilities.CHUNK_LOADER).orElse(null);
        if (loader != null) {
            loader.refreshAllLoaders();
            source.m_288197_(ChunkLoaderCommands::lambda$refresh$10, true);
        }
        return 0;
    }

    private static Long2ObjectOpenHashMap<SortedArraySet<Ticket<?>>> getTickets(ServerLevel level) {
        MixinServerChunkCache cache = (MixinServerChunkCache)level.m_7726_();
        MixinDistanceManager manager = (MixinDistanceManager)cache.getDistanceManager();
        return (Long2ObjectOpenHashMap<SortedArraySet<Ticket<?>>>)(Long2ObjectOpenHashMap)manager.getTickets();
    }
}
