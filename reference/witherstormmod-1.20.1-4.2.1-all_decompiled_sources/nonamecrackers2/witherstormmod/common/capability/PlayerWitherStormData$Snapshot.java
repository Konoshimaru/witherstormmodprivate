/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.capability;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import nonamecrackers2.witherstormmod.common.capability.PlayerWitherStormData;

public class PlayerWitherStormData$Snapshot {
    @Nullable
    private UUID lastStorm;
    private int lastPhase;
    private int symbiontSummonCooldown;
    public boolean shouldRemove;

    public PlayerWitherStormData$Snapshot(@Nullable UUID lastStorm, int lastPhase, int cooldown) {
        this.lastStorm = lastStorm;
        this.lastPhase = lastPhase;
        this.symbiontSummonCooldown = cooldown;
    }

    public @Nullable UUID getLastStorm() {
        return this.lastStorm;
    }

    public int getLastPhase() {
        return this.lastPhase;
    }

    public int getSymbiontSummonCooldown() {
        return this.symbiontSummonCooldown;
    }

    public void tick() {
        if (this.symbiontSummonCooldown > 0) {
            this.symbiontSummonCooldown = this.symbiontSummonCooldown - 1;
        } else {
            this.shouldRemove = true;
        }
    }

    public CompoundTag write() {
        CompoundTag data = new CompoundTag();
        if (this.lastStorm != null) {
            data.m_128362_("Summoner", this.lastStorm);
        }
        data.m_128405_("SummonerPhase", this.lastPhase);
        data.m_128405_("SummoningCooldown", this.symbiontSummonCooldown);
        return data;
    }

    public static PlayerWitherStormData.Snapshot read(CompoundTag compound) {
        UUID lastStorm = null;
        if (compound.m_128441_("Summoner")) {
            lastStorm = compound.m_128342_("Summoner");
        }
        int lastPhase = compound.m_128451_("SummonerPhase");
        int summoningCooldown = compound.m_128451_("SummoningCooldown");
        return new PlayerWitherStormData.Snapshot(lastStorm, lastPhase, summoningCooldown);
    }

    public String toString() {
        return "Snapshot[UUID=" + this.lastStorm + ", lastPhase" + this.lastPhase + ", summoningCooldown" + this.symbiontSummonCooldown + "]";
    }
}
