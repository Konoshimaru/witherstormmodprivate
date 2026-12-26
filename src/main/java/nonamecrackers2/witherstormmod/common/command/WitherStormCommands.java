package nonamecrackers2.witherstormmod.common.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/** The original kill, explode and revive commands. */
@EventBusSubscriber(modid = "witherstormmod")
public final class WitherStormCommands {
   private WitherStormCommands() {
   }

   @SubscribeEvent
   public static void register(RegisterCommandsEvent event) {
      var root = Commands.literal("witherstormmod").requires(source -> source.hasPermission(2));
      for (String name : new String[] {"kill", "explode", "revive"}) {
         root.then(Commands.literal(name).then(Commands.argument("witherstorm", EntityArgument.entity())
            .executes(context -> run(context, name))));
      }
      event.getDispatcher().register(root);
   }

   private static int run(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
      CommandSourceStack source = context.getSource();
      Entity entity = EntityArgument.getEntity(context, "witherstorm");
      if (!(entity instanceof WitherStormEntity storm)) {
         source.sendFailure(Component.translatable("commands.witherstormmod.entity.arg.invalid"));
         return 0;
      }
      if (name.equals("kill")) {
         Player player = source.getPlayer();
         storm.hurt(player != null ? storm.damageSources().playerAttack(player) : storm.damageSources().genericKill(),
            Float.MAX_VALUE);
      } else if (name.equals("explode")) {
         return storm.explodeIntoPlayingDead() ? 1 : 0;
      } else if (storm.getPlayDeadState() == WitherStormEntity.PlayDead.PLAYING_DEAD) {
         storm.reviveFromPlayingDead();
         source.sendSuccess(() -> Component.translatable("commands.witherstormmod.reviveStorm.success", storm.getDisplayName()), true);
      } else {
         source.sendFailure(Component.translatable("commands.witherstormmod.reviveStorm.failure", storm.getDisplayName()));
      }
      return 1;
   }
}
