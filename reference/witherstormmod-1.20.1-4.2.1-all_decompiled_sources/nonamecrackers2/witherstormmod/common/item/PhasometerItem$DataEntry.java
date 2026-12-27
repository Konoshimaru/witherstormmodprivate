/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.item.PhasometerItem;

public enum PhasometerItem$DataEntry {
    public static final PhasometerItem.DataEntry OBSTRUCTED = new PhasometerItem.DataEntry.1("OBSTRUCTED", 0, "IsObstructed", false, false);
    public static final PhasometerItem.DataEntry PHASE = new PhasometerItem.DataEntry.2("PHASE", 1, "LookingAtPhase", false);
    public static final PhasometerItem.DataEntry FORMIDIBOMBABLE = new PhasometerItem.DataEntry.3("FORMIDIBOMBABLE", 2, "IsFormidibombable", false);
    public static final PhasometerItem.DataEntry BOWELS_ACCESSIBLE = new PhasometerItem.DataEntry.4("BOWELS_ACCESSIBLE", 3, "BowelsAccessible", false);
    public static final PhasometerItem.DataEntry DISTRACTED = new PhasometerItem.DataEntry.5("DISTRACTED", 4, "IsDistracted", false);
    public static final PhasometerItem.DataEntry CHASING = new PhasometerItem.DataEntry.6("CHASING", 5, "IsChasing", false);
    public static final PhasometerItem.DataEntry ULTIMATE_TARGET = new PhasometerItem.DataEntry.7("ULTIMATE_TARGET", 6, "UltimateTarget", true);
    public static final PhasometerItem.DataEntry ULTIMATE_TARGET_DIRECTION = new PhasometerItem.DataEntry.8("ULTIMATE_TARGET_DIRECTION", 7, "UltimateTargetDirection", true);
    public static final PhasometerItem.DataEntry PHASE_PROGRESS = new PhasometerItem.DataEntry.9("PHASE_PROGRESS", 8, "PhaseProgress", true);
    public final String tagName;
    public final boolean requiresUpgraded;
    public final boolean isInformational;
    private static final /* synthetic */ PhasometerItem.DataEntry[] $VALUES;

    public static PhasometerItem.DataEntry[] values() {
        return (PhasometerItem.DataEntry[])$VALUES.clone();
    }

    public static PhasometerItem.DataEntry valueOf(String name) {
        return (PhasometerItem.DataEntry)Enum.valueOf(PhasometerItem.DataEntry.class, name);
    }

    private PhasometerItem$DataEntry(String tagName, boolean requiresUpgraded, boolean isInformational) {
        this.tagName = tagName;
        this.requiresUpgraded = requiresUpgraded;
        this.isInformational = isInformational;
    }

    private PhasometerItem$DataEntry(String tagName, boolean requiresUpgraded) {
        this(tagName, requiresUpgraded, true);
    }

    protected void apply(CompoundTag tag, WitherStormEntity storm) {
    }

    public abstract Component getDisplayText(CompoundTag var1);

    public abstract boolean hasData(CompoundTag var1);

    private static /* synthetic */ PhasometerItem.DataEntry[] $values() {
        PhasometerItem.DataEntry[] tmp0 = new PhasometerItem.DataEntry[9];
        tmp0[0] = OBSTRUCTED;
        tmp0[1] = PHASE;
        tmp0[2] = FORMIDIBOMBABLE;
        tmp0[3] = BOWELS_ACCESSIBLE;
        tmp0[4] = DISTRACTED;
        tmp0[5] = CHASING;
        tmp0[6] = ULTIMATE_TARGET;
        tmp0[7] = ULTIMATE_TARGET_DIRECTION;
        tmp0[8] = PHASE_PROGRESS;
        return tmp0;
    }

    static {
        $VALUES = PhasometerItem.DataEntry.$values();
    }
}
