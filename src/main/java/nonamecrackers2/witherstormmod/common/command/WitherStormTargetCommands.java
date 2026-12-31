package nonamecrackers2.witherstormmod.common.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;

/** The original /witherstormmod ultimateTarget commands. */
@EventBusSubscriber(modid = "witherstormmod")
public final class WitherStormTargetCommands {
   private static final String KEY = "commands.witherstormmod.ultimateTarget.";
   private static final String DISTRACT = "commands.witherstormmod.distractions.ultimateTargetDistractions.";

   private WitherStormTargetCommands() {
   }

   @FunctionalInterface
   private interface Action {
      int run(CommandContext<CommandSourceStack> context, WitherStormEntity storm) throws CommandSyntaxException;
   }

   @SubscribeEvent
   public static void register(RegisterCommandsEvent event) {
      var target = Commands.literal("ultimateTarget")
         .then(Commands.literal("set").then(Commands.argument("storm", EntityArgument.entity())
            .then(Commands.argument("entity", EntityArgument.entity()).executes(with(WitherStormTargetCommands::setEntity)))
            .then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(with(WitherStormTargetCommands::setPos)))))
         .then(Commands.literal("get")
            .then(Commands.literal("pos").then(Commands.argument("storm", EntityArgument.entity()).executes(with(WitherStormTargetCommands::getPos))))
            .then(Commands.literal("entity").then(Commands.argument("storm", EntityArgument.entity()).executes(with(WitherStormTargetCommands::getEntity)))))
         .then(Commands.literal("clear").then(Commands.argument("storm", EntityArgument.entity())
            .then(Commands.literal("entity").executes(with((context, storm) -> {
               storm.getTargetManager().setTargetOverride(null);
               return success(context, KEY + "clear.success");
            })))
            .then(Commands.literal("pos").executes(with((context, storm) -> {
               storm.getTargetManager().setBlockTargetOverride(null);
               return success(context, KEY + "clear.success");
            })))))
         .then(Commands.literal("distractions")
            .then(Commands.literal("makeDistracted").then(Commands.argument("storm", EntityArgument.entity()).executes(with((context, storm) -> {
               var manager = storm.getTargetManager();
               if (manager.isDistracted()) return fail(context, DISTRACT + "makeDistracted.fail");
               manager.makeDistracted();
               // No destination may be available, so report what actually happened.
               return manager.isDistracted() ? success(context, DISTRACT + "makeDistracted.success", storm.getDisplayName()) : 0;
            }))))
            .then(Commands.literal("makeFocused").then(Commands.argument("storm", EntityArgument.entity()).executes(with((context, storm) -> {
               if (!storm.getTargetManager().isDistracted()) return fail(context, DISTRACT + "makeFocused.fail");
               storm.getTargetManager().makeFocused();
               return success(context, DISTRACT + "makeFocused.success", storm.getDisplayName());
            })))))
         .then(Commands.literal("chase")
            .then(Commands.literal("begin").then(Commands.argument("storm", EntityArgument.entity()).executes(with((context, storm) -> {
               if (storm.getTargetManager().isTargetStationary()) return fail(context, KEY + "cannotBeginChase");
               storm.getTargetManager().accelerate();
               return success(context, KEY + "beginChase", storm.getDisplayName());
            }))))
            .then(Commands.literal("stop").then(Commands.argument("storm", EntityArgument.entity()).executes(with((context, storm) -> {
               if (!storm.getTargetManager().isTargetStationary()) return fail(context, KEY + "cannotStopChase");
               storm.getTargetManager().deaccelerate();
               return success(context, KEY + "stopChase", storm.getDisplayName());
            })))));
      event.getDispatcher().register(Commands.literal("witherstormmod").requires(source -> source.hasPermission(2)).then(target));
   }

   private static com.mojang.brigadier.Command<CommandSourceStack> with(Action action) {
      return context -> {
         if (EntityArgument.getEntity(context, "storm") instanceof WitherStormEntity storm) return action.run(context, storm);
         return fail(context, "commands.witherstormmod.entity.arg.invalid");
      };
   }

   private static int success(CommandContext<CommandSourceStack> context, String key, Object... args) {
      context.getSource().sendSuccess(() -> Component.translatable(key, args), true);
      return 1;
   }

   private static int fail(CommandContext<CommandSourceStack> context, String key) {
      context.getSource().sendFailure(Component.translatable(key));
      return 0;
   }

   private static Component teleportLink(String key, String command) {
      return Component.translatable(key).withStyle(Style.EMPTY
         .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)).withColor(ChatFormatting.BLUE));
   }

   private static int setEntity(CommandContext<CommandSourceStack> context, WitherStormEntity storm) throws CommandSyntaxException {
      Entity target = EntityArgument.getEntity(context, "entity");
      if (!(target instanceof LivingEntity) || target == storm || target instanceof WitherStormSegmentEntity) {
         return fail(context, KEY + "set.entity.invalid");
      }
      if (target.getUUID().equals(storm.getTargetManager().getTargetOverride())) return fail(context, KEY + "set.duplicate");
      storm.getTargetManager().setTargetOverride(target.getUUID());
      return success(context, KEY + "set.success", target.getDisplayName());
   }

   private static int setPos(CommandContext<CommandSourceStack> context, WitherStormEntity storm) throws CommandSyntaxException {
      BlockPos pos = BlockPosArgument.getLoadedBlockPos(context, "pos");
      if (pos.equals(storm.getTargetManager().getBlockTargetOverride())) return fail(context, KEY + "set.duplicate");
      storm.getTargetManager().setBlockTargetOverride(pos);
      return success(context, KEY + "set.success", pos.toShortString());
   }

   private static int getPos(CommandContext<CommandSourceStack> context, WitherStormEntity storm) {
      Vec3 pos = storm.getTargetManager().getUltimateTargetPos();
      if (pos == null) return success(context, KEY + "get.pos.none", storm.getDisplayName());
      double x = Math.round(pos.x * 10.0) / 10.0;
      double y = Math.round(pos.y * 10.0) / 10.0;
      double z = Math.round(pos.z * 10.0) / 10.0;
      return success(context, KEY + "get.pos", storm.getDisplayName(), x, y, z,
         teleportLink(KEY + "get.pos.click", "/tp " + x + " " + y + " " + z));
   }

   private static int getEntity(CommandContext<CommandSourceStack> context, WitherStormEntity storm) {
      LivingEntity target = storm.getTargetManager().getUltimateTarget();
      if (target == null) return success(context, KEY + "get.player.none", storm.getDisplayName());
      return success(context, KEY + "get.player", storm.getDisplayName(), target.getDisplayName(),
         teleportLink(KEY + "get.player.click", "/tp " + target.getStringUUID()));
   }
}
