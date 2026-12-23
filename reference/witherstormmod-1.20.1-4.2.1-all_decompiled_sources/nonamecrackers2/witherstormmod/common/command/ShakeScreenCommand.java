/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.packet.ShakeScreenMessage;

public class ShakeScreenCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> setPhaseCommand = (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("witherstormmod").requires(ShakeScreenCommand::lambda$register$0)).then(Commands.m_82127_("screenShake").then(Commands.m_82129_("players", EntityArgument.m_91470_()).then(Commands.m_82129_("time", TimeArgument.m_113037_()).then(Commands.m_82129_("strength", FloatArgumentType.floatArg(0f)).executes(ShakeScreenCommand::shakeScreen)))));
        dispatcher.register(setPhaseCommand);
    }

    private static int shakeScreen(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack stack = (CommandSourceStack)context.getSource();
        Collection<ServerPlayer> players = (Collection<ServerPlayer>)(Collection)EntityArgument.m_91477_(context, "players");
        int time = IntegerArgumentType.getInteger(context, "time");
        if (time > 1200) {
            stack.m_81352_((Component)Component.m_237115_("commands.witherstormmod.screenShake.fail"));
            return -1;
        }
        float strength = FloatArgumentType.getFloat(context, "strength");
        Iterator var5 = players.iterator();
        while (true) {
            if (!var5.hasNext()) break;
            ServerPlayer player = (ServerPlayer)var5.next();
            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.PLAYER.with(ShakeScreenCommand::lambda$shakeScreen$1 /* captured: player */), new ShakeScreenMessage((float)time, strength));
        }
        stack.m_288197_(ShakeScreenCommand::lambda$shakeScreen$2 /* captured: players */, true);
        return players.size();
    }
}
