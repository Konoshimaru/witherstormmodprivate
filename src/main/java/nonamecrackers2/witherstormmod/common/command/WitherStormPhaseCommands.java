package nonamecrackers2.witherstormmod.common.command;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.network.ShakeScreenPayload;

/** The original phase, consumedEntities and screenShake commands. */
@EventBusSubscriber(modid = "witherstormmod")
public final class WitherStormPhaseCommands {
   private WitherStormPhaseCommands() {
   }

   @SubscribeEvent
   public static void register(RegisterCommandsEvent event) {
      var root = Commands.literal("witherstormmod").requires(source -> source.hasPermission(2));
      root.then(Commands.literal("phase")
         .then(Commands.literal("set").then(Commands.argument("witherstorm", EntityArgument.entity())
            .then(Commands.argument("phase", DoubleArgumentType.doubleArg(0.0)).executes(WitherStormPhaseCommands::setPhase))))
         .then(Commands.literal("get").then(Commands.argument("witherstorm", EntityArgument.entity())
            .executes(WitherStormPhaseCommands::getPhase)))
         .then(Commands.literal("evolve").then(Commands.argument("witherstorm", EntityArgument.entity())
            .executes(context -> evolve(context, false))
            .then(Commands.literal("force").executes(context -> evolve(context, true))))));
      root.then(Commands.literal("consumedEntities")
         .then(Commands.literal("set").then(Commands.argument("witherstorm", EntityArgument.entity())
            .then(Commands.argument("amount", IntegerArgumentType.integer(0))
               .executes(context -> setConsumed(context, IntegerArgumentType.getInteger(context, "amount"))))
            .then(Commands.literal("blackhole").executes(context -> setConsumed(context, 16000)))))
         .then(Commands.literal("get").then(Commands.argument("witherstorm", EntityArgument.entity())
            .executes(WitherStormPhaseCommands::getConsumed)))
         .then(Commands.literal("lock").then(Commands.argument("witherstorm", EntityArgument.entity())
            .executes(context -> lock(context, true))))
         .then(Commands.literal("unlock").then(Commands.argument("witherstorm", EntityArgument.entity())
            .executes(context -> lock(context, false)))));
      root.then(Commands.literal("screenShake").then(Commands.argument("players", EntityArgument.players())
         .then(Commands.argument("time", TimeArgument.time())
            .then(Commands.argument("strength", FloatArgumentType.floatArg(0.0F)).executes(WitherStormPhaseCommands::shake)))));
      event.getDispatcher().register(root);
   }

   private static WitherStormEntity storm(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      if (EntityArgument.getEntity(context, "witherstorm") instanceof WitherStormEntity storm) return storm;
      context.getSource().sendFailure(Component.translatable("commands.witherstormmod.entity.arg.invalid"));
      return null;
   }

   private static int setPhase(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      WitherStormEntity storm = storm(context);
      if (storm == null) return 0;
      double phase = DoubleArgumentType.getDouble(context, "phase");
      int whole = Mth.floor(phase);
      int consumed = -1;
      if (phase >= 1.1 && phase < 1.2) consumed = storm.adjustAmountForEvolutionSpeed(150);
      else if (phase >= 1.2 && phase < 2.0) consumed = storm.adjustAmountForEvolutionSpeed(250);
      else if (phase >= 2.1 && phase < 3.0) consumed = storm.adjustAmountForEvolutionSpeed(800);
      else if (phase >= 3.1 && phase < 3.2) consumed = storm.adjustAmountForEvolutionSpeed(2350);
      else if (phase >= 3.2 && phase < 4.0) consumed = storm.adjustAmountForEvolutionSpeed(3500);
      else if (phase >= 4.5 && phase < 5.0) consumed = WitherStormEntity.getSubPhaseRequirement(4) + 1;
      else if (phase >= 5.25 && phase < 5.5) consumed = WitherStormEntity.getSubPhaseRequirement(5) + 1;
      else if (phase >= 5.5 && phase < 6.0) consumed = storm.getRequirement(5) + 1;
      else if (phase >= 6.5 && phase < 7.0) consumed = WitherStormEntity.getSubPhaseRequirement(6) + 1;
      else if (phase >= 7.5) {
         whole = 7;
         consumed = storm.getRequirement(7) + 1;
      }
      // setPhase ignores phases out of range, so compare to see whether it was accepted.
      storm.setPhase(whole);
      if (storm.getPhase() != whole) {
         context.getSource().sendFailure(Component.translatable("commands.witherstormmod.setphase.invalid", phase, storm.getDisplayName()));
         return 0;
      }
      if (consumed >= 0) storm.setConsumedEntities(consumed);
      context.getSource().sendSuccess(() -> Component.translatable("commands.witherstormmod.setphase.success", phase, storm.getDisplayName()), true);
      return 1;
   }

