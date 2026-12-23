/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.serializer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraftforge.registries.IForgeRegistry;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.api.common.registry.WitherStormModRegistries;

class WitherStormModDataSerializers$5
implements EntityDataSerializer<SpellType> {
    WitherStormModDataSerializers$5() {
    }

    public void write(FriendlyByteBuf buffer, SpellType type) {
        buffer.writeRegistryId((IForgeRegistry)WitherStormModRegistries.SPELL_TYPES.get(), type);
    }

    public SpellType read(FriendlyByteBuf buffer) {
        return (SpellType)buffer.readRegistryId();
    }

    public SpellType copy(SpellType type) {
        return type;
    }
}
