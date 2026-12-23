/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.audio;

import java.util.Optional;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.client.audio.FadingSoundLoop;
import nonamecrackers2.witherstormmod.client.audio.IForceStoppableSound;
import nonamecrackers2.witherstormmod.common.item.FormidiBladeItem;

public class FormidiBladeLoop
extends FadingSoundLoop
implements IForceStoppableSound {
    public static final float MIN_POWER = 0.05f;
    public final AbstractClientPlayer player;

    public FormidiBladeLoop(AbstractClientPlayer player, SoundEvent event) {
        super(event, SoundSource.AMBIENT);
        this.player = player;
    }

    public void m_7788_() {
        super.m_7788_();
        Vec3 view = this.player.m_20252_(1f).m_82490_(0.2);
        this.f_119575_ = this.player.m_20185_() + view.f_82479_;
        this.f_119576_ = this.player.m_20188_() + view.f_82480_;
        this.f_119577_ = this.player.m_20189_() + view.f_82481_;
        boolean flag = false;
        Optional<Float> power = (Optional<Float>)(Optional)FormidiBladeLoop.getPower(this.player);
        if (FormidiBladeLoop.canPlay((Optional<Float>)(Optional)(Optional)power)) {
            flag = true;
            float powerf = ((Float)power.get()).floatValue();
            this.dampen = (1f - powerf) * 50f;
            this.f_119574_ = 0.5f + powerf / 2f;
        }
        if (!this.player.m_6084_() || !flag) {
            this.stopSound();
        }
    }

    public static Optional<Float> getPower(AbstractClientPlayer player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.m_21120_(hand);
            if (stack.m_41720_() instanceof FormidiBladeItem) {
                float power = FormidiBladeItem.getPower(player, stack, false);
                return (Optional<Float>)(Optional)Optional.of(Float.valueOf(power));
            }
        }
        return (Optional<Float>)(Optional)Optional.empty();
    }

    public static boolean canPlay(Optional<Float> power) {
        return ((Boolean)power.map(FormidiBladeLoop::lambda$canPlay$0).orElse(Boolean.valueOf(false))).booleanValue();
    }

    public static boolean canPlay(AbstractClientPlayer player) {
        return FormidiBladeLoop.canPlay((Optional<Float>)(Optional)(Optional)(Optional<Float>)(Optional)FormidiBladeLoop.getPower(player));
    }

    public void forceStop() {
        this.m_119609_();
    }

    protected int getFadeTime() {
        return 20;
    }
}
