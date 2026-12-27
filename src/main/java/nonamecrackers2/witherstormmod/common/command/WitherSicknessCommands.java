package nonamecrackers2.witherstormmod.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherSicknessTracker;

/**
 * Admin commands for the Wither Sickness tracker.
 *
 * The command names and user-facing translation keys follow the original
 * 1.20.1 implementation.
 */
@EventBusSubscriber(modid = "witherstormmod")
public final class WitherSicknessCommands {
   private WitherSicknessCommands() {
   }

   @SubscribeEvent
   public static void register(RegisterCommandsEvent event) {
      LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("witherstormmod")
         .requires(source -> source.hasPermission(2));

      root.then(Commands.literal("sickness")
         .then(Commands.literal("infect")
            .then(Commands.argument("entity", EntityArgument.entity())
               .executes(WitherSicknessCommands::startInfection)))
         .then(Commands.literal("cure")
            .then(Commands.argument("entity", EntityArgument.entity())
               .executes(WitherSicknessCommands::startCure)))
         .then(Commands.literal("randomizeModifiers")
            .then(Commands.argument("entity", EntityArgument.entity())
               .executes(WitherSicknessCommands::randomizeModifiers))));

      CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
      dispatcher.register(root);
   }

   private static int startInfection(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      CommandSourceStack source = context.getSource();
      Entity entity = EntityArgument.getEntity(context, "entity");
      if (!(entity instanceof LivingEntity living)) {
         source.sendFailure(Component.translatable("commands.witherstormmod.entity.arg.notLiving"));
         return 0;
      }

      if (WitherSicknessTracker.isImmune(living)) {
         source.sendFailure(Component.translatable(
            "commands.witherstormmod.sickness.immune", living.getDisplayName()));
         return 0;
      }

      if (WitherSicknessTracker.isInfected(living)) {
         source.sendFailure(Component.translatable(
            "commands.witherstormmod.sickness.alreadyInfected", living.getDisplayName()));
         return 0;
      }

      int delayTicks = WitherSicknessTracker.getDelayTicks(living);
      if (WitherSicknessTracker.beginInfection(living)) {
         source.sendSuccess(() -> Component.translatable(
            "commands.witherstormmod.sickness.startInfection", living.getDisplayName()), true);
         return delayTicks;
      }
      return 0;
   }

   private static int startCure(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      CommandSourceStack source = context.getSource();
      Entity entity = EntityArgument.getEntity(context, "entity");
      if (!(entity instanceof LivingEntity living)) {
         source.sendFailure(Component.translatable("commands.witherstormmod.entity.arg.notLiving"));
         return 0;
      }

      if (WitherSicknessTracker.isImmune(living)) {
         source.sendFailure(Component.translatable(
            "commands.witherstormmod.sickness.immune", living.getDisplayName()));
         return 0;
      }

      if (WitherSicknessTracker.isBeingCured(living)) {
         source.sendFailure(Component.translatable(
            "commands.witherstormmod.sickness.alreadyBeingCured", living.getDisplayName()));
         return 0;
      }

      if (!WitherSicknessTracker.isInfected(living)) {
         source.sendFailure(Component.translatable("commands.witherstormmod.sickness.cureNotInfected"));
         return 0;
      }

      int cureDelay = WitherSicknessTracker.getCureDelay(living);
      if (WitherSicknessTracker.beginCure(living)) {
         source.sendSuccess(() -> Component.translatable(
            "commands.witherstormmod.sickness.startCure", living.getDisplayName()), true);
         return cureDelay;
      }
      return 0;
   }

   private static int randomizeModifiers(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      CommandSourceStack source = context.getSource();
      Entity entity = EntityArgument.getEntity(context, "entity");
      if (!(entity instanceof LivingEntity living)) {
         source.sendFailure(Component.translatable("commands.witherstormmod.entity.arg.notLiving"));
         return 0;
      }

      if (WitherSicknessTracker.isImmune(living)) {
         source.sendFailure(Component.translatable(
            "commands.witherstormmod.sickness.immune", living.getDisplayName()));
         return 0;
      }

      if (WitherSicknessTracker.randomizeModifiers(living)) {
         source.sendSuccess(() -> Component.translatable(
            "commands.witherstormmod.sickness.randomizeModifiers", living.getDisplayName()), true);
      }
      return 0;
   }
}
