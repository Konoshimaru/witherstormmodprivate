package nonamecrackers2.witherstormmod.common.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import nonamecrackers2.witherstormmod.common.SickenedEvents;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.world.tainting.BlockTaintingReloadListener;

/** The original /witherstormmod convert and cluster create commands. */
@EventBusSubscriber(modid = "witherstormmod")
public final class WitherStormConversionCommands {
   private static final String KEY = "commands.witherstormmod.conversion.";

   private WitherStormConversionCommands() {
   }

   @SubscribeEvent
   public static void register(RegisterCommandsEvent event) {
      var root = Commands.literal("witherstormmod").requires(source -> source.hasPermission(2));
      root.then(Commands.literal("convert")
         .then(Commands.literal("canConvert").then(Commands.argument("mob", EntityArgument.entity())
            .executes(context -> canConvert(context, false))
            .then(Commands.literal("fromWitherSickness").executes(context -> canConvert(context, true)))))
         .then(Commands.argument("mob", EntityArgument.entity())
            .then(Commands.literal("toSickened").executes(context -> convert(context, true)))
            .then(Commands.literal("toCured").executes(context -> convert(context, false))))
         .then(Commands.argument("pos", BlockPosArgument.blockPos())
            .executes(WitherStormConversionCommands::convertBlock)
            .then(Commands.argument("to", BlockPosArgument.blockPos()).executes(WitherStormConversionCommands::convertArea))));
      root.then(Commands.literal("cluster").then(Commands.literal("create")
         .then(Commands.argument("pos", BlockPosArgument.blockPos())
            .then(Commands.argument("radius", IntegerArgumentType.integer(0, 16))
               .then(Commands.argument("time", IntegerArgumentType.integer(0))
                  .executes(context -> createCluster(context, false))
                  .then(Commands.argument("storm", EntityArgument.entity())
                     .executes(context -> createCluster(context, true))))))));
      event.getDispatcher().register(root);
   }

   private static int canConvert(CommandContext<CommandSourceStack> context, boolean fromSickness) throws CommandSyntaxException {
      Entity entity = EntityArgument.getEntity(context, "mob");
      if (!(entity instanceof Mob)) {
         context.getSource().sendFailure(Component.translatable(KEY + "invalid"));
         return 0;
      }
      boolean possible = SickenedEvents.canBecomeSickened(entity.getType())
         && (!fromSickness || SickenedEvents.canBecomeSickenedFromWitherSickness(entity.getType()));
      context.getSource().sendSuccess(() -> Component.translatable(
         KEY + (possible ? "convert.possible" : "convert.impossible"), entity.getDisplayName()), false);
      return possible ? 1 : 0;
   }

   private static int convert(CommandContext<CommandSourceStack> context, boolean toSickened) throws CommandSyntaxException {
      Entity entity = EntityArgument.getEntity(context, "mob");
      if (!(entity instanceof Mob mob)) {
         context.getSource().sendFailure(Component.translatable(KEY + "invalid"));
         return 0;
      }
      Component name = mob.getDisplayName();
      boolean converted = toSickened ? SickenedEvents.convertToSickened(mob) != null : SickenedEvents.cureFromStormDeath(mob);
      if (!converted) {
         context.getSource().sendFailure(Component.translatable(KEY + "fail"));
         return 0;
      }
      context.getSource().sendSuccess(() -> Component.translatable(KEY + "success", name), true);
      return 1;
   }

   private static int convertBlock(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      BlockPos pos = BlockPosArgument.getLoadedBlockPos(context, "pos");
      if (!BlockTaintingReloadListener.INSTANCE.convertBlock(pos, context.getSource().getLevel())) {
         context.getSource().sendFailure(Component.translatable(KEY + "block.fail"));
         return 0;
      }
      context.getSource().sendSuccess(() -> Component.translatable(KEY + "block.success"), true);
      return 1;
   }

   private static int convertArea(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      BlockPos start = BlockPosArgument.getLoadedBlockPos(context, "pos");
      BlockPos end = BlockPosArgument.getLoadedBlockPos(context, "to");
      BoundingBox box = BoundingBox.fromCorners(start, end);
      int max = context.getSource().getLevel().getGameRules().getInt(GameRules.RULE_COMMAND_MODIFICATION_BLOCK_LIMIT);
      // Long arithmetic, so a huge selection cannot overflow past the limit.
      if ((long) box.getXSpan() * box.getYSpan() * box.getZSpan() > max) {
         context.getSource().sendFailure(Component.translatable(KEY + "block.area.excessive", max));
         return 0;
      }
      int count = 0;
      for (BlockPos pos : BlockPos.betweenClosed(start, end)) {
         if (BlockTaintingReloadListener.INSTANCE.convertBlock(pos, context.getSource().getLevel())) count++;
      }
      int tainted = count;
      context.getSource().sendSuccess(() -> Component.translatable(KEY + "block.area.success", tainted), true);
      return tainted;
   }

   private static int createCluster(CommandContext<CommandSourceStack> context, boolean toStorm) throws CommandSyntaxException {
      var level = context.getSource().getLevel();
      BlockPos pos = BlockPosArgument.getLoadedBlockPos(context, "pos");
      WitherStormEntity storm = null;
      if (toStorm) {
         if (!(EntityArgument.getEntity(context, "storm") instanceof WitherStormEntity found)) {
            context.getSource().sendFailure(Component.translatable("commands.witherstormmod.entity.arg.invalid"));
            return 0;
         }
         storm = found;
      }
      BlockClusterEntity cluster = WitherStormModEntityTypes.BLOCK_CLUSTER.get().create(level);
      if (cluster == null) return 0;
      if (storm != null) {
         cluster.setNoGravity(true);
         cluster.setPhysics(false);
      }
      cluster.populateWithRadius(pos, IntegerArgumentType.getInteger(context, "radius"));
      cluster.setTime(IntegerArgumentType.getInteger(context, "time"));
      int count = cluster.getBlockCount();
      if (count == 0) return 0;
      level.addFreshEntity(cluster);
      if (storm != null) storm.trackCluster(cluster);
      return count;
   }
}
