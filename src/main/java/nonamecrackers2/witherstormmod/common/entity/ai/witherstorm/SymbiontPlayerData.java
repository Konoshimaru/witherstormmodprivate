package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/** Per-player Symbiont cooldowns, kept in the persisted tag so they survive death. */
@EventBusSubscriber(modid = "witherstormmod")
public final class SymbiontPlayerData {
   private static final String KEY = "witherstormmod:symbiont";

   private SymbiontPlayerData() { }

   private static CompoundTag data(Player player) {
      CompoundTag root = player.getPersistentData();
      CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
      root.put(Player.PERSISTED_NBT_TAG, persisted);
      CompoundTag data = persisted.getCompound(KEY);
      persisted.put(KEY, data);
      return data;
   }

   public static boolean hasKilledRecently(Player player) {
      return data(player).getInt("Invulnerable") > 0;
   }

   /** A Storm may summon for a player again once its cooldown ends or it has changed phase. */
   public static boolean isOnCooldown(Player player, WitherStormEntity storm) {
      CompoundTag entry = data(player).getCompound("Storms").getCompound(storm.getStringUUID());
      return entry.getInt("Cooldown") > 0 && entry.getInt("Phase") == storm.getPhase();
   }

   public static void markSummoned(Player player, WitherStormEntity storm) {
      mark(player, storm, WitherStormModConfig.PLAYER_SUMMONING_MINUTES.get() * 1200 + player.getRandom().nextInt(2400));
   }

   public static void markKilled(Player player, WitherStormEntity storm) {
      mark(player, storm, WitherStormModConfig.PLAYER_SUMMONING_MINUTES_ON_KILL.get() * 1200 + player.getRandom().nextInt(24000));
   }

   private static void mark(Player player, WitherStormEntity storm, int cooldown) {
      CompoundTag data = data(player);
      CompoundTag storms = data.getCompound("Storms");
      CompoundTag entry = new CompoundTag();
      entry.putInt("Cooldown", cooldown);
      entry.putInt("Phase", storm.getPhase());
      storms.put(storm.getStringUUID(), entry);
      data.put("Storms", storms);
   }

   public static void makeInvulnerable(Player player, int time) {
      data(player).putInt("Invulnerable", time);
   }

   @SubscribeEvent
   public static void onPlayerTick(PlayerTickEvent.Post event) {
      Player player = event.getEntity();
      if (player.level().isClientSide) return;
      CompoundTag data = data(player);
      int invulnerable = data.getInt("Invulnerable");
      if (invulnerable > 0) data.putInt("Invulnerable", invulnerable - 1);
      CompoundTag storms = data.getCompound("Storms");
      for (String id : java.util.List.copyOf(storms.getAllKeys())) {
         CompoundTag entry = storms.getCompound(id);
         int cooldown = entry.getInt("Cooldown");
         if (cooldown > 0) entry.putInt("Cooldown", cooldown - 1);
         else storms.remove(id);
      }
   }
}
