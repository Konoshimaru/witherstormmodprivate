/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.util;

import java.awt.Color;
import java.time.temporal.ChronoField;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public enum SpecialDay {
    public static final SpecialDay HALLOWEEN = new SpecialDay("HALLOWEEN", 0, (Color)new Color(135, 82, 28), (BiFunction<Integer, Integer, Boolean>)(BiFunction)SpecialDay.isDate(10, 31));
    public static final SpecialDay CHRISTMAS;
    private final ColorGetter color;
    private final BiFunction<Integer, Integer, Boolean> shouldShow;
    private static final /* synthetic */ SpecialDay[] $VALUES;

    public static SpecialDay[] values() {
        return (SpecialDay[])$VALUES.clone();
    }

    public static SpecialDay valueOf(String name) {
        return (SpecialDay)Enum.valueOf(SpecialDay.class, name);
    }

    private SpecialDay(ColorGetter color, BiFunction<Integer, Integer, Boolean> shouldShow) {
        this.color = color;
        this.shouldShow = shouldShow;
    }

    private SpecialDay(Color color, BiFunction<Integer, Integer, Boolean> shouldShow) {
        this(SpecialDay::lambda$new$1 /* captured: color */, shouldShow);
    }

    public Color getColor(WitherStormEntity storm, float partialTicks, int head) {
        return this.color.getColor(storm, partialTicks, head);
    }

    private static BiFunction<Integer, Integer, Boolean> isDate(int month, int day) {
        return SpecialDay::lambda$isDate$2 /* captured: month, day */;
    }

    private static BiFunction<Integer, Integer, Boolean> isDayInMonth(int month, int ... days) {
        return SpecialDay::lambda$isDayInMonth$3 /* captured: month, days */;
    }

    public static @Nullable SpecialDay getForCurrentDate() {
        int month = WitherStormMod.DATE.get(ChronoField.MONTH_OF_YEAR);
        int day = WitherStormMod.DATE.get(ChronoField.DAY_OF_MONTH);
        for (SpecialDay colors : SpecialDay.values()) {
            if (!(((Boolean)colors.shouldShow.apply(Integer.valueOf(month), Integer.valueOf(day))).booleanValue())) continue;
            return colors;
        }
        return null;
    }

    private static /* synthetic */ SpecialDay[] $values() {
        SpecialDay[] tmp0 = new SpecialDay[2];
        tmp0[0] = HALLOWEEN;
        tmp0[1] = CHRISTMAS;
        return tmp0;
    }

    static {
        int[] tmp0 = new int[2];
        tmp0[0] = 24;
        tmp0[1] = 25;
        CHRISTMAS = new SpecialDay("CHRISTMAS", 1, SpecialDay::lambda$static$0, (BiFunction<Integer, Integer, Boolean>)(BiFunction)SpecialDay.isDayInMonth(12, tmp0));
        $VALUES = SpecialDay.$values();
    }
}
