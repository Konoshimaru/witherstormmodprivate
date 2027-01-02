package nonamecrackers2.witherstormmod.common.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;
import nonamecrackers2.witherstormmod.common.world.BowelsFight;

/** The original revive, explode, kill, tractorBeam and bowels commands. */
@EventBusSubscriber(modid = "witherstormmod")
public final class WitherStormControlCommands {
   private WitherStormControlCommands() {
   }

   @FunctionalInterface
   private interface Action {
      int run(CommandContext<CommandSourceStack> context, WitherStormEntity storm) throws CommandSyntaxException;
   }

   @SubscribeEvent
   public static void register(RegisterCommandsEvent event) {
      var root = Commands.literal("witherstormmod").requires(source -> source.hasPermission(2));
      root.then(Commands.literal("revive").then(Commands.argument("witherstorm", EntityArgument.entity())
         .executes(with((context, storm) -> {
            if (!storm.isDeadOrPlayingDead()) return fail(context, "commands.witherstormmod.reviveStorm.failure", storm.getDisplayName());
            storm.reviveFromPlayingDead();
            return success(context, "commands.witherstormmod.reviveStorm.success", storm.getDisplayName());
         }))));
      root.then(Commands.literal("explode").then(Commands.argument("witherstorm", EntityArgument.entity())
         .executes(with((context, storm) -> {
            if (storm.isDeadOrPlayingDead()) return fail(context, "commands.witherstormmod.explodeStorm.failure", storm.getDisplayName());
            storm.startPlayingDead();
            return success(context, "commands.witherstormmod.explodeStorm.success", storm.getDisplayName());
         }))));
      root.then(Commands.literal("kill").then(Commands.argument("witherstorm", EntityArgument.entity())
         .executes(with((context, storm) -> {
            ServerPlayer player = context.getSource().getPlayer();
            storm.hurt(player != null ? storm.damageSources().playerAttack(player) : storm.damageSources().fellOutOfWorld(),
               Float.MAX_VALUE);
            return storm.getPhase();
         }))));
      root.then(Commands.literal("tractorBeam").then(Commands.literal("isInBeam")
         .then(Commands.argument("entity", EntityArgument.entity())
            .then(Commands.argument("witherstorm", EntityArgument.entity()).executes(with((context, storm) -> {
               Entity target = EntityArgument.getEntity(context, "entity");
               for (int head = 0; head < 3; head++) {
                  if (TractorBeamHelper.isInsideTractorBeam(target.position(), storm, 4.0, head)) {
                     return success(context, "commands.witherstormmod.isInTractorBeam.success", target.getDisplayName(), head);
                  }
               }
               return success(context, "commands.witherstormmod.isInTractorBeam.fail", target.getDisplayName());
            }))))));
      root.then(Commands.literal("bowels").then(Commands.argument("entity", EntityArgument.player())
         .then(Commands.argument("witherstorm", EntityArgument.entity()).executes(with((context, storm) -> {
            BowelsFight.enter(EntityArgument.getPlayer(context, "entity"), storm.getUUID());
            return storm.getPhase();
         })))));
      event.getDispatcher().register(root);
   }

   private static Command<CommandSourceStack> with(Action action) {
      return context -> {
         if (EntityArgument.getEntity(context, "witherstorm") instanceof WitherStormEntity storm) return action.run(context, storm);
         return fail(context, "commands.witherstormmod.entity.arg.invalid");
      };
   }

   private static int success(CommandContext<CommandSourceStack> context, String key, Object... args) {
      context.getSource().sendSuccess(() -> Component.translatable(key, args), true);
      return 1;
   }

   private static int fail(CommandContext<CommandSourceStack> context, String key, Object... args) {
      context.getSource().sendFailure(Component.translatable(key, args));
      return 0;
   }
}
