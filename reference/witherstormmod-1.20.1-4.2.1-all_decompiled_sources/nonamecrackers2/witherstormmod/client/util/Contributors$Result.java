/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.util;

import nonamecrackers2.witherstormmod.client.util.Contributors;

public enum Contributors$Result {
    public static final Contributors.Result VALIDATED = new Contributors.Result("VALIDATED", 0, true);
    public static final Contributors.Result NO_RESTRICTIONS = new Contributors.Result("NO_RESTRICTIONS", 1, true);
    public static final Contributors.Result NOT_VALIDATED = new Contributors.Result("NOT_VALIDATED", 2, false);
    public static final Contributors.Result ERROR = new Contributors.Result("ERROR", 3, false);
    private boolean canLaunchGame;
    private static final /* synthetic */ Contributors.Result[] $VALUES;

    public static Contributors.Result[] values() {
        return (Contributors.Result[])$VALUES.clone();
    }

    public static Contributors.Result valueOf(String name) {
        return (Contributors.Result)Enum.valueOf(Contributors.Result.class, name);
    }

    private Contributors$Result(boolean canLaunchGame) {
        this.canLaunchGame = canLaunchGame;
    }

    public boolean canLaunchGame() {
        return this.canLaunchGame;
    }

    private static /* synthetic */ Contributors.Result[] $values() {
        Contributors.Result[] tmp0 = new Contributors.Result[4];
        tmp0[0] = VALIDATED;
        tmp0[1] = NO_RESTRICTIONS;
        tmp0[2] = NOT_VALIDATED;
        tmp0[3] = ERROR;
        return tmp0;
    }

    static {
        $VALUES = Contributors.Result.$values();
    }
}
