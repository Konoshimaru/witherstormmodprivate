/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.capability;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import nonamecrackers2.witherstormmod.common.capability.EntityCapability;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.util.WorldUtil;

public class PlayerWitherStormData
extends EntityCapability<PlayerWitherStormData, Player> {
    private static final int AREA_CHECK_INTERVAL = 80;
    private List<Snapshot> data = new ArrayList();
    private int invulnerableTime;
    private boolean hasActivatedSuperBeacon;
    private UUID killedByStorm;
    private int nextAreaCheck;
    private boolean isInAnOpenArea;

    public PlayerWitherStormData(Player player) {
        super(player);
    }

    public PlayerWitherStormData() {
    }

    public void tick() {
        int i = 0;
        while (true) {
            if (i >= this.data.size()) break;
            Snapshot snapshot = (Snapshot)this.data.get(i);
            snapshot.tick();
            if (!snapshot.shouldRemove) {
                i++;
                continue;
            }
            this.data.remove(i);
            i++;
        }
        if (this.invulnerableTime > 0) {
            this.invulnerableTime = this.invulnerableTime - 1;
        }
        if (this.nextAreaCheck > 0) {
            this.nextAreaCheck = this.nextAreaCheck - 1;
        }
        if (this.nextAreaCheck == 0) {
            this.isInAnOpenArea = WorldUtil.isInAnOpenArea(this.entity);
            this.nextAreaCheck = 80;
        }
    }

    public CompoundTag write() {
        CompoundTag compound = new CompoundTag();
        ListTag list = new ListTag();
        Iterator var3 = this.data.iterator();
        while (true) {
            if (!var3.hasNext()) break;
            Snapshot snapshot = (Snapshot)var3.next();
            list.add(snapshot.write());
        }
        compound.m_128365_("Data", list);
        compound.m_128405_("InvulnerableTime", this.invulnerableTime);
        compound.m_128379_("HasActivatedSuperBeacon", this.hasActivatedSuperBeacon);
        if (this.killedByStorm != null) {
            compound.m_128362_("KilledByStorm", this.killedByStorm);
        }
        return compound;
    }

    public void read(CompoundTag compound) {
        ListTag list = compound.m_128437_("Data", 10);
        int i = 0;
        while (true) {
            if (i >= list.size()) break;
            CompoundTag snapshot = list.m_128728_(i);
            this.data.add(Snapshot.read(snapshot));
            i++;
        }
        this.invulnerableTime = compound.m_128451_("InvulnerableTime");
        this.hasActivatedSuperBeacon = compound.m_128471_("HasActivatedSuperBeacon");
        if (compound.m_128403_("KilledByStorm")) {
            this.killedByStorm = compound.m_128342_("KilledByStorm");
        }
    }

    public void copyFrom(PlayerWitherStormData instance) {
        this.data = (List<Snapshot>)(List)instance.data;
        this.invulnerableTime = instance.invulnerableTime;
        this.killedByStorm = instance.killedByStorm;
    }

    public boolean hasRecentlySummonedSymbiont(WitherStormEntity entity) {
        Snapshot snapshot = this.getFor(entity);
        return snapshot != null ? snapshot.getSymbiontSummonCooldown() > 0 : false;
    }

    public boolean hasKilledSymbiontRecently() {
        return this.invulnerableTime > 0;
    }

    public boolean hasChangedPhase(WitherStormEntity entity) {
        Snapshot snapshot = this.getFor(entity);
        return snapshot != null ? snapshot.getLastPhase() != entity.getPhase() : true;
    }

    public void markSummonedSymbiont(WitherStormEntity entity) {
        Snapshot snapshot = this.getFor(entity);
        int symbiontSummonCooldown = Mth.m_14045_(((Integer)WitherStormModConfig.SERVER.playerSummoningDelay.get()).intValue(), 1, 60) * 1200 + ((Player)this.entity).m_217043_().m_188503_(2400);
        if (snapshot != null) {
            snapshot.symbiontSummonCooldown = symbiontSummonCooldown;
            snapshot.lastPhase = entity.getPhase();
        } else {
            this.data.add(new Snapshot(entity.m_20148_(), entity.getPhase(), symbiontSummonCooldown));
        }
    }

    public void markKilledSymbiont(WitherStormEntity entity) {
        int symbiontSummonCooldown = Mth.m_14045_(((Integer)WitherStormModConfig.SERVER.playerSummoningDelayOnKill.get()).intValue(), 1, 60) * 1200 + ((Player)this.entity).m_217043_().m_188503_(24000);
        Snapshot snapshot = this.getFor(entity);
        if (snapshot != null) {
            snapshot.symbiontSummonCooldown = symbiontSummonCooldown;
        } else {
            this.data.add(new Snapshot(entity.m_20148_(), entity.getPhase(), symbiontSummonCooldown));
        }
    }

    public void makeInvulnerable(int time) {
        this.invulnerableTime = time;
    }

    public @Nullable Snapshot getFor(WitherStormEntity entity) {
        Iterator var2 = this.data.iterator();
        while (true) {
            if (!var2.hasNext()) break;
            Snapshot snapshot = (Snapshot)var2.next();
            if (snapshot.lastStorm == null) {
                continue;
            }
            if (!snapshot.lastStorm.equals(entity.m_20148_())) {
                continue;
            }
            return snapshot;
        }
        return null;
    }

    public boolean hasActivatedSuperBeacon() {
        return this.hasActivatedSuperBeacon;
    }

    public void setActivatedSuperBeacon(boolean flag) {
        this.hasActivatedSuperBeacon = flag;
    }

    public UUID getKilledByStorm() {
        return this.killedByStorm;
    }

    public void setKilledByStorm(@Nullable UUID id) {
        this.killedByStorm = id;
    }

    public boolean isInAnOpenArea() {
        return this.isInAnOpenArea;
    }
}
