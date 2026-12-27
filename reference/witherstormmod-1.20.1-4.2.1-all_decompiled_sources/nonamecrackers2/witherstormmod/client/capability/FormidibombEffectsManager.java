/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.capability;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import nonamecrackers2.witherstormmod.client.audio.FormidibombFuseLoop;
import nonamecrackers2.witherstormmod.client.audio.ISoundManager;
import nonamecrackers2.witherstormmod.common.util.IFormidibomb;
import nonamecrackers2.witherstormmod.common.util.WorldUtil;

public class FormidibombEffectsManager
implements ISoundManager {
    private final Minecraft minecraft;
    @Nullable
    private IFormidibomb formidibomb;
    private final List<FormidibombFuseLoop> loops = (List<FormidibombFuseLoop>)(List)Lists.newArrayList();

    public FormidibombEffectsManager(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public FormidibombEffectsManager() {
        this.minecraft = null;
    }

    public void tick() {
        ClientLevel world = this.minecraft.f_91073_;
        IFormidibomb formidibomb = null;
        Iterator var3 = world.m_104735_().iterator();
        while (true) {
            if (!var3.hasNext()) break;
            Entity entity = (Entity)var3.next();
            if (!(entity instanceof IFormidibomb)) {
                continue;
            }
            IFormidibomb current = (IFormidibomb)entity;
            formidibomb = this.compare(formidibomb, current);
            if (this.alreadyHasLoop(current)) {
                continue;
            }
            this.putLoop(new FormidibombFuseLoop(current));
        }
        var3 = WorldUtil.getBlockEntitiesInAABB(world, this.minecraft.f_91074_.m_20191_().m_82400_(50.0)).iterator();
        while (true) {
            if (!var3.hasNext()) break;
            BlockEntity tile = (BlockEntity)var3.next();
            if (!(tile instanceof IFormidibomb)) {
                continue;
            }
            IFormidibomb current = (IFormidibomb)tile;
            formidibomb = this.compare(formidibomb, current);
            if (this.alreadyHasLoop(current)) {
                continue;
            }
            this.putLoop(new FormidibombFuseLoop(current));
        }
        this.formidibomb = formidibomb;
        int i = 0;
        while (true) {
            if (i >= this.loops.size()) break;
            FormidibombFuseLoop loop = (FormidibombFuseLoop)this.loops.get(i);
            if (loop.m_7801_() || loop.shouldStop()) {
                this.loops.remove(i);
            }
            i++;
        }
    }

    public IFormidibomb compare(@Nullable IFormidibomb previous, IFormidibomb current) {
        if (previous != null) {
            if (current.getStartFuse() > 0) {
                int percentage = (current.getStartFuse() - current.getFuseLife()) / current.getStartFuse();
                if (previous.getStartFuse() > 0) {
                    if (percentage > (previous.getStartFuse() - previous.getFuseLife()) / previous.getStartFuse()) {
                        return current;
                    }
                    return previous;
                }
                return current;
            }
            return previous;
        }
        return current;
    }

    private boolean alreadyHasLoop(IFormidibomb formidibomb) {
        boolean flag = false;
        Iterator var3 = this.loops.iterator();
        while (true) {
            if (!var3.hasNext()) break;
            FormidibombFuseLoop loop = (FormidibombFuseLoop)var3.next();
            if (loop.formidibomb == formidibomb) {
                flag = true;
                break;
            }
        }
        return flag;
    }

    private void putLoop(FormidibombFuseLoop loop) {
        if (!this.loops.contains(loop)) {
            this.loops.add(loop);
            this.minecraft.m_91106_().m_120372_(loop);
        }
    }

    public int getLife() {
        return this.formidibomb != null ? this.formidibomb.getFuseLife() : 0;
    }

    public int getStartFuse() {
        return this.formidibomb != null ? this.formidibomb.getStartFuse() : 0;
    }

    public void refresh() {
        List<FormidibombFuseLoop> soundsToAdd = new ArrayList();
        int i = 0;
        while (true) {
            if (i >= this.loops.size()) break;
            FormidibombFuseLoop loop = (FormidibombFuseLoop)this.loops.get(i);
            FormidibombFuseLoop newLoop = new FormidibombFuseLoop(loop.formidibomb);
            loop.forceStop();
            soundsToAdd.add(newLoop);
            this.minecraft.m_91106_().m_120372_(newLoop);
            i++;
        }
        this.loops.clear();
        this.loops.addAll(soundsToAdd);
    }
}
