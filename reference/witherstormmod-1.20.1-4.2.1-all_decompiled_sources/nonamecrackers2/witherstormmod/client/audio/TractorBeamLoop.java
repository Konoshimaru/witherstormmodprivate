/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.audio;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.entity.WitherStormBase;
import nonamecrackers2.witherstormmod.client.audio.IForceStoppableSound;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;

public class TractorBeamLoop<T extends LivingEntity>
extends AbstractTickableSoundInstance
implements IForceStoppableSound {
    public static double DISTANCE_REQUIRED = 30.0;
    protected final T entity;
    protected final LocalPlayer player;
    private double prevX;
    private double prevY;
    private double prevZ;
    @Nullable
    private final Predicate<T> shouldStop;

    public TractorBeamLoop(T entity, Predicate<T> shouldStop) {
        super((SoundEvent)WitherStormModSoundEvents.WITHER_STORM_TRACTOR_BEAM.get(), SoundSource.AMBIENT, SoundInstance.m_235150_());
        this.entity = entity;
        Minecraft mc = Minecraft.m_91087_();
        this.player = mc.f_91074_;
        this.f_119578_ = true;
        this.f_119579_ = 0;
        this.f_119573_ = 0f;
        this.shouldStop = shouldStop;
    }

    public TractorBeamLoop(T entity) {
        this(entity, (Predicate<T>)(Predicate)(Predicate)null);
    }

    public void m_7788_() {
        this.prevX = this.f_119575_;
        this.prevY = this.f_119576_;
        this.prevZ = this.f_119577_;
        Vec3 closest = this.calculateClosestPoint();
        if (closest != null) {
            this.f_119575_ = Mth.m_14139_(0.1, this.prevX, closest.f_82479_);
            this.f_119576_ = Mth.m_14139_(0.1, this.prevY, closest.f_82480_);
            this.f_119577_ = Mth.m_14139_(0.1, this.prevZ, closest.f_82481_);
            this.calculateVolume();
        }
        double distance = Math.sqrt(this.player.m_20238_(closest));
        if (this.shouldStop(distance)) {
            this.m_119609_();
        }
    }

    public void setPos(Vec3 vec) {
        this.prevX = vec.f_82479_;
        this.prevY = vec.f_82480_;
        this.prevZ = vec.f_82481_;
        this.f_119575_ = vec.f_82479_;
        this.f_119576_ = vec.f_82480_;
        this.f_119577_ = vec.f_82481_;
    }

    protected Vec3 calculateClosestPoint() {
        return TractorBeamHelper.calculateClosestPoint(this.player, this.entity);
    }

    protected float getDistance(Vec3 origin) {
        float x = (float)(origin.f_82479_ - this.player.m_20185_());
        float y = (float)(origin.f_82480_ - this.player.m_20186_());
        float z = (float)(origin.f_82481_ - this.player.m_20189_());
        return Mth.m_14116_(x * x + y * y + z * z);
    }

    public void forceStop() {
        this.m_119609_();
    }

    public T getEntity() {
        return this.entity;
    }

    public boolean shouldStop(double distance) {
        class __ipndThrow0 {
            <E extends java.lang.Throwable> java.lang.RuntimeException raise(java.lang.Throwable error) throws E {
                throw (E)error;
            }
        }
        java.lang.Object[] __ipndFrame0 = new java.lang.Object[5];
        java.lang.Object[] __ipndStack0 = new java.lang.Object[4];
        __ipndFrame0[1] = distance;
        int __ipndState0 = 0;
        try {
        while (true) {
            switch (__ipndState0) {
                case 0: {
                    __ipndFrame0[4] = ((java.lang.Object)(this.entity));
                    java.lang.Object __ipndValue0_6_0 = __ipndFrame0[4];
                    int __ipndValue0_8_0 = ((int)(((__ipndValue0_6_0 instanceof nonamecrackers2.witherstormmod.api.common.entity.WitherStormBase) ? 1 : 0)));
                    __ipndState0 = (__ipndValue0_8_0 == 0) ? 32 : 14;
                    continue;
                }
                case 14: {
                    java.lang.Object __ipndValue0_14_0 = __ipndFrame0[4];
                    __ipndFrame0[3] = ((java.lang.Object)((nonamecrackers2.witherstormmod.api.common.entity.WitherStormBase)__ipndValue0_14_0));
                    java.lang.Object __ipndValue0_20_0 = __ipndFrame0[3];
                    int __ipndValue0_21_0 = ((int)(((((nonamecrackers2.witherstormmod.api.common.entity.WitherStormBase)(__ipndValue0_20_0)).isDeadOrPlayingDead()) ? 1 : 0)));
                    __ipndState0 = (__ipndValue0_21_0 == 0) ? 42 : 29;
                    continue;
                }
                case 29: {
                    __ipndState0 = 83;
                    continue;
                }
                case 32: {
                    net.minecraft.world.entity.LivingEntity __ipndValue0_33_0 = this.entity;
                    int __ipndValue0_36_0 = ((int)(((__ipndValue0_33_0.m_21224_()) ? 1 : 0)));
                    __ipndState0 = (__ipndValue0_36_0 != 0) ? 83 : 42;
                    continue;
                }
                case 42: {
                    net.minecraft.world.entity.LivingEntity __ipndValue0_43_0 = this.entity;
                    int __ipndValue0_46_0 = ((int)(((__ipndValue0_43_0.m_6084_()) ? 1 : 0)));
                    __ipndState0 = (__ipndValue0_46_0 == 0) ? 83 : 52;
                    continue;
                }
                case 52: {
                    double __ipndValue0_52_0 = ((java.lang.Double)(__ipndFrame0[1])).doubleValue();
                    double __ipndValue0_53_1 = nonamecrackers2.witherstormmod.client.audio.TractorBeamLoop.DISTANCE_REQUIRED;
                    double __ipndLeft0_56 = __ipndValue0_52_0;
                    double __ipndRight0_56 = __ipndValue0_53_1;
                    int __ipndValue0_56_0 = (__ipndLeft0_56 > __ipndRight0_56 ? 1 : __ipndLeft0_56 == __ipndRight0_56 ? 0 : __ipndLeft0_56 < __ipndRight0_56 ? -1 : -1);
                    __ipndState0 = (__ipndValue0_56_0 > 0) ? 83 : 60;
                    continue;
                }
                case 60: {
                    java.util.function.Predicate __ipndValue0_61_0 = this.shouldStop;
                    __ipndState0 = (__ipndValue0_61_0 == null) ? 87 : 67;
                    continue;
                }
                case 67: {
                    java.util.function.Predicate __ipndValue0_68_0 = this.shouldStop;
                    net.minecraft.world.entity.LivingEntity __ipndValue0_72_1 = this.entity;
                    int __ipndValue0_75_0 = ((int)(((__ipndValue0_68_0.test(((java.lang.Object)(__ipndValue0_72_1)))) ? 1 : 0)));
                    __ipndState0 = (__ipndValue0_75_0 == 0) ? 87 : 83;
                    continue;
                }
                case 83: {
                    __ipndStack0[0] = 1;
                    __ipndState0 = 88;
                    continue;
                }
                case 87: {
                    __ipndStack0[0] = 0;
                    __ipndState0 = 88;
                    continue;
                }
                case 88: {
                    java.lang.Object __ipndIncoming0_0 = __ipndStack0[0];
                    __ipndStack0[0] = null;
                    return (((int)(((int)(((java.lang.Integer)(__ipndIncoming0_0)).intValue())))) != 0);
                }
                default: throw new java.lang.IllegalStateException();
            }
        }
        } catch (java.lang.Throwable __ipndError0) {
            throw new __ipndThrow0().<java.lang.RuntimeException>raise(__ipndError0);
        }
    }

    public void calculateVolume() {
        this.f_119573_ = Math.max(0f, 0.3f - this.getDistance(new Vec3(this.f_119575_, this.f_119576_, this.f_119577_)) / 60f);
    }

    public boolean m_7784_() {
        return true;
    }
}
