/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.util;

import com.google.common.base.Supplier;
import com.google.common.collect.Lists;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.Util;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;

public class EquipmentHelper {
    private static final List<EquipmentType> HELMETS = (List)Util.m_137469_(Lists.newArrayList(), EquipmentHelper::lambda$static$0);
    private static final List<EquipmentType> ADVANCED_HELMETS = (List)Util.m_137469_(Lists.newArrayList(), EquipmentHelper::lambda$static$1);
    private static final List<EquipmentType> CHESTPLATES = (List)Util.m_137469_(Lists.newArrayList(), EquipmentHelper::lambda$static$2);
    private static final List<EquipmentType> ADVANCED_CHESTPLATES = (List)Util.m_137469_(Lists.newArrayList(), EquipmentHelper::lambda$static$3);
    private static final List<EquipmentType> LEGGINGS = (List)Util.m_137469_(Lists.newArrayList(), EquipmentHelper::lambda$static$4);
    private static final List<EquipmentType> ADVANCED_LEGGINGS = (List)Util.m_137469_(Lists.newArrayList(), EquipmentHelper::lambda$static$5);
    private static final List<EquipmentType> BOOTS = (List)Util.m_137469_(Lists.newArrayList(), EquipmentHelper::lambda$static$6);
    private static final List<EquipmentType> ADVANCED_BOOTS = (List)Util.m_137469_(Lists.newArrayList(), EquipmentHelper::lambda$static$7);

    public static void applyEquipment(Monster monster, DifficultyInstance difficulty, boolean useAdvanced) {
        Map<EquipmentSlot, Supplier<Item>> equipmentMap = new HashMap();
        equipmentMap.put(EquipmentSlot.HEAD, EquipmentHelper::lambda$applyEquipment$8 /* captured: monster, useAdvanced */);
        equipmentMap.put(EquipmentSlot.CHEST, EquipmentHelper::lambda$applyEquipment$9 /* captured: monster, useAdvanced */);
        equipmentMap.put(EquipmentSlot.LEGS, EquipmentHelper::lambda$applyEquipment$10 /* captured: monster, useAdvanced */);
        equipmentMap.put(EquipmentSlot.FEET, EquipmentHelper::lambda$applyEquipment$11 /* captured: monster, useAdvanced */);
        equipmentMap.forEach(EquipmentHelper::lambda$applyEquipment$12 /* captured: monster, difficulty */);
    }

    private static Item getRandomItemBasedOnWeight(RandomSource random, List<EquipmentType> equipment) {
        int rarityWeight = equipment.stream().mapToInt(EquipmentType::getRarity).sum();
        int randomWeight = random.m_188503_(rarityWeight);
        Item selectedItem = null;
        int cumWeight = 0;
        Iterator var6 = equipment.iterator();
        while (true) {
            if (!var6.hasNext()) break;
            EquipmentType type = (EquipmentType)var6.next();
            cumWeight = cumWeight + type.getRarity();
            if (randomWeight < cumWeight) {
                selectedItem = type.getItem();
                break;
            }
        }
        return (Item)Objects.requireNonNull(selectedItem, "Could not get an item! Is the equipment list empty?");
    }
}
