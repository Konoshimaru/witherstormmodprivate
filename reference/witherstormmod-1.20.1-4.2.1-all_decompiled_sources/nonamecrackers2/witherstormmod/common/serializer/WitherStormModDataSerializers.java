/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.serializer;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;

public class WitherStormModDataSerializers {
    public static final DeferredRegister<EntityDataSerializer<?>> DATA_SERIALIZERS = (DeferredRegister<EntityDataSerializer<?>>)(DeferredRegister)DeferredRegister.create(ForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, "witherstormmod");
    public static final EntityDataSerializer<Map<BlockPos, BlockState>> BLOCK_STATE_POS_MAP = new WitherStormModDataSerializers.1();
    public static final EntityDataSerializer<List<CompoundTag>> COMPOUND_LIST = new WitherStormModDataSerializers.2();
    public static final EntityDataSerializer<Vec2> VECTOR_2F = new WitherStormModDataSerializers.3();
    public static final EntityDataSerializer<Optional<Vec3>> OPTIONAL_VECTOR_3D = new WitherStormModDataSerializers.4();
    public static final EntityDataSerializer<SpellType> SPELL_TYPE = new WitherStormModDataSerializers.5();
    public static final EnumDataSerializer<CommandBlockEntity.Mode> MODE_ENUM = new EnumDataSerializer(CommandBlockEntity.Mode.class);
    public static final EnumDataSerializer<CommandBlockEntity.State> STATE_ENUM = new EnumDataSerializer(CommandBlockEntity.State.class);
    public static final EnumDataSerializer<WitheredSymbiontEntity.BossfightStage> BOSSFIGHT_STAGE_ENUM = new EnumDataSerializer(WitheredSymbiontEntity.BossfightStage.class);

    static {
        DATA_SERIALIZERS.register("block_state_pos_map", WitherStormModDataSerializers::lambda$static$0);
        DATA_SERIALIZERS.register("compound_list", WitherStormModDataSerializers::lambda$static$1);
        DATA_SERIALIZERS.register("vector2f", WitherStormModDataSerializers::lambda$static$2);
        DATA_SERIALIZERS.register("mode_enum", WitherStormModDataSerializers::lambda$static$3);
        DATA_SERIALIZERS.register("state_enum", WitherStormModDataSerializers::lambda$static$4);
        DATA_SERIALIZERS.register("bossfight_state_enum", WitherStormModDataSerializers::lambda$static$5);
        DATA_SERIALIZERS.register("vector3d", WitherStormModDataSerializers::lambda$static$6);
        DATA_SERIALIZERS.register("spell_type", WitherStormModDataSerializers::lambda$static$7);
    }
}
