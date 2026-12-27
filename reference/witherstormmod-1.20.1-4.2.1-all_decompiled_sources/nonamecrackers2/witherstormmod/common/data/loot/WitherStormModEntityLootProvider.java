/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.data.loot;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.advancements.critereon.EntityFlagsPredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.TagEntry;
import net.minecraft.world.level.storage.loot.functions.LootingEnchantFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SmeltItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithLootingCondition;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;

public class WitherStormModEntityLootProvider
extends EntityLootSubProvider {
    public WitherStormModEntityLootProvider() {
        super(FeatureFlags.f_244280_.m_247355_());
    }

    public void m_246942_() {
        this.m_245309_((EntityType)WitherStormModEntityTypes.SICKENED_CHICKEN.get(), (LootTable.Builder)LootTable.m_79147_().m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_(Items.f_42402_).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(0f, 2f))).m_79078_(LootingEnchantFunction.m_165229_(UniformGenerator.m_165780_(0f, 1f))))).m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_((ItemLike)WitherStormModItems.WITHERED_FLESH.get()).m_79078_(LootingEnchantFunction.m_165229_(UniformGenerator.m_165780_(0f, 1f))))));
        this.m_245309_((EntityType)WitherStormModEntityTypes.SICKENED_COW.get(), (LootTable.Builder)LootTable.m_79147_().m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_(Items.f_42454_).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(0f, 2f))).m_79078_(LootingEnchantFunction.m_165229_(UniformGenerator.m_165780_(0f, 1f))))).m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_((ItemLike)WitherStormModItems.WITHERED_FLESH.get()).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(1f, 3f))).m_79078_(LootingEnchantFunction.m_165229_(UniformGenerator.m_165780_(0f, 1f))))));
        this.m_245309_((EntityType)WitherStormModEntityTypes.SICKENED_PIG.get(), (LootTable.Builder)LootTable.m_79147_().m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_((ItemLike)WitherStormModItems.WITHERED_FLESH.get()).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(1f, 3f))).m_79078_(LootingEnchantFunction.m_165229_(UniformGenerator.m_165780_(0f, 1f))))));
        this.m_245309_((EntityType)WitherStormModEntityTypes.SICKENED_CREEPER.get(), (LootTable.Builder)LootTable.m_79147_().m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_((ItemLike)WitherStormModItems.WITHERED_FLESH.get()).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(0f, 1f))).m_79078_(LootingEnchantFunction.m_165229_(UniformGenerator.m_165780_(0f, 1f))))).m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_(Items.f_42403_).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(0f, 2f))).m_79078_(LootingEnchantFunction.m_165229_(UniformGenerator.m_165780_(0f, 1f))))).m_79161_(LootPool.m_79043_().m_79076_(TagEntry.m_205095_(ItemTags.f_13159_)).m_79080_(LootItemEntityPropertyCondition.m_81864_(LootContext.EntityTarget.KILLER, EntityPredicate.Builder.m_36633_().m_204077_(EntityTypeTags.f_13120_)))));
        this.m_245309_((EntityType)WitherStormModEntityTypes.SICKENED_MUSHROOM_COW.get(), (LootTable.Builder)LootTable.m_79147_().m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_(Items.f_42454_).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(0f, 2f))).m_79078_(LootingEnchantFunction.m_165229_(UniformGenerator.m_165780_(0f, 1f))))).m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_((ItemLike)WitherStormModItems.WITHERED_FLESH.get()).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(1f, 3f))).m_79078_(LootingEnchantFunction.m_165229_(UniformGenerator.m_165780_(0f, 1f))))));
        this.m_245309_((EntityType)WitherStormModEntityTypes.SICKENED_PHANTOM.get(), (LootTable.Builder)LootTable.m_79147_().m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_(Items.f_42714_).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(0f, 1f))).m_79078_(LootingEnchantFunction.m_165229_(UniformGenerator.m_165780_(0f, 1f)))).m_79080_(LootItemKilledByPlayerCondition.m_81901_())));
        this.m_245309_((EntityType)WitherStormModEntityTypes.SICKENED_SKELETON.get(), (LootTable.Builder)LootTable.m_79147_().m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_(Items.f_42412_).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(0f, 2f))).m_79078_(LootingEnchantFunction.m_165229_(UniformGenerator.m_165780_(0f, 1f))))).m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_((ItemLike)WitherStormModItems.WITHERED_BONE.get()).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(0f, 2f))).m_79078_(LootingEnchantFunction.m_165229_(UniformGenerator.m_165780_(0f, 1f))))));
        this.m_245309_((EntityType)WitherStormModEntityTypes.SICKENED_SPIDER.get(), (LootTable.Builder)LootTable.m_79147_().m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_((ItemLike)WitherStormModItems.WITHERED_FLESH.get()).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(0f, 2f))).m_79078_(LootingEnchantFunction.m_165229_(UniformGenerator.m_165780_(0f, 1f))))).m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_(Items.f_42401_).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(0f, 2f))).m_79078_(LootingEnchantFunction.m_165229_(UniformGenerator.m_165780_(0f, 1f))))).m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_((ItemLike)WitherStormModItems.WITHERED_SPIDER_EYE.get()).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(-1f, 1f))).m_79078_(LootingEnchantFunction.m_165229_(UniformGenerator.m_165780_(0f, 1f)))).m_79080_(LootItemKilledByPlayerCondition.m_81901_())));
        this.m_245309_((EntityType)WitherStormModEntityTypes.SICKENED_ZOMBIE.get(), (LootTable.Builder)LootTable.m_79147_().m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_((ItemLike)WitherStormModItems.WITHERED_FLESH.get()).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(0f, 2f))).m_79078_(LootingEnchantFunction.m_165229_(UniformGenerator.m_165780_(0f, 1f))))).m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_(Items.f_42416_)).m_79076_(LootItem.m_79579_(Items.f_42619_)).m_79076_(LootItem.m_79579_(Items.f_42620_)).m_79080_(LootItemKilledByPlayerCondition.m_81901_()).m_79080_(LootItemRandomChanceWithLootingCondition.m_81963_(0.025f, 0.01f))));
        this.m_245309_((EntityType)WitherStormModEntityTypes.WITHERED_SYMBIONT.get(), (LootTable.Builder)LootTable.m_79147_().m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_((ItemLike)WitherStormModItems.COMMAND_BLOCK_BOOK.get()))));
        this.m_245309_((EntityType)WitherStormModEntityTypes.SICKENED_VILLAGER.get(), (LootTable.Builder)LootTable.m_79147_().m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_((ItemLike)WitherStormModItems.WITHERED_FLESH.get()).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(0f, 2f))).m_79078_(LootingEnchantFunction.m_165229_(UniformGenerator.m_165780_(0f, 1f))))).m_79161_(LootPool.m_79043_().m_79080_(LootItemKilledByPlayerCondition.m_81901_()).m_79080_(LootItemRandomChanceWithLootingCondition.m_81963_(0.025f, 0.01f)).m_79076_(LootItem.m_79579_(Items.f_42416_)).m_79076_(LootItem.m_79579_(Items.f_42619_)).m_79076_(LootItem.m_79579_(Items.f_42620_).m_79078_(SmeltItemFunction.m_81271_().m_79080_(LootItemEntityPropertyCondition.m_81867_(LootContext.EntityTarget.THIS, EntityPredicate.Builder.m_36633_().m_36642_(EntityFlagsPredicate.Builder.m_33713_().m_33714_(Boolean.valueOf(true)).m_33716_()).m_36662_()))))));
        this.m_245309_((EntityType)WitherStormModEntityTypes.SICKENED_IRON_GOLEM.get(), (LootTable.Builder)LootTable.m_79147_().m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_(Items.f_41951_).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(0f, 2f))))).m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_(Items.f_42416_).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(3f, 5f))))));
        this.m_245309_((EntityType)WitherStormModEntityTypes.SICKENED_SNOW_GOLEM.get(), (LootTable.Builder)LootTable.m_79147_().m_79161_(LootPool.m_79043_().m_79076_(LootItem.m_79579_(Items.f_42452_).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(3f, 5f))))));
    }

    protected Stream<EntityType<?>> getKnownEntityTypes() {
        List<EntityType<?>> list = (List<EntityType<?>>)(List)Lists.newArrayList();
        list.add((EntityType)WitherStormModEntityTypes.SICKENED_CHICKEN.get());
        list.add((EntityType)WitherStormModEntityTypes.SICKENED_COW.get());
        list.add((EntityType)WitherStormModEntityTypes.SICKENED_PIG.get());
        list.add((EntityType)WitherStormModEntityTypes.SICKENED_CREEPER.get());
        list.add((EntityType)WitherStormModEntityTypes.SICKENED_MUSHROOM_COW.get());
        list.add((EntityType)WitherStormModEntityTypes.SICKENED_PHANTOM.get());
        list.add((EntityType)WitherStormModEntityTypes.SICKENED_SKELETON.get());
        list.add((EntityType)WitherStormModEntityTypes.SICKENED_SPIDER.get());
        list.add((EntityType)WitherStormModEntityTypes.SICKENED_ZOMBIE.get());
        list.add((EntityType)WitherStormModEntityTypes.WITHERED_SYMBIONT.get());
        list.add((EntityType)WitherStormModEntityTypes.SICKENED_VILLAGER.get());
        list.add((EntityType)WitherStormModEntityTypes.SICKENED_IRON_GOLEM.get());
        list.add((EntityType)WitherStormModEntityTypes.SICKENED_SNOW_GOLEM.get());
        return (Stream<EntityType<?>>)(Stream)list.stream();
    }
}
