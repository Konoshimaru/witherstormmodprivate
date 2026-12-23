package nonamecrackers2.witherstormmod.common.command;

import java.util.Set;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import nonamecrackers2.witherstormmod.WitherStormMod;

/**
 * Safe, explicit travel commands for entering and leaving the Bowels dimension.
 * The return location is stored in the player's persistent data, so it survives
 * dimension changes and server restarts.
 */
@Mod.EventBusSubscriber(modid = WitherStormMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BowelsTravelCommands {
    private static final ResourceKey<Level> BOWELS =
        ResourceKey.create(Registries.DIMENSION, new ResourceLocation(WitherStormMod.MODID, "bowels"));
    private static final String RETURN_DATA = WitherStormMod.MODID + ":bowels_return";

    private BowelsTravelCommands() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("bowels")
            .then(Commands.literal("enter").executes(context -> enter(context.getSource().getPlayerOrException())))
            .then(Commands.literal("return").executes(context -> returnFromBowels(context.getSource().getPlayerOrException()))));
    }

    private static int enter(ServerPlayer player) {
        if (player.level().dimension().equals(BOWELS)) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("You are already in the Bowels."));
            return 0;
        }

        MinecraftServer server = player.getServer();
        if (server == null) {
            return 0;
        }
        ServerLevel destination = server.getLevel(BOWELS);
        if (destination == null) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("The Bowels dimension is not available on this server."));
            return 0;
        }

        CompoundTag back = new CompoundTag();
        back.putString("dimension", player.level().dimension().location().toString());
        back.putDouble("x", player.getX());
        back.putDouble("y", player.getY());
        back.putDouble("z", player.getZ());
        back.putFloat("yaw", player.getYRot());
        back.putFloat("pitch", player.getXRot());
        player.getPersistentData().put(RETURN_DATA, back);

        BlockPos spawn = destination.getSharedSpawnPos();
        int y = destination.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn.getX(), spawn.getZ());
        player.teleportTo(destination, spawn.getX() + 0.5D, y, spawn.getZ() + 0.5D,
            Set.of(), player.getYRot(), player.getXRot());
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("You entered the Bowels. Use /bowels return to go back."));
        return Command.SINGLE_SUCCESS;
    }

    private static int returnFromBowels(ServerPlayer player) {
        CompoundTag back = player.getPersistentData().getCompound(RETURN_DATA);
        if (back.isEmpty() || !back.contains("dimension")) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("No saved return location was found. Use /bowels enter first."));
            return 0;
        }

        ResourceLocation location = ResourceLocation.tryParse(back.getString("dimension"));
        if (location == null) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Your saved return dimension is invalid."));
            return 0;
        }

        MinecraftServer server = player.getServer();
        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, location);
        ServerLevel destination = server == null ? null : server.getLevel(key);
        if (destination == null) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Your saved return dimension is not loaded."));
            return 0;
        }

        player.getPersistentData().remove(RETURN_DATA);
        player.teleportTo(destination, back.getDouble("x"), back.getDouble("y"), back.getDouble("z"),
            Set.of(), back.getFloat("yaw"), back.getFloat("pitch"));
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("You returned to your saved location."));
        return Command.SINGLE_SUCCESS;
    }
}
