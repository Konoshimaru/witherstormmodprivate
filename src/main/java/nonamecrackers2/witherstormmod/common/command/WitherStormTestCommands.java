package nonamecrackers2.witherstormmod.common.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.phys.AABB;
import nonamecrackers2.witherstormmod.common.CaveRumbles;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.TentacleEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;
import nonamecrackers2.witherstormmod.common.world.BowelsFight;

/*
 * ================================================================================
 *  ADDITION: NOT PART OF THE ORIGINAL WITHER STORM MOD.
 *
 *  Everything under /witherstormmod test exists only to make the port easier to
 *  test. It needs permission level 2. To remove it, delete this file and the
 *  methods marked "ADDITION" in CommandBlockEntity, BowelsBossFight and BowelsFight.
 * ================================================================================
 */
@EventBusSubscriber(modid = "witherstormmod")
public final class WitherStormTestCommands {
   private WitherStormTestCommands() {
   }

   @SubscribeEvent
   public static void register(RegisterCommandsEvent event) {
      var test = Commands.literal("test");
      test.then(Commands.literal("storm").then(Commands.argument("witherstorm", EntityArgument.entity())
         .executes(WitherStormTestCommands::stormInfo)));
      test.then(Commands.literal("rumble").executes(context -> rumble(context, 0.25))
         .then(Commands.argument("intensity", DoubleArgumentType.doubleArg(0.0, 1.0))
            .executes(context -> rumble(context, DoubleArgumentType.getDouble(context, "intensity")))));
      test.then(Commands.literal("fight")
         .then(Commands.literal("info").executes(WitherStormTestCommands::fightInfo))
         .then(Commands.literal("hit").executes(context -> {
            CommandBlockEntity block = nearestBlock(context);
            if (block == null) return 0;
            return block.testFightHit() ? say(context, "The Command Block was hit; the fight moved to the next stage.")
               : say(context, "The Command Block cannot be hit right now.");
         }))
         .then(Commands.literal("symbiont").executes(context -> {
            CommandBlockEntity block = nearestBlock(context);
            if (block == null) return 0;
            block.testSummonSymbiont();
            return say(context, "Summoned the fight's Withered Symbiont.");
         })));
      test.then(Commands.literal("tentacles")
         .then(Commands.literal("swing").executes(context -> tentacles(context, "swing")))
         .then(Commands.literal("awaken").executes(context -> tentacles(context, "awaken")))
         .then(Commands.literal("curl").executes(context -> tentacles(context, "curl")))
         .then(Commands.literal("reset").executes(context -> tentacles(context, "reset"))));
      test.then(Commands.literal("bowels")
         .then(Commands.literal("leave").executes(context -> {
            ServerPlayer player = context.getSource().getPlayerOrException();
            if (player.level().dimension() != BowelsFight.BOWELS) return say(context, "You are not in the Bowels.");
            BowelsFight.leave(player);
            return 1;
         }))
         .then(Commands.literal("resetArena").then(Commands.argument("witherstorm", EntityArgument.entity())
            .executes(context -> {
               if (!(EntityArgument.getEntity(context, "witherstorm") instanceof WitherStormEntity storm)) return 0;
               var bowels = context.getSource().getServer().getLevel(BowelsFight.BOWELS);
               if (bowels == null) return say(context, "The Bowels dimension is not loaded.");
               return BowelsFight.testResetArena(bowels, storm.getUUID())
                  ? say(context, "Arena reset. A missing Command Block is rebuilt a few seconds after you get near it.")
                  : say(context, "That Storm has no prepared arena yet.");
            }))));
      event.getDispatcher().register(Commands.literal("witherstormmod")
         .requires(source -> source.hasPermission(2)).then(test));
   }

   private static int say(CommandContext<CommandSourceStack> context, String message) {
      context.getSource().sendSuccess(() -> Component.literal("[test] " + message), false);
      return 1;
   }

   private static int stormInfo(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      if (!(EntityArgument.getEntity(context, "witherstorm") instanceof WitherStormEntity storm)) {
         return say(context, "That is not a Wither Storm.");
      }
      var level = context.getSource().getLevel();
      int segments = 0;
      for (var entity : level.getAllEntities()) {
         if (entity instanceof WitherStormSegmentEntity segment && segment.getParent() == storm) segments++;
      }
      say(context, "phase " + storm.getPhase() + ", consumed " + storm.getConsumedEntities()
         + ", health " + (int) storm.getHealth() + "/" + (int) storm.getMaxHealth());
      say(context, "position " + storm.blockPosition().toShortString() + ", playing dead " + storm.isDeadOrPlayingDead()
         + ", loaded segments " + segments);
      return say(context, "chunk " + storm.chunkPosition() + " ticking "
         + level.isPositionEntityTicking(storm.blockPosition()));
   }

   private static int rumble(CommandContext<CommandSourceStack> context, double intensity) throws CommandSyntaxException {
      CaveRumbles.rumble(context.getSource().getLevel(), context.getSource().getPlayerOrException(), intensity,
         context.getSource().getLevel().random);
      return say(context, "Cave rumble triggered at intensity " + intensity + ". It can change blocks.");
   }

   private static <T extends net.minecraft.world.entity.Entity> List<T> nearby(CommandContext<CommandSourceStack> context,
         Class<T> type) {
      var position = context.getSource().getPosition();
      return context.getSource().getLevel().getEntitiesOfClass(type, new AABB(position, position).inflate(128.0));
   }

   private static CommandBlockEntity nearestBlock(CommandContext<CommandSourceStack> context) {
      var position = context.getSource().getPosition();
      CommandBlockEntity block = nearby(context, CommandBlockEntity.class).stream()
         .min(Comparator.comparingDouble((CommandBlockEntity found) -> found.distanceToSqr(position))).orElse(null);
      if (block == null) say(context, "No Command Block within 128 blocks.");
      return block;
   }

   private static int fightInfo(CommandContext<CommandSourceStack> context) {
      CommandBlockEntity block = nearestBlock(context);
      if (block == null) return 0;
      return say(context, "state " + block.getState() + ", stage index " + block.getFightPhase() + ", hits " + block.getHits()
         + ", tentacles " + nearby(context, TentacleEntity.class).size() + ", at " + block.blockPosition().toShortString());
   }

   private static int tentacles(CommandContext<CommandSourceStack> context, String action) throws CommandSyntaxException {
      ServerPlayer player = context.getSource().getPlayerOrException();
      List<TentacleEntity> found = nearby(context, TentacleEntity.class);
      for (TentacleEntity tentacle : found) {
         switch (action) {
            case "swing" -> {
               tentacle.setDormant(false);
               tentacle.doSwingAttack(player);
            }
            case "awaken" -> tentacle.awaken();
            case "curl" -> tentacle.curlAround(player.position());
            default -> {
               tentacle.stopCurling();
               tentacle.setDormant(true);
            }
         }
      }
      return say(context, action + ": " + found.size() + " tentacles");
   }
}