   private static int getPhase(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      WitherStormEntity storm = storm(context);
      if (storm == null) return -1;
      context.getSource().sendSuccess(() -> Component.translatable("commands.witherstormmod.getphase.result", storm.getDisplayName(), storm.getPhase()), false);
      return storm.getPhase();
   }

   private static int evolve(CommandContext<CommandSourceStack> context, boolean force) throws CommandSyntaxException {
      WitherStormEntity storm = storm(context);
      if (storm == null) return 0;
      // The original only refuses an unforced evolve at phase 5 (and at the last phase).
      if ((force || storm.getPhase() != 5) && storm.evolve()) {
         context.getSource().sendSuccess(() -> Component.translatable("commands.witherstormmod.evolve.success", storm.getDisplayName(), storm.getPhase()), true);
      } else {
         context.getSource().sendFailure(Component.translatable("commands.witherstormmod.evolve.fail"));
      }
      return storm.getPhase();
   }

   private static int setConsumed(CommandContext<CommandSourceStack> context, int amount) throws CommandSyntaxException {
      WitherStormEntity storm = storm(context);
      if (storm == null) return 0;
      storm.setConsumedEntities(amount);
      context.getSource().sendSuccess(() -> Component.translatable("commands.witherstormmod.setconsumed.success", amount, storm.getDisplayName()), true);
      return amount;
   }

   private static int getConsumed(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      WitherStormEntity storm = storm(context);
      if (storm == null) return 0;
      context.getSource().sendSuccess(() -> Component.translatable("commands.witherstormmod.getconsumed.result",
         storm.getDisplayName(), storm.getConsumedEntities(), storm.getRequirement(storm.getPhase())), false);
      return storm.getConsumedEntities();
   }

   private static int lock(CommandContext<CommandSourceStack> context, boolean locked) throws CommandSyntaxException {
      WitherStormEntity storm = storm(context);
      if (storm == null) return 0;
      String key = "commands.witherstormmod." + (locked ? "lock" : "unlock");
      if (storm.isConsumptionLocked() == locked) {
         context.getSource().sendFailure(Component.translatable(key + ".fail"));
         return 0;
      }
      storm.makeConsumptionLocked(locked);
      context.getSource().sendSuccess(() -> Component.translatable(key + ".success", storm.getDisplayName()), true);
      return 1;
   }

   private static int shake(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      var players = EntityArgument.getPlayers(context, "players");
      int time = IntegerArgumentType.getInteger(context, "time");
      if (time > 1200) {
         context.getSource().sendFailure(Component.translatable("commands.witherstormmod.screenShake.fail"));
         return 0;
      }
      float strength = FloatArgumentType.getFloat(context, "strength");
      for (ServerPlayer player : players) {
         PacketDistributor.sendToPlayer(player, new ShakeScreenPayload(time, strength));
      }
      context.getSource().sendSuccess(() -> Component.translatable("commands.witherstormmod.screenShake.success", players.size()), true);
      return players.size();
   }
}
