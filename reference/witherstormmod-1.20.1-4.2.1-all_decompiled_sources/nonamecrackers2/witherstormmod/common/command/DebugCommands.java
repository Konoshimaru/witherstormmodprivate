/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.command;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.server.command.EnumArgument;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.api.common.registry.WitherStormModRegistries;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.ultimatetarget.UltimateTargetManager;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModFeatures;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.packet.CreateDebrisMessage;
import nonamecrackers2.witherstormmod.common.util.EvolutionProfiler;
import nonamecrackers2.witherstormmod.common.util.WorldUtil;
import nonamecrackers2.witherstormmod.common.world.gen.feature.CommandBlockPodiumFeature;

public class DebugCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> setPhaseCommand = (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("witherstormmod").requires(DebugCommands::lambda$register$0)).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("debug").then(((LiteralArgumentBuilder)Commands.m_82127_("podium").then(Commands.m_82127_("place").then(Commands.m_82129_("dimension", DimensionArgument.m_88805_()).then(Commands.m_82129_("pos", BlockPosArgument.m_118239_()).executes(DebugCommands::placePodium))))).then(Commands.m_82127_("remove").then(Commands.m_82129_("dimension", DimensionArgument.m_88805_()).then(Commands.m_82129_("pos", BlockPosArgument.m_118239_()).executes(DebugCommands::removePodium)))))).then(Commands.m_82127_("debris").then(Commands.m_82127_("create").then(Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).executes(DebugCommands::createDebris))))).then(Commands.m_82127_("deathClusters").then(Commands.m_82127_("drop").then(Commands.m_82129_("storm", EntityArgument.m_91449_()).executes(DebugCommands::dropDeathClusters))))).then(Commands.m_82127_("beacon").then(Commands.m_82127_("reset").then(Commands.m_82129_("player", EntityArgument.m_91466_()).executes(DebugCommands::resetPlayerBeaconData))))).then(((LiteralArgumentBuilder)Commands.m_82127_("evolutionProfiler").then(Commands.m_82127_("begin").executes(DebugCommands::beginEvolutionProfiler))).then(Commands.m_82127_("query").then(Commands.m_82129_("witherstorm", EntityArgument.m_91449_()).executes(DebugCommands::queryEvolutionProfiler))))).then(Commands.m_82127_("splitCluster").then(Commands.m_82129_("blockcluster", EntityArgument.m_91449_()).then(Commands.m_82129_("axis", EnumArgument.enumArgument(Direction.Axis.class)).executes(DebugCommands::splitBlockCluster))))).then(Commands.m_82127_("symbiont").then(Commands.m_82127_("doSpell").then(Commands.m_82129_("symbiont", EntityArgument.m_91449_()).then(Commands.m_82129_("spell", ResourceLocationArgument.m_106984_()).executes(DebugCommands::doSymbiontSpell)))))).then(Commands.m_82127_("potionTest").executes(DebugCommands::potionTest))).then(Commands.m_82127_("caveRumble").then(Commands.m_82129_("players", EntityArgument.m_91470_()).then(Commands.m_82129_("intensity", DoubleArgumentType.doubleArg(0.0, 1.0)).executes(DebugCommands::doCaveRumble)))));
        dispatcher.register(setPhaseCommand);
    }

    private static int placePodium(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerLevel world = DimensionArgument.m_88808_(context, "dimension");
        BlockPos pos = BlockPosArgument.m_118242_(context, "pos");
        int result = 0;
        try {
            if (((ConfiguredFeature)WitherStormModFeatures.getConfiguredFeature(world, WitherStormModFeatures.COMMAND_BLOCK_PODIUM_FEATURE.getId()).m_203334_()).m_224953_(world, (ChunkGenerator)world.m_7726_().m_8481_(), (RandomSource)RandomSource.m_216327_(), pos)) {
                result = 1;
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    private static int removePodium(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerLevel world = DimensionArgument.m_88808_(context, "dimension");
        BlockPos pos = BlockPosArgument.m_118242_(context, "pos");
        int result = 0;
        try {
            ConfiguredFeature<NoneFeatureConfiguration, CommandBlockPodiumFeature> configured = (ConfiguredFeature<NoneFeatureConfiguration, CommandBlockPodiumFeature>)(ConfiguredFeature)(ConfiguredFeature)WitherStormModFeatures.getConfiguredFeature(world, WitherStormModFeatures.COMMAND_BLOCK_PODIUM_FEATURE.getId()).m_203334_();
            if (((CommandBlockPodiumFeature)configured.f_65377_()).remove(world, (ChunkGenerator)world.m_7726_().m_8481_(), (RandomSource)RandomSource.m_216327_(), pos, (NoneFeatureConfiguration)configured.f_65378_())) {
                result = 1;
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    private static int createDebris(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        int phase = 0;
        if (entity != null) {
            if (entity instanceof WitherStormEntity) {
                WitherStormEntity storm = (WitherStormEntity)entity;
                phase = storm.getPhase();
                WitherStormModPacketHandlers.MAIN.send(PacketDistributor.DIMENSION.with(DebugCommands::lambda$createDebris$1 /* captured: storm */), new CreateDebrisMessage(storm, storm.isDeadOrPlayingDead()));
                source.m_288197_(DebugCommands::lambda$createDebris$2 /* captured: storm */, true);
            } else {
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
            }
        }
        return phase;
    }

    private static int dropDeathClusters(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "storm");
        int phase = 0;
        if (entity != null) {
            if (entity instanceof WitherStormEntity) {
                WitherStormEntity storm = (WitherStormEntity)entity;
                phase = storm.getPhase();
                storm.dropMassCluster(phase);
            } else {
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
            }
        }
        return phase;
    }

    private static int resetPlayerBeaconData(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.m_91474_(context, "player");
        player.getCapability(WitherStormModCapabilities.PLAYER_WITHER_STORM_DATA).ifPresent(DebugCommands::lambda$resetPlayerBeaconData$3);
        return 0;
    }

    private static int beginEvolutionProfiler(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = ((CommandSourceStack)context.getSource()).m_230896_();
        WitherStormEntity storm = (WitherStormEntity)((EntityType)WitherStormModEntityTypes.WITHER_STORM.get()).m_20615_(player.m_9236_());
        storm.m_20219_((Vec3)player.m_20182_().m_82520_(0.0, 10.0, 0.0));
        storm.getEvolutionProfiler().begin();
        player.m_9236_().m_7967_(storm);
        WitherStormModConfig.SERVER.ultimateTargetingType.set(UltimateTargetManager.TargetingType.NONE);
        WitherStormModConfig.SERVER.evolutionAttributeModifier.set((Double)WitherStormModConfig.SERVER.evolutionAttributeModifier.getDefault());
        return 0;
    }

    private static int queryEvolutionProfiler(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        Entity entity = EntityArgument.m_91452_(context, "witherstorm");
        if (entity != null) {
            if (entity instanceof WitherStormEntity) {
                WitherStormEntity storm = (WitherStormEntity)entity;
                EvolutionProfiler profiler = storm.getEvolutionProfiler();
                if (profiler.isProfiling()) {
                    source.m_288197_(DebugCommands::lambda$queryEvolutionProfiler$4 /* captured: storm */, false);
                }
            } else {
                source.m_81352_((Component)Component.m_237115_("commands.witherstormmod.entity.arg.invalid"));
            }
        }
        return 0;
    }

    private static int splitBlockCluster(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Entity entity = EntityArgument.m_91452_(context, "blockcluster");
        Direction.Axis axis = (Direction.Axis)context.getArgument("axis", Direction.Axis.class);
        if (entity instanceof BlockClusterEntity) {
            BlockClusterEntity cluster = (BlockClusterEntity)entity;
            BlockClusterEntity split = cluster.splitAt(axis);
            if (split != null) {
                entity.m_9236_().m_7967_(split);
            }
        }
        return 0;
    }

    private static int doSymbiontSpell(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Entity entity = EntityArgument.m_91452_(context, "symbiont");
        ResourceLocation spell = (ResourceLocation)context.getArgument("spell", ResourceLocation.class);
        if (entity instanceof WitheredSymbiontEntity) {
            WitheredSymbiontEntity symbiont = (WitheredSymbiontEntity)entity;
            SpellType type = (SpellType)((IForgeRegistry)WitherStormModRegistries.SPELL_TYPES.get()).getValue(spell);
            if (type != null) {
                symbiont.m_6710_((LivingEntity)((CommandSourceStack)context.getSource()).m_230896_());
                symbiont.setAndCastSpell(type);
            }
            return 1;
        }
        return 0;
    }

    private static int potionTest(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = ((CommandSourceStack)context.getSource()).m_230896_();
        ThrownPotion potion = new ThrownPotion(player.m_9236_(), player);
        ItemStack item = new ItemStack(Items.f_42736_);
        PotionUtils.m_43549_(item, Potions.f_43599_);
        MobEffectInstance[] tmp0 = new MobEffectInstance[1];
        tmp0[0] = new MobEffectInstance(MobEffects.f_19615_, 60, 2);
        PotionUtils.m_43552_(item, Lists.newArrayList(tmp0));
        potion.m_37446_(item);
        player.m_9236_().m_7967_(potion);
        return 0;
    }

    private static int doCaveRumble(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<ServerPlayer> players = (Collection<ServerPlayer>)(Collection)EntityArgument.m_91477_(context, "players");
        double intensity = DoubleArgumentType.getDouble(context, "intensity");
        RandomSource random = RandomSource.m_216327_();
        Iterator var5 = players.iterator();
        while (true) {
            if (!var5.hasNext()) break;
            ServerPlayer player = (ServerPlayer)var5.next();
            WorldUtil.doCaveRumble((ServerLevel)((CommandSourceStack)context.getSource()).m_81372_(), player, intensity, random);
        }
        return 0;
    }
}
