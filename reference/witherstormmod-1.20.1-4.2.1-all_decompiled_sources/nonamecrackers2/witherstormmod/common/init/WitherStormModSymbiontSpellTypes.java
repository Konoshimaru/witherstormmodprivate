/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.init;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.api.common.registry.WitherStormModRegistries;

public class WitherStormModSymbiontSpellTypes {
    private static final DeferredRegister<SpellType> SPELL_TYPES = (DeferredRegister<SpellType>)(DeferredRegister)DeferredRegister.create(WitherStormModRegistries.SPELL_TYPES_NAME, "witherstormmod");
    public static final RegistryObject<SpellType> EMPTY = SPELL_TYPES.register("empty", WitherStormModSymbiontSpellTypes::lambda$static$0);
    public static final RegistryObject<SpellType> EVOKER_FANGS = SPELL_TYPES.register("evoker_fangs", WitherStormModSymbiontSpellTypes::lambda$static$1);
    public static final RegistryObject<SpellType> SHULKER_BULLETS = SPELL_TYPES.register("shulker_bullets", WitherStormModSymbiontSpellTypes::lambda$static$2);
    public static final RegistryObject<SpellType> ARROWS = SPELL_TYPES.register("arrows", WitherStormModSymbiontSpellTypes::lambda$static$3);
    public static final RegistryObject<SpellType> SMASH = SPELL_TYPES.register("smash", WitherStormModSymbiontSpellTypes::lambda$static$4);
    public static final RegistryObject<SpellType> FIRE_BALLS = SPELL_TYPES.register("fire_balls", WitherStormModSymbiontSpellTypes::lambda$static$8);
    public static final RegistryObject<SpellType> WITHER_SKULLS = SPELL_TYPES.register("wither_skulls", WitherStormModSymbiontSpellTypes::lambda$static$9);
    public static final RegistryObject<SpellType> PULL = SPELL_TYPES.register("pull", WitherStormModSymbiontSpellTypes::lambda$static$10);
    public static final RegistryObject<SpellType> THROWING = SPELL_TYPES.register("throwing", WitherStormModSymbiontSpellTypes::lambda$static$11);
    public static final RegistryObject<SpellType> BOMBING = SPELL_TYPES.register("bombing", WitherStormModSymbiontSpellTypes::lambda$static$12);
    public static final RegistryObject<SpellType> PULSE = SPELL_TYPES.register("pulse", WitherStormModSymbiontSpellTypes::lambda$static$13);

    public static void register(IEventBus modBus) {
        SPELL_TYPES.register(modBus);
    }
}
